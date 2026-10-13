-- =====================================================================
-- C2C APP - SUPABASE DATABASE SCHEMA SETUP
-- Paste this script into your Supabase Dashboard -> SQL Editor and run!
-- =====================================================================

-- 1. Enable Extensions
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- 2. Create Profiles Table (Linked to Auth Users)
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

-- 3. Automatic Profile Creation Trigger on Signup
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

-- 4. Create Posts Table
CREATE TABLE IF NOT EXISTS public.posts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    author_id TEXT NOT NULL,
    caption TEXT DEFAULT '',
    media_urls TEXT[] DEFAULT '{}',
    content_type TEXT DEFAULT 'Image',
    category TEXT DEFAULT 'General',
    tags TEXT[] DEFAULT '{}',
    likes_count INT DEFAULT 0,
    comments_count INT DEFAULT 0,
    saves_count INT DEFAULT 0,
    shares_count INT DEFAULT 0,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 5. Create Comments Table
CREATE TABLE IF NOT EXISTS public.comments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    post_id TEXT NOT NULL,
    author_id TEXT NOT NULL,
    content TEXT NOT NULL,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 6. Create Follows Table
CREATE TABLE IF NOT EXISTS public.follows (
    follower_id TEXT NOT NULL,
    following_id TEXT NOT NULL,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    PRIMARY KEY (follower_id, following_id)
);

-- 7. Create Chat Messages Table (Realtime Instant Messaging)
CREATE TABLE IF NOT EXISTS public.chat_messages (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    sender_id TEXT NOT NULL,
    receiver_id TEXT NOT NULL,
    content TEXT NOT NULL,
    is_read BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 8. Create Gem Transactions Table
CREATE TABLE IF NOT EXISTS public.gem_transactions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id TEXT NOT NULL,
    creator_id TEXT,
    type TEXT NOT NULL,
    amount INT DEFAULT 0,
    price_inr DOUBLE PRECISION DEFAULT 0.0,
    status TEXT DEFAULT 'Completed',
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 9. Create Bloom Garden Table
CREATE TABLE IF NOT EXISTS public.blooms (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id TEXT NOT NULL,
    creator_id TEXT NOT NULL,
    creator_username TEXT NOT NULL,
    growth_stage TEXT DEFAULT 'Seed',
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 10. Stored Procedures (RPCs)
CREATE OR REPLACE FUNCTION public.increment_likes(post_id TEXT)
RETURNS VOID AS $$
BEGIN
    UPDATE public.posts
    SET likes_count = likes_count + 1
    WHERE id::text = post_id;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE FUNCTION public.decrement_likes(post_id TEXT)
RETURNS VOID AS $$
BEGIN
    UPDATE public.posts
    SET likes_count = GREATEST(0, likes_count - 1)
    WHERE id::text = post_id;
END;
$$ LANGUAGE plpgsql;

-- Atomic Gem Transfer Procedure (ACID Row-Locking)
CREATE OR REPLACE FUNCTION public.transfer_gems(sender_id TEXT, recipient_id TEXT, amount INT)
RETURNS BOOLEAN AS $$
DECLARE
    sender_balance INT;
BEGIN
    -- Lock sender row for update to prevent race conditions
    SELECT reputation_score INTO sender_balance
    FROM public.profiles WHERE id::text = sender_id FOR UPDATE;

    IF sender_balance IS NULL OR sender_balance < amount THEN
        RETURN FALSE;
    END IF;

    -- Deduct from sender
    UPDATE public.profiles
    SET reputation_score = reputation_score - amount
    WHERE id::text = sender_id;

    -- Add to recipient
    UPDATE public.profiles
    SET reputation_score = reputation_score + amount
    WHERE id::text = recipient_id;

    -- Log Gem Transaction
    INSERT INTO public.gem_transactions (user_id, creator_id, type, amount, status)
    VALUES (sender_id, recipient_id, 'Gift', amount, 'Completed');

    RETURN TRUE;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

-- 11. ML Analytics Impression & Dwell Time Events Table
CREATE TABLE IF NOT EXISTS public.ml_analytics_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id TEXT NOT NULL,
    post_id TEXT NOT NULL,
    category TEXT NOT NULL,
    dwell_time_ms BIGINT DEFAULT 0,
    event_type TEXT DEFAULT 'Impression',
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 11. Enable Row Level Security (RLS) & Policies
ALTER TABLE public.profiles ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.posts ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.comments ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.follows ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.chat_messages ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.gem_transactions ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.blooms ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.ml_analytics_events ENABLE ROW LEVEL SECURITY;

-- Allow Public Read Access
CREATE POLICY "Public Read Profiles" ON public.profiles FOR SELECT USING (true);
CREATE POLICY "Public Read Posts" ON public.posts FOR SELECT USING (true);
CREATE POLICY "Public Read Comments" ON public.comments FOR SELECT USING (true);
CREATE POLICY "Public Read Follows" ON public.follows FOR SELECT USING (true);
CREATE POLICY "Public Read Gems" ON public.gem_transactions FOR SELECT USING (true);
CREATE POLICY "Public Read Blooms" ON public.blooms FOR SELECT USING (true);

-- Allow Public / Authenticated Write Access
CREATE POLICY "Allow Insert Profiles" ON public.profiles FOR INSERT WITH CHECK (true);
CREATE POLICY "Allow Update Profiles" ON public.profiles FOR UPDATE USING (true);

CREATE POLICY "Allow Insert Posts" ON public.posts FOR INSERT WITH CHECK (true);
CREATE POLICY "Allow Update Posts" ON public.posts FOR UPDATE USING (true);

CREATE POLICY "Allow Insert Comments" ON public.comments FOR INSERT WITH CHECK (true);
CREATE POLICY "Allow Insert Follows" ON public.follows FOR INSERT WITH CHECK (true);
CREATE POLICY "Allow Delete Follows" ON public.follows FOR DELETE USING (true);

CREATE POLICY "Allow Insert Gems" ON public.gem_transactions FOR INSERT WITH CHECK (true);
CREATE POLICY "Allow Insert Blooms" ON public.blooms FOR INSERT WITH CHECK (true);

-- Private demo chat (also maintained in supabase/migrations/202610040001_private_demo_chat.sql)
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
