-- Read-only checks to run in the existing C2C Supabase SQL editor after migration.
-- All registered auth accounts should have a profile; this query should return zero rows.
SELECT u.id AS missing_profile_for_account
FROM auth.users u LEFT JOIN public.profiles p ON p.id = u.id
WHERE p.id IS NULL;

SELECT
    (SELECT count(*) FROM auth.users) AS auth_accounts,
    (SELECT count(*) FROM public.profiles) AS profiles,
    (SELECT count(*) FROM public.chat_messages) AS saved_messages;

-- Expect exactly the three named participant/sender/recipient policies.
SELECT policyname, roles, cmd, qual, with_check
FROM pg_policies WHERE schemaname = 'public' AND tablename = 'chat_messages'
ORDER BY policyname;

-- Expected: false, false, true, true, false, false.
SELECT
    has_table_privilege('anon', 'public.chat_messages', 'SELECT') AS anon_can_read,
    has_table_privilege('authenticated', 'public.chat_messages', 'UPDATE') AS can_update_whole_message,
    has_table_privilege('authenticated', 'public.chat_messages', 'INSERT') AS can_send,
    has_column_privilege('authenticated', 'public.chat_messages', 'is_read', 'UPDATE') AS can_mark_read,
    has_column_privilege('authenticated', 'public.chat_messages', 'content', 'UPDATE') AS can_edit_content,
    has_column_privilege('authenticated', 'public.chat_messages', 'sender_id', 'UPDATE') AS can_change_sender;

SELECT pubname, schemaname, tablename FROM pg_publication_tables
WHERE pubname = 'supabase_realtime' AND schemaname = 'public' AND tablename = 'chat_messages';
