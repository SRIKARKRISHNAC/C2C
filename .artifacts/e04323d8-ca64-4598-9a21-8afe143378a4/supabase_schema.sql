-- Enable necessary extensions
create extension if not exists "uuid-ossp";

-- PROFILES TABLE
create table profiles (
  id uuid references auth.users on delete cascade not null primary key,
  username text unique not null,
  display_name text,
  avatar_url text,
  cover_url text,
  bio text,
  reputation_score bigint default 0,
  follower_count int default 0,
  following_count int default 0,
  post_count int default 0,
  total_views bigint default 0,
  is_verified boolean default false,
  country text,
  updated_at timestamp with time zone default timezone('utc'::text, now()) not null
);

-- POSTS TABLE
create table posts (
  id uuid default uuid_generate_v4() primary key,
  author_id uuid references profiles(id) on delete cascade not null,
  caption text,
  media_urls text[] default '{}',
  content_type text not null,
  category text not null,
  tags text[] default '{}',
  likes_count int default 0,
  comments_count int default 0,
  saves_count int default 0,
  shares_count int default 0,
  created_at timestamp with time zone default timezone('utc'::text, now()) not null
);

-- COMMENTS TABLE
create table comments (
  id uuid default uuid_generate_v4() primary key,
  post_id uuid references posts(id) on delete cascade not null,
  author_id uuid references profiles(id) on delete cascade not null,
  content text not null,
  parent_comment_id uuid references comments(id),
  likes_count int default 0,
  created_at timestamp with time zone default timezone('utc'::text, now()) not null
);

-- FOLLOWS TABLE
create table follows (
  follower_id uuid references profiles(id) on delete cascade not null,
  following_id uuid references profiles(id) on delete cascade not null,
  created_at timestamp with time zone default timezone('utc'::text, now()) not null,
  primary key (follower_id, following_id)
);

-- GEMS TRANSACTIONS
create table gem_transactions (
  id uuid default uuid_generate_v4() primary key,
  user_id uuid references profiles(id) on delete cascade not null,
  creator_id uuid references profiles(id),
  amount int not null,
  price_inr decimal(10, 2),
  type text not null, -- 'purchase', 'gift', 'payout'
  status text not null,
  created_at timestamp with time zone default timezone('utc'::text, now()) not null
);

-- ROW LEVEL SECURITY (RLS)
alter table profiles enable row level security;
alter table posts enable row level security;
alter table comments enable row level security;
alter table follows enable row level security;
alter table gem_transactions enable row level security;

-- Policies for profiles
create policy "Public profiles are viewable by everyone." on profiles for select using (true);
create policy "Users can update own profile." on profiles for update using (auth.uid() = id);

-- Policies for posts
create policy "Posts are viewable by everyone." on posts for select using (true);
create policy "Users can create posts." on posts for insert with check (auth.uid() = author_id);
create policy "Users can update own posts." on posts for update using (auth.uid() = author_id);

-- Set up Realtime
alter publication supabase_realtime add table posts, comments, profiles;
