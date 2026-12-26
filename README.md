# Live2ver

[![Java](https://img.shields.io/badge/Java-17-007396?style=flat&logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/17/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.4-6DB33F?style=flat&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Go](https://img.shields.io/badge/Go-1.22-00ADD8?style=flat&logo=go&logoColor=white)](https://go.dev)
[![React](https://img.shields.io/badge/React-19-61DAFB?style=flat&logo=react&logoColor=black)](https://react.dev)
[![TypeScript](https://img.shields.io/badge/TypeScript-5-3178C6?style=flat&logo=typescript&logoColor=white)](https://www.typescriptlang.org)
[![Vite](https://img.shields.io/badge/Vite-6-646CFF?style=flat&logo=vite&logoColor=white)](https://vite.dev)
[![React Native](https://img.shields.io/badge/React%20Native-Template-61DAFB?style=flat&logo=react&logoColor=black)](https://reactnative.dev)

[![MariaDB](https://img.shields.io/badge/MariaDB-10.11-003545?style=flat&logo=mariadb&logoColor=white)](https://mariadb.org)
[![Flyway](https://img.shields.io/badge/Flyway-Migrations-CC0200?style=flat&logo=flyway&logoColor=white)](https://flywaydb.org)
[![Redis](https://img.shields.io/badge/Redis-7-DC382D?style=flat&logo=redis&logoColor=white)](https://redis.io)
[![RabbitMQ](https://img.shields.io/badge/RabbitMQ-3.13-FF6600?style=flat&logo=rabbitmq&logoColor=white)](https://www.rabbitmq.com)
[![LiveKit](https://img.shields.io/badge/LiveKit-WebRTC%20SFU-000000?style=flat)](https://livekit.io)
[![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?style=flat&logo=docker&logoColor=white)](https://www.docker.com)
[![Prometheus](https://img.shields.io/badge/Prometheus-Metrics-E6522C?style=flat&logo=prometheus&logoColor=white)](https://prometheus.io)

라이브 스트리밍 소셜 플랫폼 프로젝트입니다.  
기준 아키텍처는 [`docs/ARCHITECTURE_DESIGN.md`](./docs/ARCHITECTURE_DESIGN.md), 상세 구현/미구현 현황은 [`docs/DESIGN_COVERAGE.md`](./docs/DESIGN_COVERAGE.md)에서 확인할 수 있습니다.

## 아키텍처 요약

- **API Server (`api/`)**: Java 17, Spring Boot 3.5.4 (Modular Monolith) — 회원/인증, 라이브 도메인, 미디어 토큰, 채팅 이력, 소셜, 결제/지갑 원장, 선물, 크리에이터/정산, 신고/제재, 관리자, Transactional Outbox
- **Realtime Gateway (`realtime-gateway/`)**: Go 1.22 — WebSocket(`/ws/v1`), 초기 `AUTH` 프레임 JWT 검증, 다중 기기 연결 관리, 룸 라우팅, 중복 제거 및 `sequence` 기반 재접속 복구, Redis Presence/Pub/Sub, RabbitMQ Outbox 소비자, Rate Limit
- **Web Client (`web/`)**: React 19 + TypeScript + Vite + Tailwind CSS — `/api/v1/auth/*` 인증 연동
- **Mobile Client (`mobile/`)**: React Native (현재 초기 템플릿 상태)
- **Data / Media / Infra (`docker/`)**: MariaDB 10.11, Redis 7, RabbitMQ 3.13, LiveKit SFU, Prometheus

## 디렉토리 구조

```text
.
├── api/                     # Spring Boot Modular Monolith (/api/v1)
│   └── src/main/
│       ├── java/com/live2ver/web/
│       │   ├── common/      # 공통 응답(ApiResponse), 예외, 보안/JWT, Redis, RabbitMQ, Outbox
│       │   ├── auth/        # 회원가입, 로그인, Refresh Token Rotation, 소셜 로그인, 인증
│       │   ├── member/      # 회원, 역할, 프로필, 기기
│       │   ├── live/        # 방송방, 세션, 게스트, 모더레이터, 카테고리
│       │   ├── media/       # LiveKit 참가 토큰, RTMP Ingress, Recording Egress, Webhook
│       │   ├── chat/        # 채팅 저장/조회/삭제, 채팅 금지
│       │   ├── social/      # 팔로우, 차단, 피드, 좋아요, 댓글, 신고
│       │   ├── wallet/      # 코인/재화 지갑, 비관적 락, Append-only 원장
│       │   ├── payment/     # 상품, 주문, 멱등 승인, 환불 보정, HMAC Webhook
│       │   ├── gift/        # 선물 목록, 단일 트랜잭션 선물 전송 + Outbox
│       │   ├── creator/     # 크리에이터 프로필, 수익 적립/대시보드
│       │   ├── settlement/  # 출금 신청(잔액 홀드), 승인/반려/복구, 상태 이력
│       │   ├── notification/# 알림 조회/읽음 처리
│       │   ├── moderation/  # 신고, 제재
│       │   └── admin/       # 관리자 운영 API 및 감사 로그(ADMIN_LOG)
│       └── resources/
│           └── db/migration/# Flyway DDL (V1~V3, 테이블 Prefix 미사용)
├── realtime-gateway/        # Go WebSocket Gateway (/ws/v1, /healthz, /metrics)
├── web/                     # React + TypeScript + Vite 웹 클라이언트
├── mobile/                  # React Native 모바일 클라이언트 (템플릿)
├── docker/                  # Docker Compose, LiveKit, Prometheus 설정
└── docs/                    # ARCHITECTURE_DESIGN.md, DESIGN_COVERAGE.md
```

## 핵심 API 엔드포인트 (`/api/v1`)

모든 응답은 아래 공통 포맷을 사용합니다.

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "요청이 정상 처리되었습니다.",
  "data": {},
  "timestamp": "2026-12-26T12:00:00Z"
}
```

| 영역 | 주요 엔드포인트 |
| --- | --- |
| 인증 | `POST /auth/signup`, `POST /auth/login`, `POST /auth/refresh`, `POST /auth/logout`, `POST /auth/social/{provider}` |
| 회원 | `GET/PATCH /members/me`, `POST /members/me/devices`, `GET /members/{memberId}` |
| 라이브 | `GET /live/categories`, `GET/POST /live/rooms`, `PATCH/GET /live/rooms/{roomId}`, `POST /live/rooms/{roomId}/start\|end\|join\|leave\|invite\|moderators` |
| 미디어 | `POST /media/live/{sessionId}/token`, `POST/DELETE /media/live/{sessionId}/ingress`, `POST /media/live/{sessionId}/recording/start\|stop`, `POST /media/webhooks/livekit` |
| 채팅 | `GET/POST /live/rooms/{roomId}/chats`, `DELETE /live/rooms/{roomId}/chats/{chatId}`, `POST/DELETE /live/rooms/{roomId}/chat-bans` |
| 소셜 | `POST/DELETE /members/{memberId}/follow\|block`, `GET /social/followers\|followings\|feed`, `POST /social/posts`, `POST /social/posts/{postId}/likes\|comments`, `POST /social/reports` |
| 지갑/결제/선물 | `GET /wallet`, `GET /wallet/ledger`, `GET /payments/products`, `POST /payments/orders\|confirm\|{paymentId}/refund\|webhooks/{provider}`, `GET /gifts`, `POST /gifts/send` (`Idempotency-Key` 필수) |
| 크리에이터/정산 | `GET /creators/me/earnings`, `GET/POST /creators/me/settlements`, `GET /creators/me/dashboard` |
| 알림 | `GET /notifications`, `GET /notifications/unread-count`, `PATCH /notifications/{notificationId}/read` |
| 관리자 (`ADMIN`) | `/admin/members`, `/admin/live/rooms`, `/admin/reports`, `/admin/settlements/{id}/approve\|reject`, `/admin/outbox/stats`, `/admin/logs` |

## 요구사항

- Java: OpenJDK 17
- Node.js: 20+ (현재 v22 검증)
- Go: 1.22+ (로컬 직접 실행 시; Docker Compose로 대체 가능)
- Docker / Docker Compose (전체 스택 기동 시)

## 실행 및 테스트

### 1. Docker Compose로 전체 스택 기동
```bash
cp docker/.env.example docker/.env
docker compose -f docker/docker-compose.yml up --build
```
- API Server: `http://localhost:9080` (Actuator Prometheus: `/actuator/prometheus`)
- Realtime Gateway: `ws://localhost:8081/ws/v1` (Health: `/healthz`, Metrics: `/metrics`)
- LiveKit: `ws://localhost:7880`
- MariaDB: `127.0.0.1:3309` (`live2ver`)
- Redis: `127.0.0.1:6379`
- RabbitMQ Management: `http://localhost:15672`
- Prometheus: `http://localhost:9090`

### 2. API 서버 테스트 (H2 MariaDB 모드 + Flyway V1~V3 검증)
```bash
bash ./api/gradlew -p api test
```

### 3. Web 클라이언트 실행 및 빌드
```bash
cd web
npm install
npm run dev
npm run build
```

### 4. Go Realtime Gateway 빌드 (Go 1.22+ 설치 환경)
```bash
cd realtime-gateway
go mod tidy
go build ./...
```

## Contact
- qudwn0768@naver.com
