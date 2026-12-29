# youchat-server

Backend service for **YouChat IM**, built with **Java 21**, **Spring Boot 3.3.3**, and **Maven**. Serves HTTP REST (`/api/*`), WebSocket (`/api/ws`), and offline push notifications (**Android Google FCM HTTP v1** + **iOS direct APNs HTTP/2**) on a single port.

## Architecture & Stack

- **Storage connectors** (`YOUCHAT_STORAGE_TYPE`): `firestore` (default on Cloud Run) | `mysql` | `memory`
- **Cache connectors** (`YOUCHAT_CACHE_TYPE`): `memory` (default on Cloud Run) | `redis`
- **Security**: Runtime-generated RSA keypair persisted in storage (`_system_config/jwt_rsa_keypair`), BCrypt password hashing, Access + Refresh dual-token rotation & revocation, `@AuthFilter` enforcement, captcha & IP rate limiting.
- **Push notifications**:
  - **Android (`FcmSender`)**: FCM HTTP v1 using Application Default Credentials (ADC), sending high-priority data-only payloads so the Android client handles channels, grouping, and tap-to-open routing uniformly.
  - **iOS (`ApnsSender`)**: Direct APNs HTTP/2 using an ES256 provider JWT signed with an Apple `.p8` key (cached 45 minutes), with automatic `sandbox`/`production` fallback on `BadDeviceToken` and automatic cleanup on `Unregistered` (`410`).
  - **Triggers**: Async dispatch on new direct messages (`ChatService`), friend requests, and accepted friend requests (`ContactService`).

## Production Environment (Google Cloud Starter Tier)

- **GCP Project**: `calm-spanner-d61wv` (Region: `us-west2`)
- **Database**: Firestore Enterprise named DB `youchat-db` (server-only default-deny [`firestore.rules`](firestore.rules))
- **Cloud Run Service**: `youchat-server` (latest revision `youchat-server-00002-6gd`)
- **Custom Domain**: `https://youchat-im.cloud.run` (WebSocket: `wss://youchat-im.cloud.run/api/ws`)
- **Default URL**: `https://youchat-server-821306830020.us-west2.run.app`
- **Firebase Android App**: `com.zzh.youchat` (`1:821306830020:android:56b4356130299eb43a6d91`)

## API Overview

Base path: `/api` (endpoints require `Authorization: Bearer <accessToken>` except health, captcha, register, login, and refresh).

| Category | Method & Path | Description |
| --- | --- | --- |
| Health | `GET /api/health` | Service status, active storage & cache types |
| Auth | `GET /api/auth/captcha` | Fetch image captcha |
| Auth | `POST /api/auth/register` | Register account with email & captcha |
| Auth | `POST /api/auth/login` | Issue Access + Refresh tokens |
| Auth | `POST /api/auth/refresh` | Rotate Refresh token |
| Auth | `POST /api/auth/logout` | Revoke tokens |
| Auth | `GET /api/auth/me` | Current authenticated user |
| Users | `GET /api/users/search` | Search by UID / email / nickname |
| Users | `GET /api/users/{uid}` | Get user profile |
| Users | `PUT /api/users/me` | Update current user profile |
| Users | `PUT /api/users/me/password` | Change password |
| Contacts | `GET /api/contacts` | List friends |
| Contacts | `POST /api/contacts/apply` | Send friend request |
| Contacts | `GET /api/contacts/applies` | List incoming & outgoing requests |
| Contacts | `POST /api/contacts/applies/{applyId}/handle` | `ACCEPT` / `REJECT` / `BLOCK` |
| Contacts | `DELETE /api/contacts/{contactUid}` | Delete friend |
| Chat | `GET /api/conversations` | List conversations with unread counts |
| Chat | `POST /api/conversations/direct` | Open/create direct conversation |
| Chat | `GET /api/conversations/{conversationId}/messages` | Sync (`afterSeq`) or paginate (`beforeSeq`) messages |
| Chat | `POST /api/conversations/{conversationId}/messages` | HTTP fallback send (idempotent via `clientMsgId`) |
| Chat | `POST /api/conversations/{conversationId}/read` | Update read cursor |
| Push | `POST /api/push/devices` | Register/re-bind FCM or APNs device token |
| Push | `POST /api/push/devices/unregister` | Remove device token on logout |
| Push | `GET /api/push/settings` | Get synced push preferences & channel readiness |
| Push | `PUT /api/push/settings` | Update `enabled`, `showPreview`, `sound`, `friendRequest`, `mutedConversationIds` |
| Push | `PUT /api/push/conversations/{conversationId}/mute` | Toggle per-conversation mute |
| Push | `POST /api/push/test` | Send test notification to registered devices |
| Groups | `/api/groups/**` | Group management scaffold (full group chat planned in P2) |

### WebSocket (`/api/ws`)

Authenticated on handshake with `Authorization: Bearer <accessToken>`. JSON frame format: `{ "type": "...", "requestId": "...", "payload": ... }`.

- Client → Server: `PING`, `SEND_MESSAGE`, `READ_RECEIPT`
- Server → Client: `CONNECTED`, `PONG`, `MESSAGE_ACK`, `NEW_MESSAGE`, `READ_RECEIPT`, `FRIEND_REQUEST`, `FRIEND_ACCEPTED`, `ERROR`

## Push Notification Configuration

| Environment Variable | Default | Purpose |
| --- | --- | --- |
| `YOUCHAT_PUSH_FCM_ENABLED` | `true` | Enable Android FCM sender |
| `YOUCHAT_PUSH_FCM_PROJECT_ID` | `${GCP_PROJECT_ID}` (`calm-spanner-d61wv`) | Firebase project ID for FCM HTTP v1 |
| `YOUCHAT_PUSH_APNS_ENABLED` | `true` | Enable iOS direct APNs sender |
| `APNS_TEAM_ID` | *(empty)* | Apple Developer Team ID (10 chars) |
| `APNS_KEY_ID` | *(empty)* | APNs Auth Key ID (`.p8`) |
| `APNS_BUNDLE_ID` | `com.zzh.youchat` | iOS app bundle ID (`apns-topic`) |
| `APNS_PRIVATE_KEY_BASE64` | *(empty)* | Base64-encoded `.p8` PEM or PKCS#8 DER bytes |
| `APNS_PRIVATE_KEY_P8` | *(empty)* | Raw `.p8` PEM text (alternative to Base64) |
| `APNS_DEFAULT_ENVIRONMENT` | `production` | Initial APNs host (`sandbox` or `production`) |

- **Android FCM IAM note**: If Cloud Run FCM sends return `403`, grant `roles/firebasecloudmessaging.admin` to the Cloud Run runtime service account (`821306830020-compute@developer.gserviceaccount.com`).
- **iOS APNs note**: When `APNS_TEAM_ID`, `APNS_KEY_ID`, and the `.p8` key are not set, `apnsConfigured` reports `false` cleanly and `/api/push/test` returns `NOT_CONFIGURED` without failing startup.

## Local Development

### Memory Mode (Quick Start)

```bash
mvn -B -DskipTests package
YOUCHAT_STORAGE_TYPE=memory YOUCHAT_CACHE_TYPE=memory PORT=8080 java -jar target/youchat-server.jar
```

Verify with `curl http://127.0.0.1:8080/api/health`.

### MySQL + Redis Profile

Initialize tables with [`src/main/resources/db/schema.sql`](src/main/resources/db/schema.sql) (also auto-creates `push_device` and `push_settings` at startup), then run with `SPRING_PROFILES_ACTIVE=mysql` and `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `REDIS_HOST`, `REDIS_PORT`, `REDIS_PASSWORD`.

## Deploying to Cloud Run (Starter Tier)

```bash
mvn -B -DskipTests package
CLOUDSDK_CORE_INTERACTIVE_UX_STYLE=OFF gcloud alpha run deploy youchat-server \
  --project=calm-spanner-d61wv \
  --billing-project=calm-spanner-d61wv \
  --source . --no-build --base-image=java21 --run-upload \
  --region=us-west2 --allow-unauthenticated \
  --max=1 --no-cpu-boost \
  --set-env-vars="YOUCHAT_STORAGE_TYPE=firestore,YOUCHAT_CACHE_TYPE=memory,GCP_PROJECT_ID=calm-spanner-d61wv,FIRESTORE_DATABASE_ID=youchat-db,YOUCHAT_PUSH_FCM_PROJECT_ID=calm-spanner-d61wv" \
  --labels=managed-by=antigravity --quiet
```

## Roadmap

See [`docs/ROADMAP.md`](docs/ROADMAP.md) (synced with `LingHunHuaShi/youchat-client/docs/ROADMAP.md`).
