# 하양 캠퍼스 마켓

[简体中文](README.md) · **한국어**

2026학년도 2학기 Java 프로그래밍 기말 프로젝트 · 장위펑(HONGKE417)

대구가톨릭대학교 효성캠퍼스(하양)를 배경으로 만든 교내 중고거래 프로젝트입니다. 학생은 마켓 계정을 만들어 물품을 검색하거나 등록하고, 주문한 뒤 직접 만나 물품을 주고받을 수 있습니다. 주문 확인, 수령, 취소 및 후기는 서버에 기록됩니다.

[한국어 시연 영상(YouTube)](https://youtu.be/jsY5pHbdSlc) · [기말 프로젝트 제출문](SUBMISSION.ko.md)

![효성캠퍼스 회원가입 화면](docs/images/register-ko.png)

## 실행 방법

JDK 21이 필요합니다. 저장소에 포함된 Maven Wrapper로 실행하며 기본 데이터베이스는 H2 파일 모드입니다.

```powershell
git clone https://github.com/HONGKE417/campus-market.git
cd campus-market
.\mvnw.cmd spring-boot:run
```

Linux와 macOS에서는 `./mvnw spring-boot:run`을 실행합니다. 브라우저에서 [마켓 홈](http://localhost:8080/) 또는 [회원가입](http://localhost:8080/register.html)에 접속합니다. 처음 실행해 데이터베이스가 비어 있으면 데모 계정 `stu_li`, `stu_wang`, `stu_zhao`가 생성됩니다. 이 계정의 비밀번호는 모두 `123456`입니다.

## 주요 기능과 API

| 기능 | 구현 내용 |
|---|---|
| 회원가입과 로그인 | 별도의 마켓 계정을 사용합니다. 회원가입은 한국어와 중국어를 지원하며 기본 이용 캠퍼스는 효성캠퍼스입니다. |
| 상품 | 웹에서 목록을 보고, 키워드나 분류로 검색하며, 상품을 등록하고 주문할 수 있습니다. 상품 수정과 판매 중지는 API로 처리합니다. |
| 주문 | 판매자 확인, 구매자 수령 확인, 양측의 취소와 주문 조회를 API로 제공합니다. 상태 머신이 주문 전이를 검증하고, 주문 생성 시 상품 행을 잠급니다. |
| 신용 점수와 후기 | 거래 완료, 주문 취소 및 후기 점수가 신용 점수에 반영됩니다. 프로필에서 점수와 등급을 확인할 수 있습니다. |

주요 API 경로는 `/api/auth`, `/api/users`, `/api/items`, `/api/orders`, `/api/reviews`입니다. 요청 예시와 결과는 [실행 및 결과](docs/05-results.md)에 정리했습니다. 회원가입 화면의 캠퍼스명, 주소, 거래 장소는 [대학 공식 효성캠퍼스 안내](https://dcu.cu.ac.kr/introduction/campus/hyoseong)를 참고했습니다.

## 구조와 테스트

브라우저에서 실행되는 HTML, CSS, JavaScript가 Spring Boot 4.2 서버와 REST API로 통신합니다. Java 서버는 Controller, Service, Repository로 구성되며 데이터는 JPA로 관리합니다. 비밀번호는 무작위 솔트를 사용한 PBKDF2로 저장하고, 인증 토큰에는 HMAC-SHA256 서명을 적용합니다.

Windows에서는 `.\mvnw.cmd -B clean verify`, Linux와 macOS에서는 `./mvnw -B clean verify`를 실행합니다. 자동화 테스트는 회원가입, 비밀번호와 토큰, 주문 상태 전이, 순차 중복 주문 차단, 취소 시 신용 점수 저장, 점수 경계값을 검증합니다.

## 프로젝트 보고서

세부 보고서는 중국어로 작성했습니다.

| 문서 | 내용 |
|---|---|
| [01 주제 선정 이유](docs/01-topic-rationale.md) | 교내 거래 문제와 수업 내용의 적용 |
| [02 관련 연구](docs/02-related-work.md) | 유사 서비스와 기술 대안 |
| [03 프로그램 설계](docs/03-design.md) | 요구사항, 데이터 구조, 주문 상태와 트랜잭션 |
| [04 프로그램 구현](docs/04-implementation.md) | 주요 모듈과 구현 위치 |
| [05 실행 및 결과](docs/05-results.md) | 실행 환경, 테스트, API 및 회원가입 화면 |
| [06 분석과 토의](docs/06-analysis.md) | 데이터 일관성, 성능과 적용 범위 |
| [07 참고 문헌](docs/07-references.md) | 기술 문서와 캠퍼스 정보 출처 |
| [08 부록](docs/08-appendix.md) | 직접 작성한 부분, AI 활용 범위와 코드 줄 수 산정 |

작성자는 신용 점수 정책 초안을 직접 커밋했습니다. 실행 가능한 버전은 작성자와 AI의 협업 결과입니다. 기여 범위와 비율의 산정 기준은 [부록](docs/08-appendix.md), 외부 의존성은 [제3자 구성요소 안내](THIRD_PARTY.md)에서 확인할 수 있습니다.

[MIT 라이선스](LICENSE) © 2026 장위펑
