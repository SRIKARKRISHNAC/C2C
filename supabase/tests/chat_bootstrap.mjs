import assert from 'node:assert/strict';
import { readFile } from 'node:fs/promises';
import { PGlite } from '../../build/chat-sql-check/node_modules/@electric-sql/pglite/dist/index.js';

const db = new PGlite();
const alice = '00000000-0000-4000-8000-000000000001';
const bob = '00000000-0000-4000-8000-000000000002';
const carol = '00000000-0000-4000-8000-000000000003';
try {
  await db.exec(`
    CREATE ROLE anon NOLOGIN;
    CREATE ROLE authenticated NOLOGIN;
    CREATE SCHEMA auth;
    CREATE FUNCTION auth.uid() RETURNS uuid LANGUAGE sql STABLE AS
      $$ SELECT nullif(current_setting('request.jwt.claim.sub', true), '')::uuid $$;
    GRANT USAGE ON SCHEMA public, auth TO anon, authenticated;
    CREATE TABLE auth.users (id uuid PRIMARY KEY, raw_user_meta_data jsonb, created_at timestamptz DEFAULT now());
    CREATE PUBLICATION supabase_realtime;
    INSERT INTO auth.users (id, raw_user_meta_data) VALUES ('${alice}', '{}');
  `);
  const bootstrap = await readFile(new URL('../migrations/202610040000_chat_prerequisites.sql', import.meta.url), 'utf8');
  const security = await readFile(new URL('../migrations/202610040001_private_demo_chat.sql', import.meta.url), 'utf8');
  await db.exec(bootstrap);
  assert.equal((await db.query('SELECT count(*)::int AS n FROM public.profiles')).rows[0].n, 1);
  console.log('PASS existing auth account gets a profile');
  await db.query('UPDATE public.profiles SET display_name = $1 WHERE id = $2', ['Preserved name', alice]);
  await db.exec(bootstrap);
  assert.equal((await db.query('SELECT display_name FROM public.profiles WHERE id = $1', [alice])).rows[0].display_name, 'Preserved name');
  console.log('PASS rerunning bootstrap preserves existing profiles');
  await db.query('INSERT INTO auth.users (id, raw_user_meta_data) VALUES ($1, $2), ($3, $4)',
    [bob, {username:'bob', displayName:'Bob'}, carol, {username:'bob', displayName:'Carol'}]);
  assert.equal((await db.query('SELECT count(*)::int AS n FROM public.profiles')).rows[0].n, 3);
  assert.equal((await db.query('SELECT count(DISTINCT username)::int AS n FROM public.profiles')).rows[0].n, 3);
  console.log('PASS new signups create profiles even with duplicate requested usernames');
  await db.exec(security);
  await db.exec('SET ROLE authenticated;');
  await db.query("SELECT set_config('request.jwt.claim.sub', $1, false)", [alice]);
  assert.equal((await db.query('SELECT id FROM public.profiles')).rows.length, 3);
  assert.equal((await db.query('UPDATE public.profiles SET display_name = $1 WHERE id = $2 RETURNING id', ['Other', bob])).rows.length, 0);
  assert.equal((await db.query('UPDATE public.profiles SET display_name = $1 WHERE id = $2 RETURNING id', ['My name', alice])).rows.length, 1);
  console.log('PASS authenticated users can list people and edit only their own profile');
  await db.query('INSERT INTO public.chat_messages (sender_id, receiver_id, content) VALUES ($1, $2, $3)', [alice,bob,'Test']);
  assert.equal((await db.query('SELECT id FROM public.chat_messages')).rows.length, 1);
  console.log('PASS bootstrapped schema works with the private chat migration');
} finally {
  await db.close();
}
