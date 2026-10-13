-- Run as the database owner before using the new chat build.
-- Preserves all existing messages and the TEXT participant columns.
BEGIN;

ALTER TABLE public.chat_messages ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Public Read Chat Messages" ON public.chat_messages;
DROP POLICY IF EXISTS "Allow Insert Chat Messages" ON public.chat_messages;
DROP POLICY IF EXISTS "Participants read messages" ON public.chat_messages;
DROP POLICY IF EXISTS "Send own messages" ON public.chat_messages;
DROP POLICY IF EXISTS "Recipients mark messages read" ON public.chat_messages;

-- Unknown permissive policies could override the restrictions below. Stop for review
-- rather than silently leaving a hole or deleting unrelated policies.
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM pg_policies WHERE schemaname = 'public' AND tablename = 'chat_messages') THEN
        RAISE EXCEPTION 'Unexpected chat_messages policies exist; review them before applying this migration';
    END IF;
END $$;

REVOKE ALL ON public.chat_messages FROM anon, PUBLIC;
REVOKE ALL ON public.chat_messages FROM authenticated;
-- Column grants survive table-level REVOKE; clear old column privileges as well.
REVOKE ALL (id, sender_id, receiver_id, content, is_read, created_at)
    ON public.chat_messages FROM anon, authenticated, PUBLIC;
GRANT SELECT, INSERT ON public.chat_messages TO authenticated;
GRANT UPDATE (is_read) ON public.chat_messages TO authenticated;

CREATE POLICY "Participants read messages" ON public.chat_messages
    FOR SELECT TO authenticated
    USING ((SELECT auth.uid())::text IN (sender_id, receiver_id));

CREATE POLICY "Send own messages" ON public.chat_messages
    FOR INSERT TO authenticated
    WITH CHECK (
        sender_id = (SELECT auth.uid())::text
        AND receiver_id <> sender_id
        AND is_read = false
        AND length(btrim(content)) > 0
        AND EXISTS (SELECT 1 FROM public.profiles p WHERE p.id::text = receiver_id)
    );

CREATE POLICY "Recipients mark messages read" ON public.chat_messages
    FOR UPDATE TO authenticated
    USING (receiver_id = (SELECT auth.uid())::text)
    WITH CHECK (receiver_id = (SELECT auth.uid())::text AND is_read = true);

CREATE INDEX IF NOT EXISTS chat_messages_sender_time_idx
    ON public.chat_messages (sender_id, created_at, id);
CREATE INDEX IF NOT EXISTS chat_messages_receiver_time_idx
    ON public.chat_messages (receiver_id, created_at, id);

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_publication_tables
        WHERE pubname = 'supabase_realtime' AND schemaname = 'public' AND tablename = 'chat_messages'
    ) THEN
        ALTER PUBLICATION supabase_realtime ADD TABLE public.chat_messages;
    END IF;
END $$;

COMMIT;
