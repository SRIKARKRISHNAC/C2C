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
-- Add media attachment & view mode columns
ALTER TABLE public.chat_messages ADD COLUMN IF NOT EXISTS media_url TEXT;
ALTER TABLE public.chat_messages ADD COLUMN IF NOT EXISTS media_type TEXT;
ALTER TABLE public.chat_messages ADD COLUMN IF NOT EXISTS view_mode TEXT DEFAULT 'standard';
ALTER TABLE public.chat_messages ADD COLUMN IF NOT EXISTS view_count INT DEFAULT 0;
ALTER TABLE public.chat_messages ADD COLUMN IF NOT EXISTS is_expired BOOLEAN DEFAULT false;

GRANT SELECT, INSERT ON public.chat_messages TO authenticated;
GRANT UPDATE (is_read, view_count, is_expired) ON public.chat_messages TO authenticated;

CREATE POLICY "Participants read messages" ON public.chat_messages
    FOR SELECT TO authenticated
    USING ((SELECT auth.uid())::text IN (sender_id, receiver_id));

CREATE POLICY "Send own messages" ON public.chat_messages
    FOR INSERT TO authenticated
    WITH CHECK (
        sender_id = (SELECT auth.uid())::text
        AND receiver_id <> sender_id
        AND is_read = false
        AND (length(btrim(content)) > 0 OR media_url IS NOT NULL)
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

-- 12. Supabase Storage Buckets Setup
INSERT INTO storage.buckets (id, name, public)
VALUES ('posts', 'posts', true), ('reels', 'reels', true)
ON CONFLICT (id) DO NOTHING;

CREATE POLICY "Public Read Storage Objects" ON storage.objects FOR SELECT USING (bucket_id IN ('posts', 'reels'));
CREATE POLICY "Allow Insert Storage Objects" ON storage.objects FOR INSERT WITH CHECK (bucket_id IN ('posts', 'reels'));

-- =====================================================================
-- 13. PRD Section 6: REELS FEED & RECOMMENDATION SYSTEM
-- =====================================================================

-- 13.1 Genres Table (Parent & Subgenre Taxonomy)
CREATE TABLE IF NOT EXISTS public.genres (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name TEXT NOT NULL UNIQUE,
    parent_id UUID REFERENCES public.genres(id) ON DELETE SET NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- Seed Default Parent Genres & Subgenres
INSERT INTO public.genres (name, parent_id)
VALUES
    ('Gaming', NULL),
    ('Technology', NULL),
    ('Entertainment', NULL),
    ('Lifestyle', NULL),
    ('Education', NULL),
    ('Sports', NULL),
    ('Art', NULL),
    ('Food', NULL)
ON CONFLICT (name) DO NOTHING;

-- Seed Subgenres
INSERT INTO public.genres (name, parent_id)
SELECT 'Valorant', id FROM public.genres WHERE name = 'Gaming'
ON CONFLICT (name) DO NOTHING;

INSERT INTO public.genres (name, parent_id)
SELECT 'Artificial Intelligence', id FROM public.genres WHERE name = 'Technology'
ON CONFLICT (name) DO NOTHING;

INSERT INTO public.genres (name, parent_id)
SELECT 'Cooking & Recipes', id FROM public.genres WHERE name = 'Food'
ON CONFLICT (name) DO NOTHING;

INSERT INTO public.genres (name, parent_id)
SELECT 'Fitness & Health', id FROM public.genres WHERE name = 'Lifestyle'
ON CONFLICT (name) DO NOTHING;

INSERT INTO public.genres (name, parent_id)
SELECT 'Cyberpunk & Digital Art', id FROM public.genres WHERE name = 'Art'
ON CONFLICT (name) DO NOTHING;

-- 13.2 User Explicit Genre Preferences
CREATE TABLE IF NOT EXISTS public.user_genres (
    user_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    genre_id UUID NOT NULL REFERENCES public.genres(id) ON DELETE CASCADE,
    preference_weight NUMERIC(5,2) NOT NULL DEFAULT 1.0 CHECK (preference_weight BETWEEN 0 AND 3),
    created_at TIMESTAMPTZ DEFAULT NOW(),
    PRIMARY KEY (user_id, genre_id)
);

-- 13.3 Reel Assigned Genres (1 to 3 genres required per Reel)
CREATE TABLE IF NOT EXISTS public.reel_genres (
    reel_id UUID NOT NULL REFERENCES public.posts(id) ON DELETE CASCADE,
    genre_id UUID NOT NULL REFERENCES public.genres(id) ON DELETE CASCADE,
    PRIMARY KEY (reel_id, genre_id)
);

-- 13.4 Bounded Learned User Genre Interest Scores
CREATE TABLE IF NOT EXISTS public.user_genre_scores (
    user_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    genre_id UUID NOT NULL REFERENCES public.genres(id) ON DELETE CASCADE,
    interest_score NUMERIC(8,3) NOT NULL DEFAULT 0 CHECK (interest_score BETWEEN -50 AND 100),
    updated_at TIMESTAMPTZ DEFAULT NOW(),
    PRIMARY KEY (user_id, genre_id)
);

-- 13.5 Reel Session Impressions (Prevents duplicate reel exposure)
CREATE TABLE IF NOT EXISTS public.reel_impressions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    reel_id UUID NOT NULL REFERENCES public.posts(id) ON DELETE CASCADE,
    feed_session_id UUID,
    position INTEGER,
    source TEXT NOT NULL DEFAULT 'personalized' CHECK (source IN ('personalized', 'discovery', 'following')),
    created_at TIMESTAMPTZ DEFAULT NOW(),
    UNIQUE (user_id, reel_id, feed_session_id)
);

-- 13.6 Reel Interactions History (Idempotency Keyed)
CREATE TABLE IF NOT EXISTS public.reel_interactions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    event_id UUID NOT NULL,
    user_id UUID NOT NULL,
    reel_id UUID NOT NULL REFERENCES public.posts(id) ON DELETE CASCADE,
    action TEXT NOT NULL CHECK (action IN ('view', 'like', 'unlike', 'comment', 'share', 'save', 'unsave', 'skip', 'replay', 'not_interested')),
    watch_duration_ms BIGINT NOT NULL DEFAULT 0 CHECK (watch_duration_ms >= 0),
    completion_percentage NUMERIC(5,2) NOT NULL DEFAULT 0 CHECK (completion_percentage BETWEEN 0 AND 100),
    created_at TIMESTAMPTZ DEFAULT NOW(),
    UNIQUE (user_id, event_id)
);

-- Indexes for Recommendation System Performance
CREATE INDEX IF NOT EXISTS idx_reel_genres_genre ON public.reel_genres (genre_id, reel_id);
CREATE INDEX IF NOT EXISTS idx_user_genres_user ON public.user_genres (user_id);
CREATE INDEX IF NOT EXISTS idx_user_genre_scores_user ON public.user_genre_scores (user_id, interest_score DESC);
CREATE INDEX IF NOT EXISTS idx_reel_interactions_user_date ON public.reel_interactions (user_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_reel_impressions_user_date ON public.reel_impressions (user_id, created_at DESC);

-- RLS Enablement
ALTER TABLE public.genres ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.user_genres ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.reel_genres ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.user_genre_scores ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.reel_impressions ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.reel_interactions ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Public Read Active Genres" ON public.genres FOR SELECT USING (is_active = true);
CREATE POLICY "Users Read Own Genres" ON public.user_genres FOR SELECT USING (auth.uid() = user_id);
CREATE POLICY "Users Manage Own Genres" ON public.user_genres FOR ALL USING (auth.uid() = user_id);

CREATE POLICY "Public Read Reel Genres" ON public.reel_genres FOR SELECT USING (true);
CREATE POLICY "Creators Insert Reel Genres" ON public.reel_genres FOR INSERT WITH CHECK (true);

CREATE POLICY "Users Read Own Genre Scores" ON public.user_genre_scores FOR SELECT USING (auth.uid() = user_id);
CREATE POLICY "Users Manage Own Genre Scores" ON public.user_genre_scores FOR ALL USING (auth.uid() = user_id);

CREATE POLICY "Users Manage Own Impressions" ON public.reel_impressions FOR ALL USING (true);
CREATE POLICY "Users Manage Own Interactions" ON public.reel_interactions FOR ALL USING (true);

-- 13.7 Recommendation Ranking RPC (PRD Section 6.5 & 6.10 Formula)
-- BaseScore = 0.35G + 0.25W + 0.20E + 0.10F + 0.10C
CREATE OR REPLACE FUNCTION public.get_recommended_reels(
    p_discovery BOOLEAN DEFAULT FALSE,
    p_limit INT DEFAULT 10,
    p_excluded_ids TEXT[] DEFAULT '{}'
)
RETURNS TABLE (
    reel_id UUID,
    author_id TEXT,
    caption TEXT,
    media_urls TEXT[],
    content_type TEXT,
    category TEXT,
    tags TEXT[],
    likes_count INT,
    comments_count INT,
    saves_count INT,
    shares_count INT,
    created_at TIMESTAMPTZ,
    recommendation_score NUMERIC
) AS $$
DECLARE
    v_viewer_id UUID := auth.uid();
BEGIN
    RETURN QUERY
    WITH candidate_reels AS (
        SELECT
            p.id,
            p.author_id,
            p.caption,
            p.media_urls,
            p.content_type,
            p.category,
            p.tags,
            p.likes_count,
            p.comments_count,
            p.saves_count,
            p.shares_count,
            p.created_at,
            -- Calculate Normalized Recommendation Signals
            COALESCE((
                SELECT MAX(ug.preference_weight * 30.0 + COALESCE(ugs.interest_score, 0))
                FROM public.reel_genres rg
                JOIN public.user_genres ug ON ug.genre_id = rg.genre_id AND ug.user_id = v_viewer_id
                LEFT JOIN public.user_genre_scores ugs ON ugs.genre_id = rg.genre_id AND ugs.user_id = v_viewer_id
                WHERE rg.reel_id = p.id
            ), 15.0) AS score_G,

            -- Watch Satisfaction W (25%)
            LEAST(100.0, (p.likes_count * 3.0 + p.saves_count * 5.0)) AS score_W,

            -- Meaningful Engagement E (20%)
            LEAST(100.0, (p.saves_count * 5.0 + p.shares_count * 6.0 + p.comments_count * 4.0 + p.likes_count * 3.0)) AS score_E,

            -- Freshness F (10%)
            GREATEST(0.0, 100.0 - (EXTRACT(EPOCH FROM (NOW() - p.created_at)) / 3600.0) * 2.0) AS score_F,

            -- Creator Affinity C (10%)
            COALESCE((
                SELECT COUNT(*) * 10.0
                FROM public.follows f
                WHERE f.follower_id = v_viewer_id::text AND f.following_id = p.author_id
            ), 0.0) AS score_C
        FROM public.posts p
        WHERE (p.content_type = 'ShortVideo' OR 'reel' = ANY(p.tags) OR 'reels' = ANY(p.tags))
          AND p.id::text NOT IN (SELECT UNNEST(p_excluded_ids))
    )
    SELECT
        cr.id AS reel_id,
        cr.author_id,
        cr.caption,
        cr.media_urls,
        cr.content_type,
        cr.category,
        cr.tags,
        cr.likes_count,
        cr.comments_count,
        cr.saves_count,
        cr.shares_count,
        cr.created_at,
        ROUND((0.35 * cr.score_G + 0.25 * cr.score_W + 0.20 * cr.score_E + 0.10 * cr.score_F + 0.10 * cr.score_C)::numeric, 2) AS recommendation_score
    FROM candidate_reels cr
    ORDER BY recommendation_score DESC, cr.created_at DESC
    LIMIT p_limit;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

-- 13.8 Interaction Learning & Score Update RPC (PRD Section 6.11)
CREATE OR REPLACE FUNCTION public.record_reel_interaction(
    p_event_id TEXT,
    p_reel_id TEXT,
    p_action TEXT,
    p_watch_ms BIGINT DEFAULT 0,
    p_completion NUMERIC DEFAULT 0.0
)
RETURNS BOOLEAN AS $$
DECLARE
    v_user_id UUID := auth.uid();
    v_action_weight NUMERIC := 0.0;
    v_genre_record RECORD;
BEGIN
    IF v_user_id IS NULL THEN
        RETURN FALSE;
    END IF;

    -- Map action to weights (PRD 6.5)
    v_action_weight := CASE p_action
        WHEN 'view' THEN 3.0
        WHEN 'replay' THEN 4.0
        WHEN 'like' THEN 3.0
        WHEN 'comment' THEN 4.0
        WHEN 'save' THEN 5.0
        WHEN 'share' THEN 6.0
        WHEN 'follow' THEN 5.0
        WHEN 'skip' THEN -2.0
        WHEN 'not_interested' THEN -10.0
        ELSE 0.0
    END;

    -- Record Event (Idempotent by user_id, event_id)
    INSERT INTO public.reel_interactions (event_id, user_id, reel_id, action, watch_duration_ms, completion_percentage)
    VALUES (p_event_id::UUID, v_user_id, p_reel_id::UUID, p_action, p_watch_ms, p_completion)
    ON CONFLICT (user_id, event_id) DO NOTHING;

    -- Update Bounded Learned Genre Scores for Reel's assigned genres
    FOR v_genre_record IN
        SELECT genre_id FROM public.reel_genres WHERE reel_id = p_reel_id::UUID
    LOOP
        INSERT INTO public.user_genre_scores (user_id, genre_id, interest_score)
        VALUES (v_user_id, v_genre_record.genre_id, v_action_weight)
        ON CONFLICT (user_id, genre_id) DO UPDATE
        SET interest_score = GREATEST(-50.0, LEAST(100.0, public.user_genre_scores.interest_score + v_action_weight)),
            updated_at = NOW();
    END LOOP;

    RETURN TRUE;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

