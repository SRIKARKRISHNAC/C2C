-- Bootstrap the chat prerequisites when the app schema has not been deployed.
-- Existing accounts and profiles are preserved. Run before 202610040001.
BEGIN;

CREATE TABLE IF NOT EXISTS public.profiles (
    id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    username TEXT UNIQUE NOT NULL,
    display_name TEXT,
    avatar_url TEXT,
    cover_url TEXT,
    bio TEXT,
    reputation_score BIGINT DEFAULT 0,
    follower_count INT DEFAULT 0,
    following_count INT DEFAULT 0,
    post_count INT DEFAULT 0,
    total_views BIGINT DEFAULT 0,
    is_verified BOOLEAN DEFAULT FALSE,
    country TEXT,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS public.chat_messages (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    sender_id TEXT NOT NULL,
    receiver_id TEXT NOT NULL,
    content TEXT NOT NULL,
    is_read BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

ALTER TABLE public.profiles ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.chat_messages ENABLE ROW LEVEL SECURITY;
GRANT SELECT, INSERT, UPDATE ON public.profiles TO authenticated;

DROP POLICY IF EXISTS "Read profiles for signed-in users" ON public.profiles;
CREATE POLICY "Read profiles for signed-in users" ON public.profiles
    FOR SELECT TO authenticated USING (true);
DROP POLICY IF EXISTS "Create own profile" ON public.profiles;
CREATE POLICY "Create own profile" ON public.profiles
    FOR INSERT TO authenticated WITH CHECK (id = (SELECT auth.uid()));
DROP POLICY IF EXISTS "Update own profile" ON public.profiles;
CREATE POLICY "Update own profile" ON public.profiles
    FOR UPDATE TO authenticated USING (id = (SELECT auth.uid()))
    WITH CHECK (id = (SELECT auth.uid()));

CREATE OR REPLACE FUNCTION public.handle_new_user()
RETURNS TRIGGER
LANGUAGE plpgsql SECURITY DEFINER SET search_path = ''
AS $$
DECLARE
    generated_username TEXT := 'user_' || replace(NEW.id::text, '-', '');
    chosen_username TEXT := coalesce(nullif(btrim(NEW.raw_user_meta_data->>'username'), ''), generated_username);
    chosen_name TEXT := coalesce(nullif(btrim(NEW.raw_user_meta_data->>'displayName'), ''), chosen_username);
BEGIN
    INSERT INTO public.profiles (id, username, display_name, country)
    VALUES (NEW.id, chosen_username, chosen_name, 'IN')
    ON CONFLICT DO NOTHING;
    -- Duplicate requested usernames must not prevent account/profile creation.
    INSERT INTO public.profiles (id, username, display_name, country)
    SELECT NEW.id, generated_username, chosen_name, 'IN'
    WHERE NOT EXISTS (SELECT 1 FROM public.profiles WHERE id = NEW.id)
    ON CONFLICT (id) DO NOTHING;
    RETURN NEW;
END;
$$;
REVOKE ALL ON FUNCTION public.handle_new_user() FROM PUBLIC, anon, authenticated;

DROP TRIGGER IF EXISTS on_auth_user_created ON auth.users;
CREATE TRIGGER on_auth_user_created AFTER INSERT ON auth.users
    FOR EACH ROW EXECUTE FUNCTION public.handle_new_user();

-- Backfill only missing profiles. Do not expose email addresses as display names.
INSERT INTO public.profiles (id, username, display_name, country)
SELECT u.id,
    coalesce(nullif(btrim(u.raw_user_meta_data->>'username'), ''), 'user_' || replace(u.id::text, '-', '')),
    coalesce(nullif(btrim(u.raw_user_meta_data->>'displayName'), ''),
             nullif(btrim(u.raw_user_meta_data->>'username'), ''), 'C2C member'),
    'IN'
FROM auth.users u
WHERE NOT EXISTS (SELECT 1 FROM public.profiles p WHERE p.id = u.id)
ORDER BY u.created_at, u.id
ON CONFLICT DO NOTHING;

INSERT INTO public.profiles (id, username, display_name, country)
SELECT u.id, 'user_' || replace(u.id::text, '-', ''),
    coalesce(nullif(btrim(u.raw_user_meta_data->>'displayName'), ''), 'C2C member'), 'IN'
FROM auth.users u
WHERE NOT EXISTS (SELECT 1 FROM public.profiles p WHERE p.id = u.id)
ON CONFLICT (id) DO NOTHING;

COMMIT;
