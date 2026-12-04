# Cloud Vault setup

The Cloud Vault is available to signed-in mechanic accounts at `/vault` in the frontend. It shows recent sales, orders, and private documents; document uploads are limited to PDF, PNG, and JPEG files up to 5 MB.

To enable document uploads:

1. Create a **private** Supabase Storage bucket, default name `eurogrip-documents`.
2. Set `SUPABASE_URL`, `SUPABASE_ANON_KEY`, `SUPABASE_STORAGE_BUCKET` (if using a different name), and `SUPABASE_SERVICE_ROLE_KEY` in the backend environment. Setting `SUPABASE_URL` also switches sign-in to Supabase phone OTP.
3. Keep the service-role key server-side. The app stores document metadata under the authenticated shop owner and only downloads files through the owner-checked Java API.

Without Storage configuration, sales and orders remain available and the page explains why document uploads are disabled.

The 3D scene loads Three.js v0.160.0 from jsDelivr only when the scene is visible. The service worker caches that pinned script after an online fetch; devices reporting less than 2 GB memory or at most 2 CPU cores use the local 2D canvas instead.
