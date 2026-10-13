// Run from the repository root after installing the isolated test dependency:
// npm install --prefix build/chat-sql-check --no-save --package-lock=false --ignore-scripts @electric-sql/pglite
// node supabase/tests/chat_security.mjs
import assert from 'node:assert/strict';
import { readFile } from 'node:fs/promises';
import { PGlite } from '../../build/chat-sql-check/node_modules/@electric-sql/pglite/dist/index.js';

const db = new PGlite();
const alice = '00000000-0000-4000-8000-000000000001';
const bob = '00000000-0000-4000-8000-000000000002';
const carol = '00000000-0000-4000-8000-000000000003';
const messageId = '00000000-0000-4000-8000-000000000010';
let checks = 0;
const check = (condition, description) => {
  assert.ok(condition, description);
  console.log(`PASS ${description}`);
  checks++;
};
async function asUser(id) {
  await db.exec('RESET ROLE; SET ROLE authenticated;');
  await db.query("SELECT set_config('request.jwt.claim.sub', $1, false)", [id]);
}
async function denied(sql, parameters, description) {
  await assert.rejects(db.query(sql, parameters), error => error.code === '42501', description);
  console.log(`PASS ${description}`);
  checks++;
}

try {
  // Match the existing relevant schema, roles, and permissive policies.
  await db.exec(`
    CREATE ROLE anon NOLOGIN;
    CREATE ROLE authenticated NOLOGIN;
    CREATE SCHEMA auth;
    CREATE FUNCTION auth.uid() RETURNS uuid LANGUAGE sql STABLE AS
      $$ SELECT nullif(current_setting('request.jwt.claim.sub', true), '')::uuid $$;
    GRANT USAGE ON SCHEMA public, auth TO anon, authenticated;
    CREATE TABLE public.profiles (id uuid PRIMARY KEY, username text NOT NULL);
    GRANT SELECT ON public.profiles TO authenticated;
    CREATE TABLE public.chat_messages (
      id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
      sender_id text NOT NULL, receiver_id text NOT NULL, content text NOT NULL,
      is_read boolean DEFAULT false, created_at timestamptz DEFAULT now()
    );
    ALTER TABLE public.chat_messages ENABLE ROW LEVEL SECURITY;
    GRANT ALL ON public.chat_messages TO anon, authenticated;
    GRANT UPDATE (content) ON public.chat_messages TO authenticated;
    CREATE POLICY "Public Read Chat Messages" ON public.chat_messages FOR SELECT USING (true);
    CREATE POLICY "Allow Insert Chat Messages" ON public.chat_messages FOR INSERT WITH CHECK (true);
    CREATE PUBLICATION supabase_realtime;
    INSERT INTO public.profiles VALUES ('${alice}', 'alice'), ('${bob}', 'bob'), ('${carol}', 'carol');
    INSERT INTO public.chat_messages (id, sender_id, receiver_id, content)
      VALUES ('${messageId}', '${alice}', '${bob}', 'Existing message');
  `);
  const migration = await readFile(new URL('../migrations/202610040001_private_demo_chat.sql', import.meta.url), 'utf8');
  await db.exec(migration);
  await db.exec(migration); // Safe to rerun, including publication and indexes.
  check((await db.query('SELECT count(*)::int AS n FROM public.chat_messages')).rows[0].n === 1,
    'migration preserves existing messages and is repeatable');
  check((await db.query("SELECT count(*)::int AS n FROM pg_publication_tables WHERE pubname = 'supabase_realtime' AND tablename = 'chat_messages'")).rows[0].n === 1,
    'messages are in the realtime publication exactly once');

  await asUser(alice);
  check((await db.query('SELECT * FROM public.chat_messages')).rows.length === 1, 'sender can read own conversation');
  await db.query('INSERT INTO public.chat_messages (sender_id, receiver_id, content) VALUES ($1, $2, $3)', [alice, bob, 'New message']);
  check((await db.query('SELECT * FROM public.chat_messages')).rows.length === 2, 'authenticated sender can send to an existing profile');
  await denied('INSERT INTO public.chat_messages (sender_id, receiver_id, content) VALUES ($1, $2, $3)',
    [bob, carol, 'Impersonation'], 'sender cannot impersonate another account');
  await denied('INSERT INTO public.chat_messages (sender_id, receiver_id, content) VALUES ($1, $2, $3)',
    [alice, '00000000-0000-4000-8000-999999999999', 'Invalid recipient'], 'recipient must be a registered profile');
  await denied('INSERT INTO public.chat_messages (sender_id, receiver_id, content) VALUES ($1, $2, $3)',
    [alice, bob, '  '], 'blank messages are rejected');
  await denied('INSERT INTO public.chat_messages (sender_id, receiver_id, content, is_read) VALUES ($1, $2, $3, true)',
    [alice, bob, 'Pretend read'], 'sender cannot create messages already marked read');
  check((await db.query('UPDATE public.chat_messages SET is_read = true RETURNING id')).rows.length === 0,
    'sender cannot mark their outgoing messages read');

  await asUser(carol);
  check((await db.query('SELECT * FROM public.chat_messages')).rows.length === 0, 'third account cannot read another pair’s conversation');
  check((await db.query('UPDATE public.chat_messages SET is_read = true RETURNING id')).rows.length === 0,
    'third account cannot change read state');

  await asUser(bob);
  check((await db.query('SELECT * FROM public.chat_messages')).rows.length === 2, 'recipient can read incoming messages');
  check((await db.query('UPDATE public.chat_messages SET is_read = true RETURNING id')).rows.length === 2,
    'recipient can mark incoming messages read');
  await denied('UPDATE public.chat_messages SET content = $1 WHERE id = $2', ['Tampered', messageId],
    'recipient cannot edit content even if old column privileges existed');
  await denied('UPDATE public.chat_messages SET sender_id = $1 WHERE id = $2', [carol, messageId],
    'recipient cannot change the sender');
  await denied('UPDATE public.chat_messages SET receiver_id = $1 WHERE id = $2', [carol, messageId],
    'recipient cannot change the receiver');
  await denied('UPDATE public.chat_messages SET is_read = false WHERE id = $1', [messageId],
    'read state cannot be reverted');
  await denied('DELETE FROM public.chat_messages WHERE id = $1', [messageId], 'messages cannot be deleted by clients');

  await db.exec('RESET ROLE; SET ROLE anon;');
  await denied('SELECT * FROM public.chat_messages', [], 'anonymous users cannot read messages');
  await denied('INSERT INTO public.chat_messages (sender_id, receiver_id, content) VALUES ($1, $2, $3)',
    [alice, bob, 'Anonymous'], 'anonymous users cannot send messages');
  await db.exec('RESET ROLE;');
  await db.exec('CREATE POLICY unexpected_public_access ON public.chat_messages FOR SELECT USING (true);');
  await assert.rejects(db.exec(migration), /Unexpected chat_messages policies/);
  await db.exec('ROLLBACK;');
  check((await db.query('SELECT count(*)::int AS n FROM public.chat_messages')).rows[0].n === 2,
    'unknown policies stop the migration without damaging data');
  console.log(`${checks} SQL security checks passed.`);
} finally {
  await db.close();
}
