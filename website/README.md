# C2C Website

Standalone responsive browser client for the C2C creator community app.

## Run locally

From the repository root:

```bash
python3 -m http.server 8000
```

Open <http://localhost:8000/website/>. The root URL forwards to this page.

You can also run a server from this directory:

```bash
cd website
python3 -m http.server 8000
```

Then open <http://localhost:8000>.

## Backend setup

`config.js` contains the browser-safe Supabase project URL and publishable key.
Never put a service-role key or other secret in browser code. Apply the project
schema and required migrations before using shared data. Review and apply
[`../supabase/website_security_patch.sql`](../supabase/website_security_patch.sql)
as the database owner before exposing the web client publicly. Add each local
or deployed website URL to Supabase Authentication redirect URLs.

When the community tables cannot be loaded, the site uses sample creators and
posts in local preview mode. Preview changes stay in that browser. It does not
process real gem purchases or bypass email confirmation.
