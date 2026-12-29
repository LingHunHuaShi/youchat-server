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
| Users | `PUT /api/users/me/avatar` | Bind uploaded cropped avatar media |
| Users | `PUT /api/users/me/password` | Change password |
| Contacts | `GET /api/contacts` | List friends (with remark & group name) |
| Contacts | `PUT /api/contacts/{contactUid}` | Update friend remark & group name |
| Contacts | `GET /api/contacts/groups` | List friend group names |
| Contacts | `GET /api/contacts/blacklist` | List blocked users |
| Contacts | `POST /api/contacts/{targetUid}/block` | Block user |
| Contacts | `DELETE /api/contacts/{targetUid}/block` | Unblock user |
| Contacts | `POST /api/contacts/apply` | Send friend request |
| Contacts | `GET /api/contacts/applies` | List incoming & outgoing requests |
| Contacts | `POST /api/contacts/applies/{applyId}/handle` | `ACCEPT` / `REJECT` / `BLOCK` |
| Contacts | `DELETE /api/contacts/{contactUid}` | Delete friend |
| Groups | `GET /api/groups` / `GET /api/groups/search` | List joined groups / search active groups |
| Groups | `POST /api/groups` / `PUT /api/groups/{gid}` / `DELETE /api/groups/{gid}` | Create / update / dissolve group |
| Groups | `PUT /api/groups/{gid}/avatar` | Update group avatar media |
| Groups | `GET /api/groups/{gid}/members` | List group members & roles |
| Groups | `POST /api/groups/{gid}/invite` / `POST /api/groups/{gid}/join` | Invite friends or apply to join |
| Groups | `GET /api/groups/{gid}/requests` / `GET /api/groups/requests/pending` | List pending join requests |
| Groups | `POST /api/groups/{gid}/requests/{requestId}/handle` | `APPROVE` / `REJECT` join request |
| Groups | `DELETE /api/groups/{gid}/members/{targetUid}` / `POST /api/groups/{gid}/leave` | Kick member / leave group |
| Groups | `PUT /api/groups/{gid}/members/{targetUid}/role` / `POST /api/groups/{gid}/transfer` | Promote/demote admin / transfer owner |
| Groups | `PUT /api/groups/{gid}/members/me` | Update my nickname in group |
| Chat | `GET /api/conversations` | List direct & group conversations (pinned first) |
| Chat | `POST /api/conversations/direct` | Open/create direct conversation |
| Chat | `PUT /api/conversations/{conversationId}/pin` | Pin or unpin conversation |
| Chat | `POST /api/conversations/{conversationId}/clear` | Clear conversation history for current user |
| Chat | `DELETE /api/conversations/{conversationId}` | Hide/delete conversation (`?clearHistory=true`) |
| Chat | `GET /api/conversations/{conversationId}/messages` | Sync (`afterSeq`) or paginate (`beforeSeq`) messages |
| Chat | `POST /api/conversations/{conversationId}/messages` | Send text/media/reply/`@mention` message (idempotent via `clientMsgId`) |
| Chat | `POST /api/conversations/{conversationId}/messages/{msgId}/recall` | Recall message (within 2 min or by group owner/admin) |
| Chat | `POST /api/conversations/forward` | Single or merged forward messages |
| Chat | `GET /api/conversations/{conversationId}/messages/{seq}/readers` | Group/direct read & unread reader list |
| Chat | `GET /api/conversations/{conversationId}/read-state` | Per-member read cursors |
| Chat | `POST /api/conversations/{conversationId}/read` | Update read cursor |
| Media | `POST /api/media/presign` | Presign upload URL (object storage or HMAC direct-upload) |
| Media | `PUT /api/media/direct-upload/{mediaId}` | Signed direct upload endpoint (`firestore`/`local`/`memory`) |
| Media | `POST /api/media/{mediaId}/complete` | Finalize upload & generate image thumbnail |
| Media | `GET /api/media/{mediaId}` / `GET /api/media/{mediaId}/meta` | Download (supports `Range` 206, `ETag`) / metadata |
| Push | `POST /api/push/devices` | Register/re-bind FCM or APNs device token |
| Push | `POST /api/push/devices/unregister` | Remove device token on logout |
| Push | `GET /api/push/settings` | Get synced push preferences & channel readiness |
| Push | `PUT /api/push/settings` | Update `enabled`, `showPreview`, `sound`, `friendRequest`, `mutedConversationIds` |
| Push | `PUT /api/push/conversations/{conversationId}/mute` | Toggle per-conversation mute |
| Push | `POST /api/push/test` | Send test notification to registered devices |

### WebSocket (`/api/ws`)

Authenticated on handshake with `Authorization: Bearer <accessToken>`. JSON frame format: `{ "type": "...", "requestId": "...", "payload": ... }`.

- Client → Server: `PING`, `SEND_MESSAGE`, `READ_RECEIPT`, `TYPING`, `RECALL_MESSAGE`
- Server → Client: `CONNECTED`, `PONG`, `MESSAGE_ACK`, `NEW_MESSAGE`, `MESSAGE_RECALLED`, `READ_RECEIPT`, `TYPING`, `FRIEND_REQUEST`, `FRIEND_ACCEPTED`, `GROUP_UPDATED`, `GROUP_JOIN_REQUEST`, `GROUP_MEMBER_REMOVED`, `GROUP_DISMISSED`, `ERROR`

## Media Storage & Push Configuration

| Environment Variable | Default | Purpose |
| --- | --- | --- |
| `YOUCHAT_MEDIA_STORAGE_TYPE` | `firestore` | Pluggable media blob store (`firestore` / `s3` / `local` / `memory`) |
| `YOUCHAT_MEDIA_SIGNING_SECRET` | *(derived from RSA pubkey)* | HMAC-SHA256 secret for signed upload/download URLs |
| `YOUCHAT_S3_ENDPOINT` | *(empty)* | S3 / Cloudflare R2 / MinIO endpoint URL |
| `YOUCHAT_S3_REGION` | `us-east-1` | S3 signing region (`auto` for R2) |
| `YOUCHAT_S3_BUCKET` | *(empty)* | Target object storage bucket |
| `YOUCHAT_S3_ACCESS_KEY` / `YOUCHAT_S3_SECRET_KEY` | *(empty)* | S3 SigV4 credentials |
| `YOUCHAT_CHAT_RECALL_WINDOW_MS` | `120000` | Self-recall time window (ms) |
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
YOUCHAT_STORAGE_TYPE=memory YOUCHAT_CACHE_TYPE=memory YOUCHAT_MEDIA_STORAGE_TYPE=memory PORT=8080 java -jar target/youchat-server.jar
```

Verify with `curl http://127.0.0.1:8080/api/health`.

### MySQL + Redis Profile

Initialize tables with [`src/main/resources/db/schema.sql`](src/main/resources/db/schema.sql) (also auto-creates `push_device`, `push_settings`, `group_member`, `group_join_request`, and `media_object` at startup), then run with `SPRING_PROFILES_ACTIVE=mysql` and `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `REDIS_HOST`, `REDIS_PORT`, `REDIS_PASSWORD`.

## Deploying to Cloud Run (Starter Tier)

```bash
mvn -B -DskipTests package
CLOUDSDK_CORE_INTERACTIVE_UX_STYLE=OFF gcloud alpha run deploy youchat-server \
  --project=calm-spanner-d61wv \
  --billing-project=calm-spanner-d61wv \
  --source . --no-build --base-image=java21 --run-upload \
  --region=us-west2 --allow-unauthenticated \
  --max=1 --no-cpu-boost \
  --set-env-vars="YOUCHAT_STORAGE_TYPE=firestore,YOUCHAT_CACHE_TYPE=memory,YOUCHAT_MEDIA_STORAGE_TYPE=firestore,GCP_PROJECT_ID=calm-spanner-d61wv,FIRESTORE_DATABASE_ID=youchat-db,YOUCHAT_PUSH_FCM_PROJECT_ID=calm-spanner-d61wv" \
  --labels=managed-by=antigravity --quiet
```

## Roadmap

See [`docs/ROADMAP.md`](docs/ROADMAP.md) (synced with `LingHunHuaShi/youchat-client/docs/ROADMAP.md`).
