# 자동차 등록 통계 조회 API

기준년월과 지역, 차종을 받아 용도별 등록 대수를 반환하는 Spring Boot 학습용 예제입니다. 기존 자동차 등록 통계 팀 프로젝트의 DB 구조를 참고했고, 이 저장소의 API 코드 작성과 테스트 실행에는 Codex를 사용했습니다.

## 실행

Java 21과 Maven 3.9 환경에서 저장소 루트의 다음 명령을 실행합니다.

```sh
mvn clean package
java -jar target/vehicle-stats-api-1.0.0.jar
```

[서울 승용차 조회](http://127.0.0.1:8097/stats?ym=202602&region=서울&type=승용) · 기본값은 로컬 H2 메모리 DB입니다. [schema.sql](src/main/resources/schema.sql)에 서울 승용차 3행과 필터·합산 검증용 가상 행을 넣었습니다.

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
| 202602, 서울시, 승용 | 404 | 등록된 지역명은 서울 |
| 202602, 서울, 미등록차종 | 404 | 차종 목록에 없는 이름 |

[Controller](src/main/java/demo/stats/StatsController.java)는 필수값과 연월 형식을 검사합니다. [Repository](src/main/java/demo/stats/StatsRepository.java)는 JdbcTemplate으로 사용자 입력을 바인딩합니다. 지역명과 차종명은 각각 고유합니다. 첫 SQL은 두 서브쿼리로 월별 통계와 무관하게 ID를 찾습니다. 하나라도 NULL이면 컨트롤러가 404로 응답합니다.

두 ID가 모두 있을 때만 두 번째 SQL을 실행합니다. 용도명은 JOIN으로 가져오고 용도 ID와 이름으로 묶어 합산한 뒤 ID순으로 정렬합니다. 집계 대상 행이 없으면 200과 빈 배열을 반환합니다. 이렇게 하면 사용자가 입력한 이름을 수정해야 하는 경우와 다른 달을 선택할 수 있는 경우를 구분할 수 있습니다.

## 검증 범위

- [MockMvc 테스트](src/test/java/demo/stats/StatsApiTest.java) 8건은 H2에서 실행합니다. 정상 조회, 빈 결과, 잘못된 월, 형식 오류, 공백 지역, 차종 누락, 미등록 이름, 동일 용도 복수 행 합산을 검증합니다. 미등록 이름 테스트는 지역과 차종을 각각 바꿔 두 요청을 보냅니다.
- 별도 로컬 MySQL 8.4.10에서 [팀 SQL의 자동차 등록 부분](https://github.com/SKNETWORKS-FAMILY-AICAMP/SKN29-1st-4team/blob/main/database/car_db.sql#L5-L177)을 이용해 4개 테이블과 통계 204행을 구성했습니다. 서버에 위 다섯 요청을 보내 HTTP 응답을 대조했습니다. 수치의 기준은 저장소에 있는 예시 데이터입니다.

## MySQL로 실행하기

전용 테스트 DB에 팀 SQL의 5–177행을 먼저 적용합니다. 네 테이블에 조회 권한이 있는 사용자를 준비합니다. 실행하는 터미널에서 아래 환경 변수를 설정하고 같은 JAR을 실행하면 됩니다.

| 환경 변수 | 내용 |
|---|---|
| STATS_DB_URL | jdbc:mysql://127.0.0.1:3306/car_db |
| STATS_DB_USER | 조회 전용 사용자 이름 |
| STATS_DB_PASSWORD | 해당 계정 비밀번호 |

외부 MySQL에서는 앱이 초기화 SQL을 실행하지 않습니다.
