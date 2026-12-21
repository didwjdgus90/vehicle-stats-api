# 자동차 등록 통계 조회 API

기준년월과 지역, 차종을 받아 용도별 등록 대수를 반환하는 Spring Boot 학습용 예제입니다. 기존 자동차 등록 통계 팀 프로젝트의 DB 구조를 참고했고, 이 저장소의 API 코드 작성과 테스트 실행에는 Codex를 사용했습니다.

## 실행

Java 21과 Maven 3.9 환경에서 저장소 루트의 다음 명령을 실행합니다.

```sh
mvn clean package
java -jar target/vehicle-stats-api-1.0.0.jar
```

[서울 승용차 조회](http://127.0.0.1:8097/stats?ym=202602&region=서울&type=승용) · 기본값은 로컬 H2 메모리 DB입니다. [schema.sql](schema.sql)에 서울 승용차 3행과 필터·합산 검증용 가상 행을 넣었습니다.

```http
GET /stats?ym=202602&region=서울&type=승용
```

```json
[
  {"usage":"관용","total":4834},
  {"usage":"자가용","total":2658313},
  {"usage":"영업용","total":107041}
]
```

| 입력 | HTTP | 결과 |
|---|---|---|
| 202602, 서울, 승용 | 200 | 3행의 합계 2,770,188대 |
| 202603, 서울, 승용 | 200 | 해당 자료가 없어 빈 배열 반환 |
| 202613, 서울, 승용 | 400 | 존재하지 않는 월 |

[Controller](StatsController.java)는 필수값과 연월 형식을 검사합니다. [Repository](StatsRepository.java)는 JdbcTemplate으로 사용자 입력을 바인딩합니다. 지역과 차종은 이름으로 ID를 찾고, 용도명은 JOIN으로 가져옵니다. 용도 ID와 이름으로 묶어 합산한 뒤 ID순으로 정렬합니다.

## 검증 범위

- [MockMvc 테스트](StatsApiTest.java) 7건은 H2에서 실행합니다. 위 세 경우에 잘못된 형식, 공백 지역, 차종 누락, 동일 용도 복수 행 합산을 더했습니다.
- 별도 로컬 MySQL 8.4.10에서 [팀 SQL의 자동차 등록 부분](https://github.com/SKNETWORKS-FAMILY-AICAMP/SKN29-1st-4team/blob/main/database/car_db.sql#L5-L177)을 이용해 4개 테이블과 통계 204행을 구성했습니다. 서버에 위 세 요청을 보내 HTTP 응답을 대조했습니다. 수치의 기준은 저장소에 있는 예시 데이터입니다.

## MySQL로 실행하기

전용 테스트 DB에 팀 SQL의 5–177행을 먼저 적용합니다. 네 테이블에 조회 권한이 있는 사용자를 준비합니다. 실행하는 터미널에서 아래 환경 변수를 설정하고 같은 JAR을 실행하면 됩니다.

| 환경 변수 | 내용 |
|---|---|
| STATS_DB_URL | jdbc:mysql://127.0.0.1:3306/car_db |
| STATS_DB_USER | 조회 전용 사용자 이름 |
| STATS_DB_PASSWORD | 해당 계정 비밀번호 |

외부 MySQL에서는 앱이 초기화 SQL을 실행하지 않습니다. 실습에서 쓰는 테이블과 테스트가 한눈에 보이도록 Maven의 소스·테스트 경로를 프로젝트 루트로 지정했습니다.
