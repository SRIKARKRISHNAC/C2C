_C2C — Product Requirements Document (Condensed) · v1.0_ 

# **C2C** 

_Creator-First Social Media Platform — Product Requirements Document_ 

|**Founder**|**Status**|**Version**|**Last Updated**|
|---|---|---|---|
|C. Srikar Krishna|Planning Phase|1.0 (Condensed)|August 2026|



## **1. Executive Summary** 

C2C is a creator-first social media platform built to fix what mainstream platforms get wrong: optimizing for watch time and engagement at any cost, at the expense of content quality, creator wellbeing, and audience trust. Instead of rewarding virality, C2C is built around a Reputation Score (RS) — a transparent metric that measures a creator's originality, consistency, and community trust over time. Positive contribution raises RS; verified violations lower it. RS becomes the foundation for content visibility, monetization eligibility, and creator rank. 

### **Vision & Mission** 

Vision: become the world's most trusted creator platform, where originality and reputation matter more than manipulation or artificial engagement. 

Mission: replace engagement-first algorithms with a reputation-driven ecosystem that rewards consistency and positive community impact, encouraging creators to build lasting audience relationships rather than chase viral moments. 

### **Problems C2C Solves** 

- Addiction-first design: recommendation systems optimized for session length over content quality. 

- Quantity over quality: creators pressured to post constantly rather than meaningfully. 

- Fake engagement: bots, purchased followers, and engagement farms distort fair competition. 

- Creator burnout: constant algorithm changes drive frustration and inconsistent income. 

- Trust deficit: follower counts don't signal authenticity or credibility. 

### **Core Philosophy & Objectives** 

Five guiding principles: Originality over imitation · Reputation earned, not purchased · Fair opportunity regardless of account size · Healthy community standards · Sustainable, multi-channel creator economy. 

Key objectives: build a creator-first ecosystem; launch the Reputation Score framework; reduce spam and fake engagement; establish sustainable monetization; maintain transparency; support long-term creator growth over short-term virality. 

## **2. Product Overview** 

### **Target Users** 

- Creators — publish original video, image, and educational/entertainment content; goals: trusted audience, RS growth, rank unlocks, monetization. 

- Viewers — discover quality creators, support them via engagement and Gems, build personalized feeds. 

- Moderators & Admins — review reports, enforce guidelines, manage verification, prevent spam/abuse. 

### **Registration & Profiles** 

Registration collects name, username, DOB, country, email, mobile, and password, enforced under a strict One Account Per Person policy (email, phone, and device-fingerprint verification) to curb bots and ban evasion. Profiles surface identity and credibility together: Reputation Score, Creator Rank, followers/following, posts, views, and saves — not follower count alone. 

Page 1 of 4 

_C2C — Product Requirements Document (Condensed) · v1.0_ 

### **Feed, Content & Core Interactions** 

The Home Feed ranks on Reputation Score, originality, watch completion, saves, and creator consistency — not follower count — to give new creators fair discovery while still rewarding proven quality. MVP content types: short videos (primary), images with captions; text posts, long-form video, and 24-hour stories are planned post-MVP. 

Posting flow: select media → caption → category → tags → preview → publish. Interactions are weighted by intent: Likes are low-effort positive signals; Saves signal lasting value and carry more weight; Shares extend reach off-platform (WhatsApp, Messages, copy link); Follows personalize the feed without guaranteeing inclusion in it. Search covers creators, hashtags, categories, and posts, with voice/semantic/AI-assisted discovery planned. 

### **Creator Dashboard & MVP Scope** 

Creators get a dashboard covering Performance (views, likes, saves, shares, comments), Reputation (current RS, growth, rank progress, violations), Earnings (Gems, payouts, revenue history), and Content Insights (retention, engagement, top posts). 

MVP scope: registration, profiles, feed, posting, likes/comments/saves/shares, search, notifications, creator dashboard, Reputation Score integration, creator ranks, and moderation with basic reporting. Live streaming, DMs, marketplace, and advanced analytics are future releases. 

## **3. Reputation Score (RS)** 

RS is C2C's foundation: a composite, transparent metric — not follower count — that determines content visibility, monetization eligibility, and creator rank. Every creator starts equal; growth is earned through Reputation Points (RP), which accumulate from positive engagement and are reduced by verified violations. 

### **Reputation Points — Initial Values** 

|**Positive Action**|**RP**|**Violation**|**Penalty**|
|---|---|---|---|
|View|+10|Confirmed Report|−100|
|Like|+15|Spam Activity|−250|
|Save|+25|Fake Engagement|−300|
|Share|+20|Harassment|−400|
|Meaningful Comment|+18|Copyright Strike|−500|
|Follow|+30|Hate Speech|−500|
|Profile Visit|+2|Repeated Violations|Variable|



Formula: RS = Total Increase RP − Total Decrease RP. Penalties apply only after moderation verification; false reports never affect RS. 

### **Reputation Levels** 

|**Rank**|**RS Range**|**Rank**|**RS Range**|
|---|---|---|---|
|Bronze|0 – 5,000|Diamond|200,001 – 500,000|
|Silver|5,001 – 20,000|Elite|500,001 – 1,000,000|
|Gold|20,001 – 75,000|Legendary|1,000,001 – 5,000,000|
|Platinum|75,001 – 200,000|Icon|Above 5,000,000|



Higher ranks unlock discoverability, verification eligibility, monetization access, better analytics, and priority support — rewarding sustained contribution over short-lived popularity. 

### **Integrity & Transparency** 

An anti-cheat layer screens for bot views, purchased followers, click farms, coordinated engagement groups, and duplicate accounts (cross-checked via relationship and IP signals), flagging and suspending offenders while penalizing the benefiting creator. Creators can view exactly where RP was gained or lost, penalty history, appeals, and rank progress — reputation changes are never a black box. 

Page 2 of 4 

_C2C — Product Requirements Document (Condensed) · v1.0_ 

### **The Bloom Effect — Reputation Visualization** 

The Bloom Effect makes reputation felt, not just measured. Each viewer has a personal, slowly-rotating 3D “garden.” A bloom is only planted from deep, deliberate engagement — a save, a full rewatch, or an in-timeline reaction — never a passive scroll or like, keeping the garden meaningful rather than cluttered. Over roughly seven days the seed validates against the creator's standing (identity-verified, not flagged) and sprouts; from there it evolves continuously with that creator's real RS: 

- Growth — the bloom gains petals as RS climbs a tier, and cascades into multiple blooms on a viral spike; it holds steady, quiet, while RS is flat. 

- Wilt — a gentle, reversible decline over 2–3 weeks if a creator stagnates for 60+ days; the bloom re-opens the moment they rebound. Only a ban or severe downgrade produces a permanent “fossil” — honest history, never a shaming mechanic. 

- Biomes & social layer — blooms of the same category cluster into biomes (e.g., many food creators form a kitchen biome), and opt-in friend visits let others view — never take from — a garden, with screenshots serving as organic, brand-forward invitations to install C2C. 

- Seasons & yearbook — the garden's ambience shifts every 8 weeks without resetting progress, and each C2C anniversary renders it into a keepsake poster — no leaderboard, just a portrait of a year of taste. 

Because it is driven entirely by the same RS a bloom cannot be bought, farmed, or gamed independently — it is Reputation Score made visible and emotionally legible, reinforcing the platform's core bet that durable trust, not virality, is what's worth growing. 

## **4. Creator Economy** 

### **Revenue Model** 

C2C monetizes primarily through Gems — a prepaid virtual currency (not cryptocurrency; cannot be mined, traded, or appreciate in value) that viewers purchase and gift to creators as voluntary appreciation. Future channels include a premium membership, brand collaboration tools, and limited, clearly labeled, non-intrusive advertising. 

|**Purchase**<br>**Gems Received**|
|---|
|₹99<br>100 Gems|
|₹249<br>260 Gems|
|₹499<br>550 Gems|
|₹999<br>1,200 Gems|



### **Revenue Distribution** 

Gem purchases flow through: payment gateway → GST/taxes → platform fee → creator earnings. A target 30% platform fee funds cloud storage, CDN, moderation, video processing, security, payment processing, legal compliance, and support — the infrastructure required to keep the platform financially sustainable without giving away all revenue. 

## **5. Moderation & Success Metrics** 

### **Community & Moderation** 

Moderation is directly wired into Reputation Score: verified copyright claims, harassment, hate speech, spam, and communityguideline violations reduce RS, while unverified or false reports do not. The MVP ships with a basic reporting and appeals system; expanded guidelines, escalation workflows, and appeals tooling are formalized as companion Community Guidelines and Terms of Service documents. 

### **Success Metrics** 

- Monthly active creators and creator retention (30/90/180-day). 

- Average Reputation Score growth and percentage of original content. 

- Report accuracy rate and community trust indicators. 

Page 3 of 4 

_C2C — Product Requirements Document (Condensed) · v1.0_ 

- Creator earnings and average watch satisfaction (not raw watch time). 

### **Conclusion** 

C2C's core bet is that reputation — earned through originality, consistency, and trust — outperforms raw popularity as the basis for a healthy creator ecosystem. Success will be measured by community strength and creator sustainability, not downloads alone. This condensed PRD captures the guiding vision, product scope, reputation mechanics, and monetization model; supporting documents (Community Guidelines, Technical Design Document, Privacy Policy) will formalize implementation detail as development progresses. 

Page 4 of 4 

