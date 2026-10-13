-- Optional hardening for existing C2C databases before exposing the browser app.
-- Run as the database owner in the Supabase SQL editor. This patch is scoped to
-- the tables and RPCs used by the mobile and browser clients.
BEGIN;

-- The current clients track dwell/interaction data locally, so the exposed
-- analytics table must not accept anonymous writes or unrestricted reads.
ALTER TABLE public.ml_analytics_events ENABLE ROW LEVEL SECURITY;

-- Remove the broad policies from supabase_schema.sql. RLS policies are ORed,
-- so leaving one permissive policy in place would make the narrower policy moot.
DROP POLICY IF EXISTS "Allow Insert Profiles" ON public.profiles;
DROP POLICY IF EXISTS "Allow Update Profiles" ON public.profiles;
DROP POLICY IF EXISTS "Create own profile" ON public.profiles;
DROP POLICY IF EXISTS "Update own profile" ON public.profiles;
DROP POLICY IF EXISTS "Allow Insert Posts" ON public.posts;
DROP POLICY IF EXISTS "Allow Update Posts" ON public.posts;
DROP POLICY IF EXISTS "Allow Insert Comments" ON public.comments;
DROP POLICY IF EXISTS "Allow Insert Follows" ON public.follows;
DROP POLICY IF EXISTS "Allow Delete Follows" ON public.follows;
DROP POLICY IF EXISTS "Allow Insert Gems" ON public.gem_transactions;
DROP POLICY IF EXISTS "Allow Insert Blooms" ON public.blooms;
DROP POLICY IF EXISTS "Public Read Gems" ON public.gem_transactions;

CREATE POLICY "Create own profile" ON public.profiles
    FOR INSERT TO authenticated
    WITH CHECK (id = (SELECT auth.uid()));
CREATE POLICY "Update own profile" ON public.profiles
    FOR UPDATE TO authenticated
    USING (id = (SELECT auth.uid()))
    WITH CHECK (id = (SELECT auth.uid()));

CREATE POLICY "Create posts as self" ON public.posts
    FOR INSERT TO authenticated
    WITH CHECK (author_id = (SELECT auth.uid())::text);
CREATE POLICY "Update own posts" ON public.posts
    FOR UPDATE TO authenticated
    USING (author_id = (SELECT auth.uid())::text)
    WITH CHECK (author_id = (SELECT auth.uid())::text);

CREATE POLICY "Create comments as self" ON public.comments
    FOR INSERT TO authenticated
    WITH CHECK (author_id = (SELECT auth.uid())::text);
CREATE POLICY "Follow as self" ON public.follows
    FOR INSERT TO authenticated
    WITH CHECK (
        follower_id = (SELECT auth.uid())::text
        AND following_id <> (SELECT auth.uid())::text
    );
CREATE POLICY "Unfollow as self" ON public.follows
    FOR DELETE TO authenticated
    USING (follower_id = (SELECT auth.uid())::text);

CREATE POLICY "Read own gem transactions" ON public.gem_transactions
    FOR SELECT TO authenticated
    USING (
        user_id = (SELECT auth.uid())::text
        OR creator_id = (SELECT auth.uid())::text
    );
CREATE POLICY "Create own gem transactions" ON public.gem_transactions
    FOR INSERT TO authenticated
    WITH CHECK (user_id = (SELECT auth.uid())::text);
CREATE POLICY "Read own blooms" ON public.blooms
    FOR SELECT TO authenticated
    USING (
        user_id = (SELECT auth.uid())::text
        OR creator_id = (SELECT auth.uid())::text
    );
CREATE POLICY "Create own blooms" ON public.blooms
    FOR INSERT TO authenticated
    WITH CHECK (user_id = (SELECT auth.uid())::text);

-- Likes update a count on another creator's post, so use narrow RPCs that
-- require an authenticated caller and only mutate the requested counter.
CREATE OR REPLACE FUNCTION public.increment_likes(post_id TEXT)
RETURNS VOID
LANGUAGE plpgsql SECURITY DEFINER SET search_path = ''
AS $$
BEGIN
    IF (SELECT auth.uid()) IS NULL THEN
        RAISE EXCEPTION 'Sign in to like posts';
    END IF;
    UPDATE public.posts SET likes_count = likes_count + 1
    WHERE id::text = post_id;
END;
$$;
CREATE OR REPLACE FUNCTION public.decrement_likes(post_id TEXT)
RETURNS VOID
LANGUAGE plpgsql SECURITY DEFINER SET search_path = ''
AS $$
BEGIN
    IF (SELECT auth.uid()) IS NULL THEN
        RAISE EXCEPTION 'Sign in to unlike posts';
    END IF;
    UPDATE public.posts SET likes_count = GREATEST(0, likes_count - 1)
    WHERE id::text = post_id;
END;
$$;
REVOKE ALL ON FUNCTION public.increment_likes(TEXT) FROM PUBLIC, anon;
REVOKE ALL ON FUNCTION public.decrement_likes(TEXT) FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION public.increment_likes(TEXT) TO authenticated;
GRANT EXECUTE ON FUNCTION public.decrement_likes(TEXT) TO authenticated;

-- The original transfer RPC trusted a caller-supplied sender ID. Bind it to
-- auth.uid() before allowing any transfer, and reject invalid amounts.
CREATE OR REPLACE FUNCTION public.transfer_gems(sender_id TEXT, recipient_id TEXT, amount INT)
RETURNS BOOLEAN
LANGUAGE plpgsql SECURITY DEFINER SET search_path = ''
AS $$
DECLARE
    sender_balance BIGINT;
BEGIN
    IF (SELECT auth.uid()) IS NULL
       OR sender_id <> (SELECT auth.uid())::text
       OR recipient_id = sender_id
       OR amount <= 0 THEN
        RETURN FALSE;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM public.profiles WHERE id::text = recipient_id) THEN
        RETURN FALSE;
    END IF;
    SELECT reputation_score INTO sender_balance
    FROM public.profiles WHERE id::text = sender_id FOR UPDATE;
    IF sender_balance IS NULL OR sender_balance < amount THEN
        RETURN FALSE;
    END IF;
    UPDATE public.profiles SET reputation_score = reputation_score - amount
    WHERE id::text = sender_id;
    UPDATE public.profiles SET reputation_score = reputation_score + amount
    WHERE id::text = recipient_id;
    INSERT INTO public.gem_transactions (user_id, creator_id, type, amount, status)
    VALUES (sender_id, recipient_id, 'Gift', amount, 'Completed');
    RETURN TRUE;
END;
$$;
REVOKE ALL ON FUNCTION public.transfer_gems(TEXT, TEXT, INT) FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION public.transfer_gems(TEXT, TEXT, INT) TO authenticated;

COMMIT;
