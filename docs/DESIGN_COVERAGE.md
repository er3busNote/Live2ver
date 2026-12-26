# 설계서 대비 구현 현황 (`DESIGN_COVERAGE.md`)

> 기준 문서: [`docs/ARCHITECTURE_DESIGN.md`](./ARCHITECTURE_DESIGN.md)  
> 최종 갱신일: 2026-12-26  
> 상태 표기: `✅ 구현 완료` | `🟡 부분 구현(스텁/기본형 포함)` | `⬜ 미구현`

이 문서는 전체 시스템 상세 설계서 기준으로 현재 저장소에 **구현된 항목**과 **아직 구현되지 않은 항목**을 정확히 구분하여 추적합니다.

---

## 1. Backend 모듈 현황 (`api/`)

| 모듈 | 우선순위 | 상태 | 구현 내역 | 미구현 / 보완 필요 항목 |
| --- | :---: | :---: | --- | --- |
| `common` | P0 | ✅ | `ApiResponse<T>`, `BusinessException`, `ErrorCode`, `GlobalExceptionHandler`(`@RestControllerAdvice`), JWT 보안 필터/핸들러, CORS, `RedisStateService`, `RabbitConfig`, Transactional Outbox(`OutboxEvent`, `OutboxService`, `OutboxPublisher`) | OpenTelemetry 분산 추적, 공통 Rate Limit 필터, API 문서(OpenAPI/Swagger) |
| `auth` | P0 | ✅ | 회원가입(`/signup`), 로그인(`/login`), 로그아웃(`/logout`), DB 기반 Refresh Token Rotation(`/refresh`), 소셜 로그인 연동(`/social/{provider}`), 이메일/휴대전화 인증 API(`/verify/*`) | 실제 OAuth 공급자(Google/Apple/Kakao 등) 토큰 검증, 실제 이메일/SMS 발송 연동 |
| `member` | P0 | ✅ | 내 정보 조회/수정(`/members/me`), 공개 프로필(`/members/{memberId}`), 기기 등록(`/members/me/devices`), 역할(`MEMBER_ROLE`) 관리 | `MEMBER_PROFILE`, `MEMBER_LOGIN` 이력 테이블 및 회원 탈퇴(소프트 삭제) API |
| `live` | P0 | ✅ | 방송방 생성/수정/조회/목록/시작/종료, 입장/퇴장(Redis 시청자 수 증감), 게스트 초대/수락/거절/퇴장, 모더레이터 지정/해제, Outbox 이벤트 발행 | 배틀(Battle) 도메인 및 API, `LIVE_TAG`, `LIVE_REPORT`, `LIVE_STATISTICS`, 방송 잠금/해제 API |
| `media` | P0 | 🟡 | LiveKit HS256 참가 토큰 발급(호스트/승인 게스트만 `canPublish=true`), RTMP Ingress/Egress 녹화 상태 DB 관리, LiveKit Webhook 수신 및 Outbox 기록 | 실제 LiveKit Server SDK/Twirp HTTP 호출(현재 mock 모드 포함), LiveKit Webhook `Authorization` JWT 본문 `sha256` 검증, HLS/LL-HLS 패키징·CDN URL 연동, FFmpeg 후처리 워커 |
| `chat` | P0 | 🟡 | 최근 채팅 조회, 채팅 저장(`clientMessageId` 멱등 중복 방지), 삭제(소프트 삭제), 채팅 금지/해제, Outbox 이벤트 발행 | Redis 최근 메시지 캐시, 채팅 고정(`CHAT_PIN`), 리액션(`CHAT_MESSAGE_REACTION`), OpenSearch 색인, 보존기간 아카이빙 |
| `realtime` | P0 | ✅ | Spring Boot `OutboxPublisher` → RabbitMQ `live2ver.events` 토픽 교환기 → Go Gateway 연동 인터페이스 구현 | 실패(`FAILED`) Outbox 이벤트 재처리 관리자 API 및 DLQ(Dead Letter Queue) 구성 |
| `admin` | P0 | ✅ | `ADMIN` RBAC, 회원/방송/신고/정산 목록 조회, 방송 강제 종료, 신고 처리, 회원 제재, 정산 승인/반려, Outbox 통계, 감사 로그(`ADMIN_LOG`) | 관리자 전용 웹 대시보드(UI), 관리자 2FA/추가 인증, 시스템 설정(`SYSTEM_CONFIG`) |
| `social` | P1 | 🟡 | 팔로우/언팔로우, 차단/차단해제, 팔로워/팔로잉 목록, 게시물 작성/피드/좋아요/댓글, 신고 접수 | 차단 사용자 피드/채팅 필터링, DM(`DM_ROOM`, `DM_MEMBER`, `DM_MESSAGE`), 친구 개념, 피드 페이지네이션 |
| `payment` | P1 | 🟡 | 코인 상품 조회, 주문 생성, 멱등 결제 승인(지갑 적립 트랜잭션 연동), 환불(원장 반대 거래 보정), Webhook HMAC-SHA256 서명 검증 | 실제 PG(토스/Stripe 등) API 승인·취소 연동, Apple IAP / Google Play Billing 영수증 검증, Webhook 원거래 상태 대사 로직 |
| `wallet` | P1 | ✅ | 지갑 조회, 원장 조회, 비관적 행 잠금(`PESSIMISTIC_WRITE`) + Append-only `WALLET_LEDGER` + `(MEMBER_ID, IDEMPOTENCY_KEY)` 멱등성 | `WALLET_HOLD`(DDL만 존재) 엔티티/서비스 연동, `WALLET_ADJUSTMENT` 관리자 수동 보정 API, 원장 감사/대사 배치 |
| `gift` | P1 | 🟡 | 선물 목록, 선물 전송(설계서 5.8 단일 DB 트랜잭션: 멱등성 → 세션 확인 → 지갑 차감/원장 → 크리에이터 수익 적립 → 전송 기록 → Outbox 발행) | `GIFT_ANIMATION`, `GIFT_COMBO`, 실시간 후원 랭킹·최고 후원자 집계 |
| `creator` | P1 | ✅ | 크리에이터 자동 생성 및 역할 부여, 수익 적립(수수료 30% / 수익 70% 기본값), 수익 내역, 대시보드 | `CREATOR_CONTRACT`, `CREATOR_MISSION`, 크리에이터 레벨 승급 로직 |
| `settlement` | P1 | ✅ | 출금 신청 시 `RESERVED_BALANCE` 즉시 예약(홀드), 승인 시 예약 확정, 반려 시 출금 가능 잔액 복구, 상태 이력(`SETTLEMENT_HISTORY`) 기록, Outbox 발행 | `SETTLEMENT_DETAIL`, 실제 계좌 실명 인증/이체 연동, 지급 결과 대사 배치 |
| `notification` | P1 | 🟡 | 알림 엔티티/서비스/API(목록, 읽지 않은 수, 읽음 처리) | RabbitMQ 알림 Consumer 워커, FCM/APNs 푸시 발송 연동 |
| `moderation` | P1 | 🟡 | 신고 접수/목록/처리, 제재 등록(`SUSPEND`/`BAN` 시 회원 상태 변경 연동) | 제재 해제 API, AI 영상·음성·채팅 자동 탐지 파이프라인 및 Risk Scoring |
| `content` | P2 | ⬜ | 미구현 | 숏폼/VOD 업로드, 트랜스코딩, `CONTENT`, `CONTENT_FILE`, `CONTENT_COMMENT` |
| `fanclub` | P2 | ⬜ | 미구현 | `FANCLUB`, `FANCLUB_MEMBER`, VIP 등급/혜택 |
| `ranking` | P2 | ⬜ | 미구현 | Redis Sorted Set 기반 인기/후원 랭킹 API 및 주기적 스냅샷 |
| `analytics` | P2 | ⬜ | 미구현 | 통계 집계 워커, 방송/매출/유저 분석 API |
| `agency` | P3 | ⬜ | 미구현 | 에이전시/소속 크리에이터 관리 |

---

## 2. 데이터베이스 테이블 현황 (Prefix 미사용)

### Flyway 적용 완료 (총 35개 테이블)
- **V1 (`V1__init_core_schema.sql`)**: `MEMBER`, `MEMBER_ROLE`, `MEMBER_AUTH_PROVIDER`, `REFRESH_TOKEN`, `MEMBER_DEVICE`, `LIVE_CATEGORY`, `LIVE_ROOM`, `LIVE_SESSION`, `LIVE_GUEST`, `LIVE_MODERATOR`, `LIVE_INGRESS`, `LIVE_RECORDING`, `LIVE_CHAT`, `LIVE_CHAT_BAN`, `OUTBOX_EVENT`, `ADMIN_LOG`
- **V2 (`V2__init_monetization_and_social_schema.sql`)**: `MEMBER_FOLLOW`, `MEMBER_BLOCK`, `SOCIAL_POST`, `SOCIAL_POST_LIKE`, `SOCIAL_POST_COMMENT`, `WALLET`, `WALLET_LEDGER`, `WALLET_HOLD`, `PAYMENT_PRODUCT`, `PAYMENT`, `PAYMENT_REFUND`, `GIFT_ITEM`, `GIFT_SEND`, `CREATOR`, `CREATOR_EARNING`, `SETTLEMENT`, `SETTLEMENT_HISTORY`, `NOTIFICATION`, `REPORT`, `SANCTION`
- **V3 (`V3__seed_initial_data.sql`)**: `LIVE_CATEGORY`, `PAYMENT_PRODUCT`, `GIFT_ITEM` 기본 시드 데이터

### 설계서 4.8 중 미구현 테이블
- `MEMBER_PROFILE`, `MEMBER_LOGIN`
- `LIVE_REPORT`, `LIVE_TAG`, `LIVE_STATISTICS`
- `CHAT_MESSAGE_REACTION`, `CHAT_PIN`
- `WALLET_ADJUSTMENT` (참고: `WALLET_HOLD`는 DDL만 생성, JPA 미연동)
- `GIFT_ANIMATION`, `GIFT_COMBO`
- `CREATOR_CONTRACT`, `CREATOR_MISSION`
- `SETTLEMENT_DETAIL`
- `DM_ROOM`, `DM_MEMBER`, `DM_MESSAGE`
- `CONTENT`, `CONTENT_FILE`, `CONTENT_COMMENT`
- `FANCLUB`, `FANCLUB_MEMBER`
- `SYSTEM_CONFIG`

---

## 3. Go Realtime Gateway 현황 (`realtime-gateway/`)

| 항목 | 상태 | 상세 |
| --- | :---: | --- |
| WebSocket 엔드포인트 (`/ws/v1`) | ✅ | `AUTH` 초기 프레임 JWT 검증 (URL 쿼리 노출 방지), `PING`/`PONG` 하트비트 |
| 다중 기기 연결 관리 | ✅ | `ConnectionID`와 `MemberID` 분리 |
| 룸 입장/퇴장 & 브로드캐스트 | ✅ | `ROOM_JOIN`, `ROOM_JOINED`, `ROOM_LEAVE`, `ROOM_LEFT`, `VIEWER_COUNT` |
| 채팅 전달 & 중복 제거 | ✅ | `CHAT_SEND` → `CHAT_MESSAGE`, `clientMessageId` 기반 중복 검사 |
| 재접속 복구 (`sequence`) | 🟡 | 인메모리 링 버퍼 기반 `ReplaySince(lastSeq)` 구현 (다중 노드 공유 영속 버퍼 미구현) |
| Redis Presence & Pub/Sub | ✅ | 다중 Gateway 노드 간 이벤트 팬아웃 및 온라인 상태 해시 저장 |
| RabbitMQ Outbox 구독 | ✅ | `live.*`, `chat.*`, `gift.*` 토픽 소비 후 룸 브로드캐스트 |
| Rate Limit & Metrics | ✅ | 연결별 초당 메시지 제한, `/healthz`, `/metrics` (Prometheus 포맷) |
| 미구현 이벤트 | ⬜ | `CHAT_PIN`, `CHAT_NOTICE`, `GIFT_COMBO`, `GIFT_RANKING`, `GIFT_TOP_DONOR`, `GUEST_*` 클라이언트 액션 라우팅, `BATTLE_*`, `ROOM_LOCKED`/`UNLOCKED` |
| 로컬 빌드/테스트 검증 | ⬜ | 현재 개발 머신에 `go` 미설치로 `docker compose` 또는 Go 1.22+ 환경에서 빌드·검증 필요 (`*_test.go` 추가 권장) |

---

## 4. 클라이언트 현황 (`web/`, `mobile/`)

| 플랫폼 | 상태 | 구현 내역 | 미구현 내역 |
| --- | :---: | --- | --- |
| Web (`web/`) | 🟡 | `/api/v1/auth/*` 연동 (`Api.ts`, `AuthService.ts`, `AuthProvider.tsx`, `LoginPage.tsx`), `ApiResponse<T>` 타입 반영, Vite 빌드 검증 완료 | 회원가입 화면, 라이브 목록/상세/WebRTC 송출(`livekit-client`)/HLS 재생, WebSocket 채팅/선물 UI, 지갑/충전/크리에이터 대시보드, MUI 마이그레이션 |
| Mobile (`mobile/`) | ⬜ | React Native 초기 템플릿 유지 | 인증, API 연동, 라이브 시청/송출, 채팅, 선물, 앱스토어 결제(IAP) |

---

## 5. 인프라 · 관측 · 운영 현황 (`docker/`)

| 항목 | 상태 | 상세 |
| --- | :---: | --- |
| Docker Compose 개발 환경 | 🟡 | `mariadb:10.11`, `redis:7`, `rabbitmq:3.13`, `livekit`, `api-server`, `realtime-gateway`, `prometheus` 구성 완료 |
| 미포함 Compose 서비스 | ⬜ | `opensearch`, `livekit/ingress`, `livekit/egress`, 비동기 `worker`, `grafana`, `loki` |
| 상용 인프라 | ⬜ | Kubernetes 매니페스트/Helm 차트, TURN 서버 설정, CDN/S3 Object Storage 연동, CI/CD 파이프라인 |
| 관측 / 모니터링 | 🟡 | Spring Boot Actuator `/actuator/prometheus`, Go Gateway `/metrics`, LiveKit `prometheus_port`, `prometheus.yml` 기본 스크랩 설정 완료. Grafana 대시보드, Loki, OpenTelemetry, Alertmanager, Sentry 미구현 |

---

## 6. 테스트 및 출시 Gate 현황

| 항목 | 상태 | 상세 |
| --- | :---: | --- |
| Spring Boot 통합 테스트 | ✅ | Flyway V1~V3 + Hibernate `ddl-auto: validate`, 인증/Refresh Rotation, LiveKit 토큰 권한, 결제 멱등성 & Webhook HMAC, 선물 멱등성 & 원장/수익 정합성, 정산 홀드/복구, 관리자 RBAC, Outbox 저장 검증 (`PlatformIntegrationTest`) |
| Web 프로덕션 빌드 | ✅ | `tsc --noEmit && vite build` 통과 |
| Go Gateway 빌드/단위 테스트 | ⬜ | Go 환경 확보 후 빌드 및 단위/통합 테스트 작성 필요 |
| 10,000 CCU 부하 테스트 | ⬜ | k6/Locust 등 부하 테스트 시나리오(10k WS, 초당 5k 채팅, Hot Room, 장애 복구) 미수행 |
| 보안 점검 / 정책 검토 | ⬜ | Apple/Google 스토어 결제 정책, 개인정보·청소년 보호·전자상거래 법률 검토 미수행 |

---

## 7. 권장 다음 작업 우선순위

1. **Go Gateway 검증 및 테스트**: Docker Compose 기동 및 `realtime-gateway` 단위/통합 테스트 추가
2. **실제 미디어 연동**: `MediaService`에 LiveKit Server SDK/Twirp 클라이언트 및 Webhook `sha256` 검증, `docker-compose`에 Ingress/Egress/MinIO(S3 호환) 추가
3. **Web 실시간 MVP UI**: 라이브 목록·방송 생성/송출(`livekit-client`)·WebSocket 채팅·선물·지갑 충전 화면 구현
4. **비동기 Worker 구축**: RabbitMQ 알림/통계/녹화 후처리(FFmpeg) Consumer 구현
5. **P2/P3 확장 & 부하 검증**: 랭킹(Redis ZSet), VOD/숏폼, 팬클럽, OpenSearch, 10,000 CCU 부하 테스트
