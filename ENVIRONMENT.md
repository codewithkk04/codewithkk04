# Environment variables

This backend reads **all** credentials from the environment. There are no API
keys or passwords committed to the repository — only development fallbacks that
are documented below.

## Required in production

| Variable | Used by | Example / notes |
|---|---|---|
| `MYSQL_URL` | `spring.datasource.url` | **Must be a JDBC URL**: `jdbc:mysql://HOST:PORT/DB?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC` |
| `SPRING_DATASOURCE_USERNAME` | Spring datasource | DB user. Alternative: embed `user:pass@` inside `MYSQL_URL`. |
| `SPRING_DATASOURCE_PASSWORD` | Spring datasource | DB password. Keeping this separate avoids URL-encoding problems with `@ : / ? #`. |
| `JWT_SECRET` | `JwtUtil` | Long random string (32+ chars). **Do not** use the dev default: it is public in git history. |
| `CORS_ALLOWED_ORIGINS` | `SecurityConfig` | Comma-separated browser origins, e.g. `https://codewithkk-notes-beta.vercel.app`. |
| `CLOUDINARY_CLOUD_NAME` | `CloudinaryConfig` | Cloudinary dashboard → Product Environment Credentials. |
| `CLOUDINARY_API_KEY` | `CloudinaryConfig` | Same place. |
| `CLOUDINARY_API_SECRET` | `CloudinaryConfig` | Same place. **Secret.** |
| `RAZORPAY_KEY_ID` | `RazorpayConfig` | Razorpay dashboard → Account & Settings → API Keys. Public (sent to browser). |
| `RAZORPAY_KEY_SECRET` | `RazorpayConfig` | Same place. **Secret.** |

## Optional / development defaults

| Variable | Default | Notes |
|---|---|---|
| `PORT` | `8080` | Railway/Render inject this automatically; the Dockerfile also defaults it. Do **not** set it manually. |
| `ADMIN_EMAIL` | `admin@codewithkk.com` | Email of the seeded admin on a fresh DB. |
| `ADMIN_PASSWORD` | `admin123` | Password of the seeded admin. **Change in production.** Only used when the admin does not already exist. |
| `MYSQL_URL` (unset) | `jdbc:mysql://root:@localhost:3306/codewithkk...` | Local development only. |
| `JWT_SECRET` (unset) | dev secret | App starts but logs a loud warning. Never acceptable in production. |
| `CORS_ALLOWED_ORIGINS` (unset) | `*` | Allows every origin. Fine for local dev, tighten for production. |

## Frontend (Vercel)

The browser only needs the API base URL. Razorpay is configured **only** on the
backend — `/api/payment/create-order` returns the public key id to the checkout
script.

| Variable | Example |
|---|---|
| `VITE_API_BASE_URL` | `https://<backend-domain>` |

## Railway: cleaning up the environment

Railway's MySQL plugin exposes many variables on the **MySQL** service. The
backend service does **not** need most of them — keep only what the app reads.

### Keep on the backend service
```
MYSQL_URL
SPRING_DATASOURCE_USERNAME
SPRING_DATASOURCE_PASSWORD
JWT_SECRET
CORS_ALLOWED_ORIGINS
CLOUDINARY_CLOUD_NAME
CLOUDINARY_API_KEY
CLOUDINARY_API_SECRET
RAZORPAY_KEY_ID
RAZORPAY_KEY_SECRET
```

### Recommended values (using Railway references)
`MySQL` below is the **service name** of your database in Railway — adjust if
yours is named differently.

```
MYSQL_URL=jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/${{MySQL.MYSQLDATABASE}}?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
SPRING_DATASOURCE_USERNAME=${{MySQL.MYSQLUSER}}
SPRING_DATASOURCE_PASSWORD=${{MySQL.MYSQLPASSWORD}}
```

### Delete from the backend service
These are duplicates of values already resolved by the references above, or are
not read by the app at all:

- `MYSQLHOST`, `MYSQLPORT`, `MYSQLDATABASE`, `MYSQLUSER`, `MYSQLPASSWORD`
- `MYSQL_URL` in the `mysql://...` form (Railway provides this on the MySQL
  service; the backend needs the `jdbc:mysql://` form only)
- `MYSQL_PUBLIC_URL`, `MYSQL_PRIVATE_URL`, `DATABASE_URL`
- `PORT` (Railway injects it)
- Any manually copied `RAILWAY_*` values (Railway manages these)

> Do **not** delete variables on the **MySQL** service itself — those are what
> the `${{MySQL.*}}` references read from. Only prune the **backend** service.

### If you prefer a single URL instead
You can drop `SPRING_DATASOURCE_USERNAME/PASSWORD` and embed the credentials:
```
MYSQL_URL=jdbc:mysql://${{MySQL.MYSQLUSER}}:${{MySQL.MYSQLPASSWORD}}@${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/${{MySQL.MYSQLDATABASE}}?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
```
This works only if the password contains no characters that need URL encoding.
The three-variable form above is safer.

## Startup warnings

The app logs (but does not crash) when something is missing:

- **JWT**: `Using the DEVELOPMENT JWT secret` — set `JWT_SECRET`.
- **Cloudinary**: `Cloudinary is NOT configured (...) Falling back to local disk`
  — uploads will be lost on redeploy.
- **Razorpay**: `Razorpay is NOT configured` / `Razorpay check FAILED` — checkout
  will fail.

All three should be clean in a healthy production log.

## Database URL validation

`BackendApplication` checks `MYSQL_URL` before Spring starts. If it is not a
`jdbc:` URL (for example Railway's native `mysql://...`), the app exits with a
clear message instead of an opaque driver error. The URL is never logged.

## Payment pricing

`POST /api/payment/create-order` takes a `bundleId`. Prices live in
`PaymentService.BUNDLE_PRICES` (`interview`=22, `notes`=22, `combo`=39) and are
resolved server-side; the browser cannot choose an amount. Currency is fixed to
`INR`. A request that sends only `amount` is accepted only if it equals one of
those prices (backwards compatibility).

## Build and test

From the backend directory:

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"   # or your JDK 17 path
.\mvnw.cmd clean test                              # uses in-memory H2, no MySQL needed
.\mvnw.cmd -DskipTests package                     # produces target/backend-0.0.1-SNAPSHOT.jar
```

From the frontend directory:

```powershell
npm install
npm run build
```

