# 라이브 소셜 플랫폼 전체 시스템 상세 설계서

> BIGO LIVE 유형의 라이브 스트리밍 소셜 플랫폼을 실제 개발·배포·운영하기
> 위한 기준 설계서\
> 설계 기준: Android / iOS / Web, Hybrid 송출, 목표 10,000 CCU, Modular
> Backend

-   문서 버전: 1.0
-   작성 기준일: 2026-12-26
-   주요 기술: Java 17 / Spring Boot 3.x, Go, React Native, React +
    TypeScript + MUI, LiveKit, MariaDB, Redis, RabbitMQ, OpenSearch, S3
    호환 Object Storage, Docker / Kubernetes

------------------------------------------------------------------------

## 1. 프로젝트 목표 및 확정 조건

### 1.1 목표

BIGO LIVE와 유사한 라이브 스트리밍 기반 소셜 플랫폼을 구축한다. 단순
방송 시청을 넘어 채팅, 팔로우, 선물, 코인 충전, 크리에이터 수익, 정산,
다인 방송, 배틀, VOD, 팬클럽 및 운영자 기능을 제공한다.

### 1.2 확정 조건

  항목               확정 조건
  ------------------ ------------------------
  지원 플랫폼        Android, iOS, Web
  방송 송출          Hybrid: WebRTC 및 RTMP
  대규모 시청        HLS / LL-HLS + CDN
  저지연 시청        WebRTC SFU
  목표 동시 접속자   10,000 CCU
  백엔드 아키텍처    Modular Monolith 중심
  실시간 Gateway     Go 독립 프로세스
  미디어 서버        LiveKit 우선
  데이터베이스       MariaDB
  캐시 및 Presence   Redis
  메시지 큐          RabbitMQ
  검색               OpenSearch
  미디어 저장        S3 호환 Object Storage

### 1.3 핵심 아키텍처 결정

1.  Spring Boot는 회원, 방송 도메인, 결제, 재화, 선물, 정산 등 비즈니스
    로직과 데이터 정합성을 담당한다.
2.  Go Gateway는 WebSocket 연결, 채팅, Presence, 방송방 이벤트 라우팅을
    담당한다.
3.  LiveKit은 WebRTC SFU 및 미디어 세션을 담당한다.
4.  RTMP 방송은 LiveKit Ingress를 우선 사용한다.
5.  대규모 시청자는 HLS와 CDN으로 분산한다.
6.  영상 데이터는 Spring Boot를 통과시키지 않는다.
7.  채팅 및 Presence를 매번 MariaDB에서 조회하지 않는다.
8.  결제 및 재화 거래는 DB 트랜잭션과 원장 기반으로 처리한다.
9.  비즈니스 백엔드는 처음부터 과도하게 마이크로서비스화하지 않고 모듈형
    모놀리스로 유지한다.
10. 실시간 Gateway와 미디어 서버는 독립적으로 확장한다.

------------------------------------------------------------------------

## 2. 전체 시스템 아키텍처

``` text
┌───────────────────────────────────────────────────────────┐
│                       Client Layer                        │
│       Android / iOS (React Native) / Web (React)          │
└─────────────────────────────┬─────────────────────────────┘
                              │
┌─────────────────────────────▼─────────────────────────────┐
│                         Edge Layer                        │
│             DNS / CDN / WAF / Load Balancer               │
│                      API Gateway                          │
└───────────────┬───────────────────┬───────────────────────┘
                │                   │
       ┌────────▼────────┐  ┌───────▼──────────┐
       │ Business Layer  │  │ Realtime Layer   │
       │ Java / Spring   │  │ Go WebSocket     │
       │                 │  │                  │
       │ Auth / Member   │  │ Connection       │
       │ Live / Social   │  │ Room Router      │
       │ Payment / Gift  │  │ Chat Processor   │
       │ Wallet          │  │ Presence         │
       │ Creator         │  │ Event Dispatcher │
       │ Settlement      │  └─────────────────-┘
       │ Admin           │
       └────────┬────────┘
                │
       ┌────────▼────────────────────────────────────┐
       │                 Media Layer                 │
       │         LiveKit SFU / Ingress / Egress      │
       │       WebRTC / RTMP / Recording / HLS       │
       └──────────────────────┬──────────────────────┘
                              │
       ┌──────────────────────▼──────────────────────┐
       │                  Worker Layer               │
       │ Notification / Settlement / Moderation      │
       │ Transcoding / Statistics / Event Consumers  │
       └──────────────────────┬──────────────────────┘
                              │
       ┌──────────────────────▼──────────────────────┐
       │                   Data Layer                │
       │ MariaDB / Redis / RabbitMQ / OpenSearch     │
       │ S3 Object Storage / CDN                     │
       └─────────────────────────────────────────────┘
```

### 2.1 기술 스택

  -----------------------------------------------------------------------
  영역                    기술                    역할
  ----------------------- ----------------------- -----------------------
  Backend                 Java 17, Spring Boot    비즈니스 API
                          3.x                     

  Realtime                Go                      WebSocket Gateway

  Mobile                  React Native            Android / iOS

  Web                     React + TypeScript +    웹 클라이언트
                          MUI                     

  Media                   LiveKit                 WebRTC SFU

  RTMP                    LiveKit Ingress         OBS 및 RTMP 인입

  Transcoding             FFmpeg                  영상 변환

  Database                MariaDB                 업무 데이터

  Cache                   Redis                   Presence, 캐시, 랭킹

  Queue                   RabbitMQ                비동기 이벤트

  Search                  OpenSearch              검색 및 로그

  Storage                 S3 호환 Object Storage  이미지, 녹화, VOD

  Delivery                CDN                     HLS / VOD 배포

  Deployment              Docker, Kubernetes      배포 및 확장

  Monitoring              Prometheus, Grafana,    관측 및 장애 대응
                          Loki, OpenTelemetry     
  -----------------------------------------------------------------------

### 2.2 서비스 통신

  송신           수신       방식             목적
  -------------- ---------- ---------------- -----------------------
  Mobile / Web   API        HTTPS REST       일반 업무
  Mobile / Web   Gateway    WSS              채팅 및 실시간 이벤트
  Mobile / Web   LiveKit    WebRTC           방송 영상
  Go Gateway     Redis      Redis Protocol   Presence, Pub/Sub
  Go Gateway     RabbitMQ   AMQP             이벤트 전달
  Spring Boot    MariaDB    JDBC             업무 데이터
  Spring Boot    Redis      Redis Protocol   캐시 및 상태
  Spring Boot    RabbitMQ   AMQP             비동기 이벤트
  Worker         S3         HTTPS            미디어 파일
  Client         CDN        HTTPS            HLS, VOD

------------------------------------------------------------------------

## 3. Backend 모듈 상세 설계

### 3.1 모듈 목록

  모듈           책임                                    우선순위
  -------------- --------------------------------------- ----------
  common         공통 응답, 예외, 보안, 설정, 유틸리티   P0
  auth           인증, JWT, 소셜 로그인, 토큰 갱신       P0
  member         회원, 프로필, 기기                      P0
  live           방송방, 세션, 방송 상태                 P0
  media          미디어 서버 연동, 토큰 발급             P0
  chat           채팅 정책 및 이력                       P0
  realtime       실시간 이벤트 발행 인터페이스           P0
  admin          관리자 및 운영 기능                     P0
  social         팔로우, 친구, 차단, 피드                P1
  payment        결제, 승인, 환불, Webhook               P1
  wallet         코인 및 거래 원장                       P1
  gift           선물 및 후원                            P1
  creator        크리에이터 프로필 및 활동               P1
  settlement     수익 및 출금 정산                       P1
  notification   푸시 및 알림                            P1
  moderation     신고, 검수, 제재                        P1
  content        숏폼 및 VOD                             P2
  fanclub        팬클럽 및 VIP                           P2
  ranking        인기 및 후원 랭킹                       P2
  analytics      통계 및 분석                            P2
  agency         에이전시 및 소속 관리                   P3

P0는 MVP 출시를 위한 핵심, P1은 상용 수익화와 운영, P2/P3는 고도화
영역이다.

### 3.2 Spring Boot 패키지 구조

``` text
backend/
└── api-server/
    └── src/main/java/com/platform/
        ├── PlatformApplication.java
        ├── common/
        │   ├── config/
        │   ├── exception/
        │   ├── response/
        │   ├── security/
        │   ├── event/
        │   └── util/
        ├── auth/
        │   ├── controller/
        │   ├── service/
        │   ├── domain/
        │   ├── repository/
        │   └── dto/
        ├── member/
        ├── live/
        ├── media/
        ├── chat/
        ├── social/
        ├── payment/
        ├── wallet/
        ├── gift/
        ├── creator/
        ├── settlement/
        ├── notification/
        ├── content/
        ├── fanclub/
        ├── ranking/
        ├── moderation/
        ├── agency/
        ├── analytics/
        └── admin/
```

각 도메인 모듈은 다음 구조를 기본으로 한다.

``` text
{module}/
├── controller/
├── service/
├── domain/
├── repository/
├── dto/
├── event/
├── client/
└── enums/
```

### 3.3 모듈 의존성 원칙

-   Controller는 자신의 모듈 Application Service를 호출한다.
-   다른 모듈의 Repository를 직접 호출하지 않는다.
-   모듈 간에는 공개 Application Service 또는 도메인 이벤트를 사용한다.
-   트랜잭션 경계는 하나의 비즈니스 유스케이스 기준으로 정한다.
-   DB 트랜잭션과 외부 메시지 발행의 불일치는 Transactional Outbox로
    방지한다.
-   모듈 내부 이벤트와 외부 메시지 이벤트의 계약을 구분한다.

예를 들어 선물 전송은 Gift Application Service가 Wallet의 공개 기능을
호출하고, 코인 차감·원장·선물 내역·크리에이터 수익·Outbox 이벤트를
하나의 DB 트랜잭션으로 처리한다.

### 3.4 Go Realtime Gateway 구조

``` text
backend/
└── realtime-gateway/
    ├── cmd/
    │   └── gateway/
    │       └── main.go
    ├── internal/
    │   ├── server/
    │   ├── connection/
    │   ├── authentication/
    │   ├── room/
    │   ├── routing/
    │   ├── chat/
    │   ├── presence/
    │   ├── event/
    │   ├── redis/
    │   ├── rabbitmq/
    │   ├── rate_limit/
    │   └── metrics/
    ├── pkg/
    ├── config/
    ├── migrations/
    ├── Dockerfile
    └── go.mod
```

Gateway 책임:

1.  WebSocket 연결 및 인증
2.  사용자별 다중 연결 관리
3.  방송방 입장 및 퇴장
4.  채팅 수신 및 전달
5.  방송 이벤트 배포
6.  선물 및 시스템 이벤트 전달
7.  사용자 온라인 상태 관리
8.  Gateway 간 메시지 라우팅
9.  도배 및 비정상 연결 제어
10. 재연결 및 연결 종료 처리

`MEMBER_ID`와 `CONNECTION_ID`를 분리해 동일 사용자의 다중 기기 접속을
지원한다.

------------------------------------------------------------------------

## 4. 데이터베이스 설계

### 4.1 공통 규칙

  항목            설계
  --------------- ------------------------------------------------
  DB              MariaDB 10.11 LTS 권장
  호환성          MariaDB 10.4에서도 사용 가능한 보수적 SQL 지향
  Engine          InnoDB
  Charset         utf8mb4
  Collation       utf8mb4_unicode_ci
  PK              BIGINT 또는 UUID
  시간            UTC 기준 DATETIME(3)
  금액            BIGINT
  상태            VARCHAR 또는 TINYINT
  삭제            논리 삭제
  거래 기록       Append-only 원장
  대량 로그       날짜 기준 파티셔닝 검토
  테이블 Prefix   없음 (Prefix 미사용)

외부 노출 식별자는 UUID를 권장한다. 내부 조인과 인덱스 효율이 중요한
테이블은 BIGINT PK를 사용할 수 있다.

### 4.2 회원 및 인증

``` sql
CREATE TABLE MEMBER (
    MEMBER_ID BIGINT NOT NULL AUTO_INCREMENT,
    MEMBER_UUID CHAR(36) NOT NULL,
    EMAIL VARCHAR(200),
    PASSWORD_HASH VARCHAR(255),
    NICKNAME VARCHAR(50) NOT NULL,
    PROFILE_IMAGE VARCHAR(1000),
    MEMBER_STATUS VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    COUNTRY_CODE VARCHAR(10),
    LANGUAGE_CODE VARCHAR(10) DEFAULT 'ko',
    EMAIL_VERIFIED BOOLEAN NOT NULL DEFAULT FALSE,
    PHONE_VERIFIED BOOLEAN NOT NULL DEFAULT FALSE,
    CREATED_AT DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    UPDATED_AT DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3)
        ON UPDATE CURRENT_TIMESTAMP(3),
    DELETED_AT DATETIME(3),
    PRIMARY KEY (MEMBER_ID),
    UNIQUE KEY UK_MEMBER_UUID (MEMBER_UUID),
    UNIQUE KEY UK_MEMBER_EMAIL (EMAIL),
    UNIQUE KEY UK_MEMBER_NICKNAME (NICKNAME),
    KEY IDX_MEMBER_STATUS (MEMBER_STATUS)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE MEMBER_ROLE (
    MEMBER_ID BIGINT NOT NULL,
    ROLE_CODE VARCHAR(30) NOT NULL,
    CREATED_AT DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    PRIMARY KEY (MEMBER_ID, ROLE_CODE),
    CONSTRAINT FK_MEMBER_ROLE
        FOREIGN KEY (MEMBER_ID) REFERENCES MEMBER(MEMBER_ID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE MEMBER_DEVICE (
    DEVICE_ID BIGINT NOT NULL AUTO_INCREMENT,
    MEMBER_ID BIGINT NOT NULL,
    DEVICE_UUID VARCHAR(100) NOT NULL,
    DEVICE_TYPE VARCHAR(20) NOT NULL,
    PUSH_TOKEN VARCHAR(500),
    LAST_LOGIN_AT DATETIME(3),
    CREATED_AT DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    PRIMARY KEY (DEVICE_ID),
    UNIQUE KEY UK_MEMBER_DEVICE (MEMBER_ID, DEVICE_UUID),
    KEY IDX_DEVICE_MEMBER (MEMBER_ID),
    CONSTRAINT FK_DEVICE_MEMBER
        FOREIGN KEY (MEMBER_ID) REFERENCES MEMBER(MEMBER_ID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE MEMBER_FOLLOW (
    FOLLOWER_ID BIGINT NOT NULL,
    FOLLOWING_ID BIGINT NOT NULL,
    CREATED_AT DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    PRIMARY KEY (FOLLOWER_ID, FOLLOWING_ID),
    KEY IDX_FOLLOWING (FOLLOWING_ID, CREATED_AT),
    CONSTRAINT FK_FOLLOWER
        FOREIGN KEY (FOLLOWER_ID) REFERENCES MEMBER(MEMBER_ID),
    CONSTRAINT FK_FOLLOWING
        FOREIGN KEY (FOLLOWING_ID) REFERENCES MEMBER(MEMBER_ID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE MEMBER_BLOCK (
    BLOCKER_ID BIGINT NOT NULL,
    BLOCKED_ID BIGINT NOT NULL,
    CREATED_AT DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    PRIMARY KEY (BLOCKER_ID, BLOCKED_ID),
    CONSTRAINT FK_BLOCKER
        FOREIGN KEY (BLOCKER_ID) REFERENCES MEMBER(MEMBER_ID),
    CONSTRAINT FK_BLOCKED
        FOREIGN KEY (BLOCKED_ID) REFERENCES MEMBER(MEMBER_ID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

소셜 로그인 및 이메일이 없는 회원을 지원하기 위해
`MEMBER_AUTH_PROVIDER`와 `REFRESH_TOKEN`을 추가한다. 이메일 NULL
중복 허용 및 계정 연결 정책도 명시한다.

### 4.3 방송 및 세션

``` sql
CREATE TABLE LIVE_ROOM (
    ROOM_ID BIGINT NOT NULL AUTO_INCREMENT,
    ROOM_UUID CHAR(36) NOT NULL,
    HOST_ID BIGINT NOT NULL,
    TITLE VARCHAR(200) NOT NULL,
    DESCRIPTION VARCHAR(2000),
    CATEGORY_ID BIGINT,
    THUMBNAIL_URL VARCHAR(1000),
    VISIBILITY VARCHAR(20) NOT NULL DEFAULT 'PUBLIC',
    ROOM_STATUS VARCHAR(20) NOT NULL DEFAULT 'READY',
    MAX_GUEST_COUNT INT NOT NULL DEFAULT 4,
    CREATED_AT DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    UPDATED_AT DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3)
        ON UPDATE CURRENT_TIMESTAMP(3),
    PRIMARY KEY (ROOM_ID),
    UNIQUE KEY UK_ROOM_UUID (ROOM_UUID),
    KEY IDX_ROOM_HOST (HOST_ID),
    KEY IDX_ROOM_STATUS (ROOM_STATUS, CATEGORY_ID),
    CONSTRAINT FK_ROOM_HOST
        FOREIGN KEY (HOST_ID) REFERENCES MEMBER(MEMBER_ID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE LIVE_SESSION (
    SESSION_ID BIGINT NOT NULL AUTO_INCREMENT,
    SESSION_UUID CHAR(36) NOT NULL,
    ROOM_ID BIGINT NOT NULL,
    MEDIA_ROOM_NAME VARCHAR(150) NOT NULL,
    MEDIA_NODE_ID VARCHAR(100),
    STARTED_AT DATETIME(3),
    ENDED_AT DATETIME(3),
    SESSION_STATUS VARCHAR(20) NOT NULL DEFAULT 'CREATED',
    VIEWER_PEAK INT NOT NULL DEFAULT 0,
    TOTAL_VIEW_SECONDS BIGINT NOT NULL DEFAULT 0,
    CREATED_AT DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    PRIMARY KEY (SESSION_ID),
    UNIQUE KEY UK_SESSION_UUID (SESSION_UUID),
    UNIQUE KEY UK_MEDIA_ROOM (MEDIA_ROOM_NAME),
    KEY IDX_SESSION_ROOM (ROOM_ID, STARTED_AT),
    KEY IDX_SESSION_STATUS (SESSION_STATUS),
    CONSTRAINT FK_SESSION_ROOM
        FOREIGN KEY (ROOM_ID) REFERENCES LIVE_ROOM(ROOM_ID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE LIVE_GUEST (
    GUEST_ID BIGINT NOT NULL AUTO_INCREMENT,
    SESSION_ID BIGINT NOT NULL,
    MEMBER_ID BIGINT NOT NULL,
    SEAT_NO INT NOT NULL,
    GUEST_STATUS VARCHAR(20) NOT NULL,
    INVITED_AT DATETIME(3),
    JOINED_AT DATETIME(3),
    LEFT_AT DATETIME(3),
    PRIMARY KEY (GUEST_ID),
    UNIQUE KEY UK_SESSION_SEAT (SESSION_ID, SEAT_NO),
    KEY IDX_GUEST_MEMBER (MEMBER_ID, JOINED_AT),
    CONSTRAINT FK_GUEST_SESSION
        FOREIGN KEY (SESSION_ID) REFERENCES LIVE_SESSION(SESSION_ID),
    CONSTRAINT FK_GUEST_MEMBER
        FOREIGN KEY (MEMBER_ID) REFERENCES MEMBER(MEMBER_ID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE LIVE_MODERATOR (
    SESSION_ID BIGINT NOT NULL,
    MEMBER_ID BIGINT NOT NULL,
    CREATED_AT DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    PRIMARY KEY (SESSION_ID, MEMBER_ID),
    CONSTRAINT FK_MOD_SESSION
        FOREIGN KEY (SESSION_ID) REFERENCES LIVE_SESSION(SESSION_ID),
    CONSTRAINT FK_MOD_MEMBER
        FOREIGN KEY (MEMBER_ID) REFERENCES MEMBER(MEMBER_ID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

현재 시청자 수는 Redis에서 관리하고, 시청 이력은 주기적으로 비동기
저장한다. 접속자 수 변동마다 DB에 쓰지 않는다.

### 4.4 채팅

``` sql
CREATE TABLE LIVE_CHAT (
    CHAT_ID BIGINT NOT NULL AUTO_INCREMENT,
    MESSAGE_UUID CHAR(36) NOT NULL,
    SESSION_ID BIGINT NOT NULL,
    MEMBER_ID BIGINT NOT NULL,
    MESSAGE_TYPE VARCHAR(20) NOT NULL DEFAULT 'TEXT',
    MESSAGE_CONTENT VARCHAR(2000),
    MESSAGE_STATUS VARCHAR(20) NOT NULL DEFAULT 'NORMAL',
    CREATED_AT DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    PRIMARY KEY (CHAT_ID),
    UNIQUE KEY UK_CHAT_UUID (MESSAGE_UUID),
    KEY IDX_CHAT_SESSION (SESSION_ID, CHAT_ID),
    KEY IDX_CHAT_MEMBER (MEMBER_ID, CREATED_AT)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE LIVE_CHAT_BAN (
    SESSION_ID BIGINT NOT NULL,
    MEMBER_ID BIGINT NOT NULL,
    REASON VARCHAR(500),
    EXPIRE_AT DATETIME(3),
    CREATED_AT DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    PRIMARY KEY (SESSION_ID, MEMBER_ID),
    KEY IDX_CHAT_BAN_EXPIRE (EXPIRE_AT)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

채팅 처리 구조:

-   실시간 전달: Go Gateway
-   최근 메시지: Redis
-   영구 저장: MariaDB 또는 별도 메시지 저장소
-   검색 및 신고 조사: OpenSearch
-   보존 기간 경과 데이터: 아카이빙 또는 삭제 정책 적용

### 4.5 지갑, 원장, 결제 및 선물

``` sql
CREATE TABLE WALLET (
    WALLET_ID BIGINT NOT NULL AUTO_INCREMENT,
    MEMBER_ID BIGINT NOT NULL,
    CURRENCY_TYPE VARCHAR(20) NOT NULL,
    BALANCE BIGINT NOT NULL DEFAULT 0,
    UPDATED_AT DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3)
        ON UPDATE CURRENT_TIMESTAMP(3),
    PRIMARY KEY (WALLET_ID),
    UNIQUE KEY UK_WALLET_MEMBER_CURRENCY (MEMBER_ID, CURRENCY_TYPE),
    CONSTRAINT FK_WALLET_MEMBER
        FOREIGN KEY (MEMBER_ID) REFERENCES MEMBER(MEMBER_ID),
    CHECK (BALANCE >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE WALLET_LEDGER (
    LEDGER_ID BIGINT NOT NULL AUTO_INCREMENT,
    TRANSACTION_UUID CHAR(36) NOT NULL,
    IDEMPOTENCY_KEY VARCHAR(100) NOT NULL,
    MEMBER_ID BIGINT NOT NULL,
    CURRENCY_TYPE VARCHAR(20) NOT NULL,
    TRANSACTION_TYPE VARCHAR(30) NOT NULL,
    AMOUNT BIGINT NOT NULL,
    BALANCE_BEFORE BIGINT NOT NULL,
    BALANCE_AFTER BIGINT NOT NULL,
    REFERENCE_TYPE VARCHAR(30),
    REFERENCE_ID VARCHAR(100),
    CREATED_AT DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    PRIMARY KEY (LEDGER_ID),
    UNIQUE KEY UK_LEDGER_UUID (TRANSACTION_UUID),
    UNIQUE KEY UK_LEDGER_IDEMPOTENCY (IDEMPOTENCY_KEY),
    KEY IDX_LEDGER_MEMBER (MEMBER_ID, LEDGER_ID),
    KEY IDX_LEDGER_REFERENCE (REFERENCE_TYPE, REFERENCE_ID),
    CONSTRAINT FK_LEDGER_MEMBER
        FOREIGN KEY (MEMBER_ID) REFERENCES MEMBER(MEMBER_ID),
    CHECK (AMOUNT <> 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE PAYMENT (
    PAYMENT_ID BIGINT NOT NULL AUTO_INCREMENT,
    ORDER_UUID CHAR(36) NOT NULL,
    MEMBER_ID BIGINT NOT NULL,
    PROVIDER VARCHAR(30) NOT NULL,
    PROVIDER_TRANSACTION_ID VARCHAR(150),
    AMOUNT BIGINT NOT NULL,
    CURRENCY_CODE VARCHAR(10) NOT NULL,
    PAYMENT_STATUS VARCHAR(20) NOT NULL,
    APPROVED_AT DATETIME(3),
    CREATED_AT DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    PRIMARY KEY (PAYMENT_ID),
    UNIQUE KEY UK_PAYMENT_ORDER (ORDER_UUID),
    UNIQUE KEY UK_PAYMENT_PROVIDER_TX (PROVIDER, PROVIDER_TRANSACTION_ID),
    KEY IDX_PAYMENT_MEMBER (MEMBER_ID, CREATED_AT),
    CONSTRAINT FK_PAYMENT_MEMBER
        FOREIGN KEY (MEMBER_ID) REFERENCES MEMBER(MEMBER_ID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE GIFT_ITEM (
    GIFT_ID BIGINT NOT NULL AUTO_INCREMENT,
    GIFT_NAME VARCHAR(100) NOT NULL,
    GIFT_PRICE BIGINT NOT NULL,
    ANIMATION_URL VARCHAR(1000),
    GIFT_STATUS VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    SORT_ORDER INT NOT NULL DEFAULT 0,
    PRIMARY KEY (GIFT_ID),
    CHECK (GIFT_PRICE > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE GIFT_SEND (
    SEND_ID BIGINT NOT NULL AUTO_INCREMENT,
    SEND_UUID CHAR(36) NOT NULL,
    SESSION_ID BIGINT NOT NULL,
    SENDER_ID BIGINT NOT NULL,
    RECEIVER_ID BIGINT NOT NULL,
    GIFT_ID BIGINT NOT NULL,
    QUANTITY INT NOT NULL DEFAULT 1,
    TOTAL_AMOUNT BIGINT NOT NULL,
    CREATED_AT DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    PRIMARY KEY (SEND_ID),
    UNIQUE KEY UK_GIFT_SEND_UUID (SEND_UUID),
    KEY IDX_GIFT_SESSION (SESSION_ID, CREATED_AT),
    KEY IDX_GIFT_RECEIVER (RECEIVER_ID, CREATED_AT),
    CHECK (QUANTITY > 0),
    CHECK (TOTAL_AMOUNT > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

중요한 보완 사항:

-   `IDEMPOTENCY_KEY`는 사용자/거래 범위에 맞는 유니크 정책을 확정한다.
    사용자별 키라면 `(MEMBER_ID, IDEMPOTENCY_KEY)` 복합 유니크 키를
    고려한다.
-   원장은 수정·삭제하지 않는다.
-   오류 거래는 반대 방향의 보정 거래로 처리한다.
-   지갑 잔액 갱신은 행 잠금 또는 조건부 원자 UPDATE를 사용한다.
-   결제 승인과 코인 지급은 멱등성을 보장한다.
-   PG Webhook은 서명 및 원거래 상태를 검증한다.

### 4.6 크리에이터 및 정산

``` sql
CREATE TABLE CREATOR (
    CREATOR_ID BIGINT NOT NULL AUTO_INCREMENT,
    MEMBER_ID BIGINT NOT NULL,
    CREATOR_STATUS VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    CREATOR_LEVEL INT NOT NULL DEFAULT 1,
    CONTRACT_TYPE VARCHAR(30),
    CREATED_AT DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    PRIMARY KEY (CREATOR_ID),
    UNIQUE KEY UK_CREATOR_MEMBER (MEMBER_ID),
    CONSTRAINT FK_CREATOR_MEMBER
        FOREIGN KEY (MEMBER_ID) REFERENCES MEMBER(MEMBER_ID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE CREATOR_EARNING (
    EARNING_ID BIGINT NOT NULL AUTO_INCREMENT,
    CREATOR_ID BIGINT NOT NULL,
    SESSION_ID BIGINT,
    SOURCE_TYPE VARCHAR(30) NOT NULL,
    SOURCE_ID VARCHAR(100) NOT NULL,
    GROSS_AMOUNT BIGINT NOT NULL,
    PLATFORM_FEE BIGINT NOT NULL,
    NET_AMOUNT BIGINT NOT NULL,
    CREATED_AT DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    PRIMARY KEY (EARNING_ID),
    UNIQUE KEY UK_EARNING_SOURCE (SOURCE_TYPE, SOURCE_ID),
    KEY IDX_EARNING_CREATOR (CREATOR_ID, CREATED_AT)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE SETTLEMENT (
    SETTLEMENT_ID BIGINT NOT NULL AUTO_INCREMENT,
    SETTLEMENT_UUID CHAR(36) NOT NULL,
    CREATOR_ID BIGINT NOT NULL,
    REQUEST_AMOUNT BIGINT NOT NULL,
    APPROVED_AMOUNT BIGINT,
    SETTLEMENT_STATUS VARCHAR(20) NOT NULL DEFAULT 'REQUESTED',
    REQUESTED_AT DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    PROCESSED_AT DATETIME(3),
    PRIMARY KEY (SETTLEMENT_ID),
    UNIQUE KEY UK_SETTLEMENT_UUID (SETTLEMENT_UUID),
    KEY IDX_SETTLEMENT_CREATOR (CREATOR_ID, REQUESTED_AT),
    KEY IDX_SETTLEMENT_STATUS (SETTLEMENT_STATUS)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

정산 신청 시 출금 가능 금액을 별도 관리하고, 신청 금액을 예약(hold)해야
한다. 승인·실패·취소에 따라 예약 잔액을 확정하거나 복구한다. 수익 합계만
계산해 출금하는 구조는 동시 신청과 중복 정산에 취약하다.

### 4.7 Transactional Outbox

``` sql
CREATE TABLE OUTBOX_EVENT (
    EVENT_ID BIGINT NOT NULL AUTO_INCREMENT,
    EVENT_UUID CHAR(36) NOT NULL,
    AGGREGATE_TYPE VARCHAR(50) NOT NULL,
    AGGREGATE_ID VARCHAR(100) NOT NULL,
    EVENT_TYPE VARCHAR(100) NOT NULL,
    EVENT_PAYLOAD LONGTEXT NOT NULL,
    PUBLISH_STATUS VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    RETRY_COUNT INT NOT NULL DEFAULT 0,
    CREATED_AT DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    PUBLISHED_AT DATETIME(3),
    PRIMARY KEY (EVENT_ID),
    UNIQUE KEY UK_OUTBOX_UUID (EVENT_UUID),
    KEY IDX_OUTBOX_STATUS (PUBLISH_STATUS, EVENT_ID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

Outbox Publisher가 미전송 이벤트를 RabbitMQ로 전달한다. Consumer는 Event
ID를 기준으로 중복 처리를 방지한다.

### 4.8 추가 테이블 목록

  도메인       추가 테이블
  ------------ -------------------------------------------------
  인증         MEMBER_AUTH_PROVIDER, REFRESH_TOKEN
  회원         MEMBER_PROFILE, MEMBER_LOGIN
  방송         LIVE_CATEGORY, LIVE_REPORT, LIVE_TAG
  방송         LIVE_RECORDING, LIVE_STATISTICS
  채팅         CHAT_MESSAGE_REACTION, CHAT_PIN
  결제         PAYMENT_PRODUCT, PAYMENT_REFUND
  재화         WALLET_HOLD, WALLET_ADJUSTMENT
  선물         GIFT_ANIMATION, GIFT_COMBO
  크리에이터   CREATOR_CONTRACT, CREATOR_MISSION
  정산         SETTLEMENT_DETAIL, SETTLEMENT_HISTORY
  소셜         DM_ROOM, DM_MEMBER, DM_MESSAGE
  콘텐츠       CONTENT, CONTENT_FILE, CONTENT_COMMENT
  팬클럽       FANCLUB, FANCLUB_MEMBER
  운영         REPORT, SANCTION, ADMIN_LOG
  시스템       NOTIFICATION, SYSTEM_CONFIG

### 4.9 DB 운영 원칙

-   채팅 및 이벤트 로그는 대량 증가를 고려해 보존 기간과 파티셔닝을
    설계한다.
-   미디어 파일은 DB BLOB에 저장하지 않는다.
-   현재 시청자 수는 Redis에서 관리한다.
-   랭킹은 Redis Sorted Set과 주기적 영구 통계를 조합한다.
-   결제, 선물, 출금은 트랜잭션과 멱등성으로 보호한다.
-   읽기 부하는 Replica 또는 캐시로 분산한다.
-   금융성 원장은 별도 감사 및 대사 프로세스를 둔다.

------------------------------------------------------------------------

## 5. REST API 명세

Base URL: `/api/v1`

### 5.1 공통 응답

``` json
{
  "success": true,
  "code": "SUCCESS",
  "message": "요청이 정상 처리되었습니다.",
  "data": {},
  "timestamp": "2026-12-26T12:00:00Z"
}
```

### 5.2 HTTP 상태 코드

  Status   의미
  -------- ---------------------
  200      정상 조회 및 처리
  201      생성 완료
  400      입력값 오류
  401      인증 실패
  403      권한 부족
  404      리소스 없음
  409      중복 또는 상태 충돌
  422      비즈니스 규칙 위반
  429      요청 제한
  500      서버 오류

### 5.3 인증 및 회원 API

  Method   Endpoint                       설명
  -------- ------------------------------ ---------------
  POST     `/auth/signup`                 회원가입
  POST     `/auth/login`                  로그인
  POST     `/auth/logout`                 로그아웃
  POST     `/auth/refresh`                토큰 갱신
  POST     `/auth/social/{provider}`      소셜 로그인
  POST     `/auth/verify/email`           이메일 인증
  POST     `/auth/verify/phone`           휴대전화 인증
  GET      `/members/me`                  내 정보
  PATCH    `/members/me`                  내 정보 수정
  GET      `/members/{memberId}`          회원 프로필
  POST     `/members/{memberId}/follow`   팔로우
  DELETE   `/members/{memberId}/follow`   언팔로우
  POST     `/members/{memberId}/block`    차단
  DELETE   `/members/{memberId}/block`    차단 해제

### 5.4 라이브 API

  -------------------------------------------------------------------------------------------------
  Method                  Endpoint                                          설명
  ----------------------- ------------------------------------------------- -----------------------
  POST                    `/live/rooms`                                     방송방 생성

  PATCH                   `/live/rooms/{roomId}`                            방송 정보 변경

  POST                    `/live/rooms/{roomId}/start`                      방송 시작

  POST                    `/live/rooms/{roomId}/end`                        방송 종료

  GET                     `/live/rooms/{roomId}`                            방송 정보

  GET                     `/live/rooms`                                     방송 목록

  POST                    `/live/rooms/{roomId}/join`                       방송 입장

  POST                    `/live/rooms/{roomId}/leave`                      방송 퇴장

  POST                    `/live/rooms/{roomId}/invite`                     게스트 초대

  POST                    `/live/rooms/{roomId}/guests/{memberId}/accept`   초대 수락

  POST                    `/live/rooms/{roomId}/guests/{memberId}/reject`   초대 거절

  DELETE                  `/live/rooms/{roomId}/guests/{memberId}`          게스트 퇴장

  POST                    `/live/rooms/{roomId}/moderators`                 모더레이터 지정

  DELETE                  `/live/rooms/{roomId}/moderators/{memberId}`      모더레이터 해제
  -------------------------------------------------------------------------------------------------

### 5.5 미디어 API

  Method   Endpoint                                    설명
  -------- ------------------------------------------- -------------------
  POST     `/media/live/{sessionId}/token`             LiveKit 참가 토큰
  POST     `/media/live/{sessionId}/ingress`           RTMP 인입 생성
  DELETE   `/media/live/{sessionId}/ingress`           인입 종료
  POST     `/media/live/{sessionId}/recording/start`   녹화 시작
  POST     `/media/live/{sessionId}/recording/stop`    녹화 종료
  POST     `/media/webhooks/livekit`                   LiveKit Webhook

미디어 토큰은 서버에서 발급한다. 클라이언트에 LiveKit API Secret을
제공하지 않는다. 토큰에는 룸, identity, publish/subscribe/data 권한을
최소한으로 부여한다.

### 5.6 채팅 및 소셜 API

  ---------------------------------------------------------------------------------------------
  Method                  Endpoint                                      설명
  ----------------------- --------------------------------------------- -----------------------
  GET                     `/live/rooms/{roomId}/chats`                  최근 채팅

  DELETE                  `/live/rooms/{roomId}/chats/{chatId}`         채팅 삭제

  POST                    `/live/rooms/{roomId}/chat-bans`              채팅 금지

  DELETE                  `/live/rooms/{roomId}/chat-bans/{memberId}`   채팅 금지 해제

  POST                    `/social/posts`                               게시물 작성

  GET                     `/social/feed`                                피드 조회

  POST                    `/social/posts/{postId}/likes`                좋아요

  POST                    `/social/posts/{postId}/comments`             댓글

  POST                    `/social/reports`                             신고

  GET                     `/social/followers`                           팔로워 목록

  GET                     `/social/followings`                          팔로잉 목록
  ---------------------------------------------------------------------------------------------

### 5.7 결제, 선물 및 정산 API

  Method   Endpoint                          설명
  -------- --------------------------------- ---------------------
  GET      `/wallet`                         지갑 조회
  GET      `/wallet/ledger`                  거래 원장
  POST     `/payments/orders`                충전 주문 생성
  POST     `/payments/confirm`               결제 검증 및 승인
  POST     `/payments/webhooks/{provider}`   PG Webhook
  POST     `/payments/{paymentId}/refund`    환불 요청
  GET      `/gifts`                          선물 목록
  POST     `/gifts/send`                     선물 전송
  GET      `/creators/me/earnings`           크리에이터 수익
  GET      `/creators/me/settlements`        정산 내역
  POST     `/creators/me/settlements`        출금 신청
  GET      `/creators/me/dashboard`          크리에이터 대시보드

### 5.8 선물 전송 예시

요청:

``` http
POST /api/v1/gifts/send
Authorization: Bearer {accessToken}
Idempotency-Key: {unique-key}
Content-Type: application/json
```

``` json
{
  "sessionId": "10001",
  "receiverId": "20001",
  "giftId": 10,
  "quantity": 3
}
```

처리 순서:

1.  사용자 인증
2.  방송 세션 활성 상태 확인
3.  수신자 및 선물 유효성 확인
4.  사용자 잔액 잠금 및 확인
5.  코인 차감
6.  거래 원장 기록
7.  크리에이터 수익 적립
8.  선물 전송 내역 기록
9.  Outbox 이벤트 생성
10. 트랜잭션 커밋
11. RabbitMQ를 통해 실시간 선물 이벤트 발행

중복 요청은 동일한 결과를 반환하도록 멱등성을 보장한다.

------------------------------------------------------------------------

## 6. WebSocket 이벤트 명세

### 6.1 연결 규격

``` text
Endpoint: wss://realtime.example.com/ws/v1
Protocol: WebSocket
Authentication: JWT
Heartbeat: PING / PONG
Reconnect: Exponential Backoff
```

JWT를 URL Query String으로 전달하면 로그에 토큰이 남을 수 있으므로
피한다. WebSocket 인증 프레임 또는 보안된 연결 초기화 절차를 사용한다.

### 6.2 공통 이벤트 Envelope

``` json
{
  "eventId": "evt-uuid",
  "eventType": "CHAT_MESSAGE",
  "roomId": "10001",
  "senderId": "20001",
  "sequence": 12345,
  "timestamp": "2026-12-26T12:00:00Z",
  "payload": {}
}
```

  필드        설명
  ----------- -----------------------
  eventId     이벤트 고유 ID
  eventType   이벤트 종류
  roomId      방송방 ID
  senderId    발신자 ID
  sequence    방송방 내 이벤트 순서
  timestamp   발생 시각
  payload     이벤트 데이터

### 6.3 방송 이벤트

  이벤트          방향              설명
  --------------- ----------------- ----------------
  ROOM_JOIN       Client → Server   입장 요청
  ROOM_JOINED     Server → Client   입장 성공
  ROOM_LEAVE      Client → Server   퇴장 요청
  ROOM_LEFT       Server → Client   퇴장 완료
  USER_JOINED     Server → Client   사용자 입장
  USER_LEFT       Server → Client   사용자 퇴장
  VIEWER_COUNT    Server → Client   시청자 수
  LIVE_STARTED    Server → Client   방송 시작
  LIVE_ENDED      Server → Client   방송 종료
  ROOM_LOCKED     Server → Client   방송 잠금
  ROOM_UNLOCKED   Server → Client   방송 잠금 해제

### 6.4 채팅 이벤트

  이벤트          방향              설명
  --------------- ----------------- ----------------
  CHAT_SEND       Client → Server   채팅 요청
  CHAT_MESSAGE    Server → Client   채팅 메시지
  CHAT_DELETE     Server → Client   채팅 삭제
  CHAT_PIN        Server → Client   채팅 고정
  CHAT_BANNED     Server → Client   채팅 금지
  CHAT_UNBANNED   Server → Client   채팅 금지 해제
  CHAT_NOTICE     Server → Client   시스템 공지

요청 예시:

``` json
{
  "eventType": "CHAT_SEND",
  "roomId": "10001",
  "payload": {
    "clientMessageId": "msg-client-uuid",
    "messageType": "TEXT",
    "content": "안녕하세요!"
  }
}
```

서버는 `clientMessageId`를 사용해 재전송 메시지 중복을 검사한다.

### 6.5 선물 이벤트

  이벤트           방향              설명
  ---------------- ----------------- ------------------
  GIFT_SEND        Client → Server   선물 요청
  GIFT_RECEIVED    Server → Client   선물 전달
  GIFT_COMBO       Server → Client   연속 선물
  GIFT_RANKING     Server → Client   후원 랭킹
  GIFT_TOP_DONOR   Server → Client   최고 후원자 변경

선물 거래 확정은 REST API와 DB 트랜잭션을 기본으로 한다. WebSocket은
확정된 거래의 실시간 연출과 알림을 담당한다.

### 6.6 게스트 및 배틀 이벤트

  이벤트          방향              설명
  --------------- ----------------- -------------
  GUEST_INVITE    Client → Server   게스트 초대
  GUEST_INVITED   Server → Client   초대 알림
  GUEST_ACCEPT    Client → Server   초대 수락
  GUEST_REJECT    Client → Server   초대 거절
  GUEST_JOINED    Server → Client   게스트 입장
  GUEST_LEFT      Server → Client   게스트 퇴장
  GUEST_MUTED     Server → Client   음소거
  BATTLE_START    Server → Client   배틀 시작
  BATTLE_SCORE    Server → Client   점수 변경
  BATTLE_END      Server → Client   배틀 종료

### 6.7 전달 보장 및 재접속

  이벤트 유형   정책
  ------------- ---------------------------------------
  채팅          중복 제거, 재접속 시 최근 메시지 조회
  시청자 수     최신 값 우선, 중간 이벤트 유실 허용
  선물          거래 원장 기준, 중복 처리 금지
  결제          영구 기록 및 상태 복구
  방송 종료     상태 재조회 및 재전달
  게스트 승인   상태 전이 검증
  좋아요        집계 중심, 중복 방지

재접속 시 클라이언트가 마지막으로 수신한 `sequence`를 전달한다. 서버는
보관 중인 이벤트 중 복구 가능한 범위만 재전송하고, 그 외에는 REST API로
현재 방송 상태 및 최근 메시지를 재조회하게 한다.

------------------------------------------------------------------------

## 7. 미디어 서버 상세 설계

### 7.1 방송 유형별 구성

  방송 유형       송출               시청           목적
  --------------- ------------------ -------------- -----------------
  일반 1인 방송   WebRTC 또는 RTMP   HLS / LL-HLS   대규모 시청
  저지연 방송     WebRTC             WebRTC         실시간 상호작용
  다인 방송       WebRTC             WebRTC SFU     게스트 영상
  OBS 방송        RTMP               HLS / LL-HLS   외부 송출
  VOD             녹화 파일          HLS            다시 보기

### 7.2 권장 미디어 흐름

``` text
Streamer (React Native / Web / OBS)
                  |
          ┌───────┴────────┐
          │                │
       WebRTC             RTMP
          │                │
          └───────┬────────┘
                  |
        LiveKit Ingress / SFU
                  |
          ┌───────┴────────┐
          │                │
      WebRTC SFU        Egress / HLS
          │                │
   BJ / Guests /       HLS Packaging
   Low-latency Viewers     |
                           v
                    Object Storage
                           |
                          CDN
                           |
                         Viewers
```

### 7.3 구성 요소

-   LiveKit Server: WebRTC 룸 및 SFU
-   LiveKit Ingress: RTMP/WHIP 입력
-   LiveKit Egress: 녹화 및 HLS 출력
-   Redis: LiveKit 분산 환경 지원
-   TURN: 직접 연결이 어려운 네트워크의 Relay
-   FFmpeg: 후처리 및 트랜스코딩
-   Object Storage: 녹화 및 VOD 저장
-   CDN: HLS 및 VOD 배포

### 7.4 중요한 확장 제약

10,000명을 하나의 WebRTC SFU 룸에 직접 연결하는 구조는 피한다. 일반적인
대규모 시청은 HLS + CDN으로 분산하고, WebRTC는 BJ, 게스트, 소규모 저지연
시청자에게 사용한다.

LiveKit의 단일 룸 수용량은 서버 사양과 트랙·구독 형태에 영향을 받으며,
분산 구성에서도 하나의 룸은 일반적으로 단일 SFU 노드에 배치된다. 따라서
10,000명 단일 룸을 전제로 하지 말고 실제 미디어 부하 테스트로 한계를
측정해야 한다.

### 7.5 LiveKit 설정 예시

``` yaml
port: 7880

log_level: info

rtc:
  tcp_port: 7881
  port_range_start: 50000
  port_range_end: 60000
  use_external_ip: true

redis:
  address: redis.internal:6379
  password: ${REDIS_PASSWORD}

keys:
  PLATFORM_API_KEY: ${LIVEKIT_API_SECRET}

turn:
  enabled: true
  domain: turn.example.com
  tls_port: 5349

prometheus_port: 6789
```

운영 시 Secret을 설정 파일에 직접 기록하지 않고 Secret Manager 또는
안전한 환경 변수 주입 방식을 사용한다. 실제 설정 키와 지원 여부는
배포하는 LiveKit 버전에 맞춰 공식 설정 문서를 확인한다.

### 7.6 영상 프로파일 예시

  프로파일     해상도   비트레이트 예시
  ---------- -------- -----------------
  Low            480p          700 Kbps
  Medium         720p          1.5 Mbps
  High          1080p            3 Mbps

실제 비트레이트는 콘텐츠, 프레임률, 코덱 및 인코딩 품질에 따라 조정한다.
ABR을 적용해 네트워크 상태에 따라 화질을 변경한다.

### 7.7 대역폭 산정 예시

HLS 720p 평균 1.5Mbps를 가정하면 시청자 8,000명은:

``` text
8,000 × 1.5 Mbps = 12 Gbps
```

WebRTC 시청자 1,500명에게 평균 1.5Mbps를 전달한다고 가정하면:

``` text
1,500 × 1.5 Mbps = 2.25 Gbps
```

단순 합계는 약 14.25Gbps이다. 이는 최종 사용자에게 전달되는 개념적
트래픽이며, CDN 캐시 적중률에 따라 Origin 트래픽은 크게 줄어든다.

### 7.8 녹화 및 VOD

``` text
Live Session
    |
LiveKit Egress
    |
Recording Worker
    |
MP4 / HLS
    |
S3 Object Storage
    |
FFmpeg Transcoding
    |
VOD CDN
```

녹화 작업은 실시간 방송과 분리한다. 녹화 실패가 방송 종료로 이어지지
않도록 별도 Worker와 재시도 큐를 둔다.

### 7.9 SRS 도입 판단

초기에는 LiveKit Ingress를 우선 사용해 미디어 구성의 복잡성을 줄인다.
별도 HLS 패키징, 방송 중계, 외부 송출, 대규모 RTMP 인입 요구가 확인되면
SRS를 독립적으로 도입한다. 처음부터 LiveKit과 SRS를 모두 필수 구성으로
두지 않는다.

------------------------------------------------------------------------

## 8. 인프라 및 배포 구조

### 8.1 초기 용량 계획

아래는 10,000 CCU를 목표로 부하 테스트를 시작하기 위한 초기 가정치이며,
보장 수용량이 아니다.

  서버          초기 권장 사양            수량 역할
  ------------- ----------------------- ------ -------------------
  API           4 vCPU / 8GB                 3 Spring Boot
  Gateway       4 vCPU / 8GB                 3 Go WebSocket
  LiveKit SFU   8\~16 vCPU / 16\~32GB     2\~3 WebRTC
  Ingress       4 vCPU / 4\~8GB              2 RTMP 입력
  Egress        4\~8 vCPU / 8\~16GB          2 녹화 및 HLS
  MariaDB       8 vCPU / 32GB                2 Primary / Replica
  Redis         4 vCPU / 16GB                3 HA 또는 Cluster
  RabbitMQ      4 vCPU / 8GB                 3 메시지 큐
  OpenSearch    4\~8 vCPU / 16\~32GB         3 검색 및 로그
  Worker        4 vCPU / 8GB              2\~3 비동기 작업

미디어 노드는 일반 API 서버와 분리한다. 실제 LiveKit 노드 수는 방송 수,
동시 발행 트랙, 구독자 수, 코덱, 비트레이트, 네트워크 및 패킷 손실에
대한 부하 테스트로 확정한다.

### 8.2 네트워크 구조

``` text
Public Network
  ├── DNS
  ├── CDN
  └── WAF
       |
Public Subnet
  ├── Load Balancer
  ├── API Gateway
  └── TURN Endpoint
       |
Private Application Subnet
  ├── Spring Boot API Cluster
  ├── Go Realtime Gateway Cluster
  ├── Worker Cluster
  └── Admin Web
       |
Dedicated Media Network
  ├── LiveKit SFU
  ├── Ingress
  ├── Egress
  └── TURN
       |
Private Data Subnet
  ├── MariaDB
  ├── Redis
  ├── RabbitMQ
  └── OpenSearch
```

### 8.3 Load Balancer 정책

  대상        권장 방식
  ----------- ----------------------------------------
  REST API    L7 Load Balancer
  WebSocket   L7 또는 L4, 장기 연결 및 타임아웃 고려
  LiveKit     L4 및 UDP 포트 라우팅
  TURN        UDP/TLS 별도 엔드포인트
  HLS         CDN 중심
  DB          Private Network 전용

WebRTC는 UDP와 포트 범위가 중요하므로 일반 HTTP API와 같은 로드밸런싱
정책을 그대로 적용하지 않는다.

### 8.4 Docker Compose 개발 환경

``` text
Docker Compose
 ├── api-server
 ├── realtime-gateway
 ├── mariadb
 ├── redis
 ├── rabbitmq
 ├── opensearch
 ├── livekit
 ├── ingress
 ├── egress
 └── prometheus
```

### 8.5 상용 운영 환경

``` text
Kubernetes
 ├── API Deployment
 ├── Gateway Deployment
 ├── Worker Deployment
 ├── Admin Web Deployment
 └── Monitoring

Dedicated Media Nodes
 ├── LiveKit SFU
 ├── Ingress
 ├── Egress
 └── TURN

Managed / Dedicated Data
 ├── MariaDB HA
 ├── Redis HA
 ├── RabbitMQ Cluster
 └── OpenSearch Cluster
```

초기 개발과 통합 테스트는 Docker Compose로 시작할 수 있다. 상용
운영에서는 API·Gateway·Worker와 미디어 노드의 배포 및 확장 정책을
분리한다. LiveKit은 UDP 및 네트워크 요구사항을 고려해 일반 API Pod와
동일하게 취급하지 않는다.

------------------------------------------------------------------------

## 9. 보안 및 운영 안정성

### 9.1 인증 및 권한

  항목            설계
  --------------- -----------------------------------
  Access Token    짧은 만료 시간
  Refresh Token   Rotation
  기기 인증       Device ID 관리
  WebSocket       연결 초기 JWT 검증
  LiveKit         서버 발급 참가 토큰
  관리자          별도 권한 및 추가 인증
  방송 권한       Host / Guest / Viewer / Moderator

시청자는 기본적으로 영상 송출 권한이 없고, BJ와 승인된 게스트만 publish
권한을 받도록 한다. 토큰은 룸과 identity에 제한하고 만료 시간을
설정한다.

### 9.2 결제 보안

-   Android: Google Play Billing 정책 검토
-   iOS: Apple In-App Purchase 정책 검토
-   Web: PG 결제
-   서버: 영수증 및 거래 검증
-   Webhook: 서명 검증 및 재전송 대응
-   충전: 중복 지급 방지
-   환불: 원거래 참조 및 원장 보정
-   출금: 본인 확인, 심사, 지급 결과 대사

앱 내 디지털 상품과 코인은 앱스토어 결제 정책의 적용 대상이 될 수 있다.
출시 지역 및 시점에 맞는 Apple 및 Google의 최신 정책과 예외 사항을
별도로 확인한다.

### 9.3 콘텐츠 안전 및 모더레이션

``` text
Live Stream
    |
Content Sampling
    ├── Video Frame Analysis
    ├── Audio Analysis
    └── Chat Analysis
             |
        Risk Scoring
             |
     ┌───────┼────────┐
   NORMAL  REVIEW    BLOCK
             |
      Admin Moderation
```

탐지 대상:

-   성인 및 노출 콘텐츠
-   폭력 및 위험 행위
-   불법 촬영물 의심 콘텐츠
-   혐오 및 괴롭힘
-   음성 욕설
-   채팅 스팸
-   도박 및 사기 유도
-   비정상 후원 거래

AI 자동 제재는 오탐 위험을 고려해 단계적으로 적용한다. 긴급 고위험
상황을 제외하면 경고, 검토, 제한 및 운영자 승인 절차를 둔다.

### 9.4 모니터링

  기술            용도
  --------------- ----------------
  Prometheus      메트릭
  Grafana         대시보드
  Loki            로그
  OpenTelemetry   분산 추적
  Alertmanager    장애 알림
  Sentry          웹·모바일 오류

핵심 지표:

**API** - TPS - P95 / P99 Latency - HTTP 5xx 비율 - DB Connection Pool

**Realtime** - 활성 WebSocket 연결 - 초당 메시지 수 - 메시지 지연 -
재접속률 - 방송방별 연결 수

**Media** - SFU CPU / RAM - 송출 비트레이트 - 패킷 손실률 - RTT -
Jitter - WebRTC 연결 성공률 - HLS 지연 시간 - CDN Cache Hit Ratio

**Business** - 결제 성공률 - 선물 전송 성공률 - 코인 잔액 불일치 - 정산
실패 - 환불 처리 지연

------------------------------------------------------------------------

## 10. 10,000 CCU 부하 설계

### 10.1 예시 트래픽 분포

아래 분포는 용량 산정과 부하 테스트를 위한 가정이며 실제 이용 분포는
운영 데이터로 조정한다.

  유형              동시 사용자   비율
  --------------- ------------- ------
  HLS 시청자              8,000    80%
  WebRTC 시청자           1,500    15%
  BJ 및 게스트              500     5%
  합계                   10,000   100%

HLS 시청자는 CDN으로 분산한다. WebRTC 사용자는 SFU에 연결한다. 방송 수와
방송당 게스트 수에 따라 SFU 리소스를 별도 산정한다.

### 10.2 초기 부하 테스트 목표

  테스트          목표
  --------------- -------------------------------
  API 동시 요청   단계적 1,000 TPS 검증
  WebSocket       10,000 연결 유지
  채팅            초당 5,000 메시지 처리 시험
  HLS             8,000명 동시 재생
  WebRTC          방송별 SFU 용량 측정
  선물            초당 100건 이상 시험
  재접속          대규모 재연결 시나리오
  장애 복구       Gateway 및 SFU 노드 장애 시험

이 수치는 초기 시험 목표이며, 제시한 서버 사양으로 보장되는 성능이
아니다. 실제 메시지 크기, 방송 수, 연결 분포, DB 트랜잭션, 네트워크
조건을 반영해 측정한다.

### 10.3 테스트 시나리오

1.  10,000 WebSocket 연결을 일정 시간 유지한다.
2.  모든 연결이 일정 비율로 채팅을 전송한다.
3.  특정 방송방에 접속자가 집중되는 Hot Room 상황을 만든다.
4.  Gateway 한 대를 강제 종료하고 재접속률을 측정한다.
5.  SFU 장애 및 방송 재연결 시나리오를 검증한다.
6.  CDN Cache Hit Ratio를 바꿔 Origin 부하를 측정한다.
7.  결제 및 선물 중복 요청을 대량 발생시켜 원장 정합성을 확인한다.
8.  RabbitMQ 지연 및 Consumer 재시작 상황을 시험한다.

### 10.4 비용 산정 항목

-   CDN 전송량 및 요청 수
-   CDN Cache Hit Ratio
-   Origin 트래픽
-   녹화 저장 공간
-   트랜스코딩 시간
-   TURN Relay 트래픽
-   지역별 네트워크 요금
-   DB 저장 및 백업
-   로그 및 검색 보존 비용

------------------------------------------------------------------------

## 11. 개발 로드맵

총 6단계, 약 26\~36주를 초기 계획으로 한다. 5\~7명 수준의 개발팀과 별도
QA/인프라 역량을 가정하며 병렬 개발과 외부 솔루션 활용에 따라 달라진다.

### 1단계: 기반 시스템 (3\~4주)

-   Gradle 프로젝트 구성
-   공통 모듈 및 예외 처리
-   회원 및 JWT 인증
-   MariaDB / Redis
-   Docker Compose
-   관리자 로그인
-   기본 CI/CD

완료 기준: 로그인, 회원 관리, 기본 배포.

### 2단계: 라이브 방송 (5\~7주)

-   LiveKit 연동
-   방송 생성 및 종료
-   방송 토큰
-   WebRTC 송출
-   HLS 시청
-   RTMP 인입
-   방송 목록
-   방송 상태 관리
-   WebSocket Gateway

완료 기준: BJ 방송과 다수 시청자의 안정적인 접속.

### 3단계: 소셜 및 실시간 기능 (4\~5주)

-   실시간 채팅
-   시청자 수
-   팔로우
-   친구
-   알림
-   DM
-   사용자 차단
-   신고 및 제재

완료 기준: 기본 소셜 라이브 서비스.

### 4단계: 수익화 (5\~7주)

-   코인 충전
-   PG 및 앱스토어 결제
-   거래 원장
-   선물
-   크리에이터 수익
-   정산
-   환불
-   VIP 및 팬클럽

완료 기준: 실제 결제와 수익 정산이 가능한 구조.

### 5단계: 플랫폼 고도화 (5\~7주)

-   다인 방송
-   배틀
-   숏폼
-   VOD
-   랭킹
-   추천 시스템
-   에이전시
-   AI 모더레이션

완료 기준: 상용 소셜 플랫폼의 주요 기능.

### 6단계: 상용화 및 확장 (4\~6주)

-   10,000 CCU 부하 테스트
-   서버 장애 대응
-   미디어 서버 확장
-   CDN 최적화
-   보안 취약점 점검
-   앱스토어 심사
-   개인정보 및 결제 정책 검토
-   운영 대시보드 완성

완료 기준: 실제 운영 가능한 서비스.

### 11.1 권장 인력

  역할                 인원
  ------------------ ------
  Backend                 2
  Realtime / Media        1
  Mobile                  1
  Web / Admin             1
  Infra / DevOps          1
  QA                      1

일부 역할은 겸임할 수 있지만 미디어 서버와 결제 시스템은 전문적인 검증을
수행한다.

------------------------------------------------------------------------

## 12. 출시 승인 기준

  영역   출시 승인 조건
  ------ ----------------------------------
  회원   중복 가입 및 인증 우회 방지
  방송   방송 생성·종료·재접속 정상
  영상   WebRTC 연결 및 HLS 재생 정상
  채팅   메시지 순서 및 중복 처리 검증
  결제   승인 및 중복 충전 방지
  선물   잔액과 거래 원장 일치
  정산   출금 금액과 수익 내역 일치
  소셜   차단 및 신고 정책 정상
  보안   인증 우회 및 권한 상승 방지
  성능   10,000 CCU 부하 테스트 통과
  장애   Gateway 및 미디어 노드 장애 복구
  운영   알림 및 장애 추적 정상

특히 다음 항목은 별도 출시 Gate로 관리한다.

1.  **경제 시스템 무결성:** 모든 코인 증감 내역과 실제 잔액이 일치해야
    한다.
2.  **미디어 장애 복구:** BJ 네트워크 단절이나 SFU 장애 이후 방송 세션이
    잘못된 상태로 남지 않아야 한다.
3.  **대규모 접속:** 10,000명이 접속해도 채팅, 영상 재생, API가 서로
    영향을 주지 않아야 한다.

------------------------------------------------------------------------

## 13. 최종 기술 권장안

  영역               최종 권장
  ------------------ -------------------------------
  Backend            Spring Boot 모듈형 모놀리스
  Realtime Gateway   Go 독립 프로세스
  Media Server       LiveKit
  RTMP               LiveKit Ingress 우선
  대규모 영상        HLS + CDN
  저지연 영상        WebRTC SFU
  녹화               LiveKit Egress
  영상 변환          FFmpeg
  Main DB            MariaDB
  Cache / Presence   Redis
  Message Queue      RabbitMQ
  Search             OpenSearch
  Mobile             React Native
  Web / Admin        React + TypeScript + MUI
  개발 배포          Docker Compose
  상용 배포          Kubernetes + 전용 미디어 노드

### 13.1 구현 순서

1.  DB 및 도메인 설계
2.  Spring Boot 기반 및 인증
3.  LiveKit 연동
4.  Go Gateway
5.  모바일 및 웹 클라이언트
6.  결제 및 수익화
7.  부하 및 장애 검증

초기에는 LiveKit 중심으로 구성하고, 별도 HLS 패키징·중계·외부
송출·대규모 RTMP 인입 요구가 확인되면 SRS를 추가한다.

------------------------------------------------------------------------

## 14. 개발 착수 산출물 체크리스트

-   [ ] 전체 시스템 아키텍처: 서비스 구성도, 네트워크, 데이터 흐름
-   [ ] 기능 명세서: 모듈별 화면 및 업무 처리 로직
-   [ ] DB 설계서: 전체 ERD, 테이블 DDL, 인덱스
-   [ ] REST API 명세서: Request / Response / Error / 권한
-   [ ] WebSocket 명세서: 이벤트, 페이로드, 재접속, 순서
-   [ ] 미디어 서버 설계서: LiveKit, RTMP, HLS, TURN, 녹화
-   [ ] Backend 프로젝트: Gradle, Spring Boot, 모듈별 구현
-   [ ] Realtime 프로젝트: Go Gateway 및 Redis/RabbitMQ
-   [ ] Frontend 프로젝트: React, React Native, 관리자
-   [ ] Infrastructure: Docker, 배포, 모니터링, CI/CD
-   [ ] 테스트 명세서: 부하, 장애, 보안, 정합성 테스트

------------------------------------------------------------------------

## 15. 공식 기술 문서

구현 버전 및 배포 시점에 맞춰 공식 문서를 재확인한다.

-   LiveKit Self-hosting:
    https://docs.livekit.io/transport/self-hosting/
-   LiveKit Deployment:
    https://docs.livekit.io/transport/self-hosting/deployment/
-   LiveKit Ingress: https://docs.livekit.io/transport/media/ingress/
-   LiveKit Egress: https://docs.livekit.io/transport/media/egress/
-   LiveKit Kubernetes:
    https://docs.livekit.io/transport/self-hosting/kubernetes/
-   Apple App Review Guidelines:
    https://developer.apple.com/app-store/review/guidelines/

------------------------------------------------------------------------

## 16. 설계상 유의사항 및 미확정 의사결정

이 문서는 전체 시스템의 기준 아키텍처이며, 다음 항목은 상세 설계 및 기술
검증 단계에서 확정해야 한다.

1.  **10,000 CCU의 정의:** 앱 전체 접속자 기준인지, 동시 영상 시청자
    기준인지 구분한다.
2.  **방송 분포:** 동시 방송 수, 방송당 평균·최대 시청자, 방송당 게스트
    수를 확정한다.
3.  **지연 목표:** 일반 HLS, LL-HLS, WebRTC 각각의 허용 지연을 정한다.
4.  **미디어 품질:** 해상도, FPS, 코덱, ABR 프로파일을 확정한다.
5.  **채팅 보존:** 채팅 저장 여부, 보존 기간, 신고 증거 보존 정책을
    확정한다.
6.  **재화 정책:** 코인 구매·선물·수익 전환·환불·만료·정산 규칙을
    확정한다.
7.  **스토어 정책:** 서비스 출시 국가별 Apple 및 Google 결제 정책을
    검토한다.
8.  **개인정보 및 법률:** 개인정보, 미성년자 보호, 콘텐츠 신고,
    전자상거래 및 지급 관련 법률 검토를 수행한다.
9.  **SLO / SLA:** API 가용성, 방송 시작 성공률, WebRTC 연결 성공률,
    복구 목표를 정의한다.
10. **비용 한도:** CDN, 미디어 전송, 저장, 트랜스코딩, TURN 비용을
    포함한 월 운영비 목표를 정한다.

### 최종 결론

이 플랫폼은 다음의 역할 분리를 핵심으로 구축한다.

-   Spring Boot: 비즈니스 및 데이터 정합성
-   Go: 실시간 연결과 이벤트 전달
-   LiveKit: 영상 및 음성 통신
-   HLS + CDN: 대규모 영상 배포
-   MariaDB: 영구 업무 데이터
-   Redis: 실시간 상태 및 캐시
-   RabbitMQ: 비동기 이벤트 처리

이 구조는 초기에는 모듈형 모놀리스로 개발 복잡도를 관리하면서, 실시간
통신과 미디어 처리 영역을 독립적으로 확장할 수 있도록 설계한 것이다.
