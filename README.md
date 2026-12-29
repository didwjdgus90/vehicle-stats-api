# 자동차 등록 통계 조회 · Spring Boot와 JSP

같은 조회 조건을 [JSP 화면](src/main/webapp/WEB-INF/views/stats.jsp)과 JSON API 두 방식으로 확인할 수 있습니다. 지역 이름이 잘못된 경우와 해당 월의 통계가 없는 경우를 구분해 안내합니다.

이 예제는 자동차 등록 통계 팀 프로젝트의 DB 구조를 참고한 개인 실습입니다. 코드 작성과 실행 검증에 Codex를 사용했습니다. `main`에는 기존 API가 있고, `jsp-demo` 브랜치에는 JSP 화면과 공통 서비스, 화면 테스트가 추가돼 있습니다.

## 로컬에서 실행하기

JDK 21과 Maven 3.9를 준비하고 아래 명령을 순서대로 실행합니다.

```sh
git clone --branch jsp-demo --single-branch https://github.com/didwjdgus90/vehicle-stats-api.git
cd vehicle-stats-api
mvn package
java -jar target/vehicle-stats-jsp-1.0.0.war
```

서버가 시작되면 같은 PC의 브라우저에서 다음 주소를 엽니다. 별도 DB를 설치할 필요가 없습니다. 실행한 터미널에서 Ctrl+C를 누르면 종료됩니다.

- [JSP 조회 화면](http://127.0.0.1:8098/) — 기본 조건은 202602, 서울, 승용입니다.
- [같은 조건의 JSON 응답](http://127.0.0.1:8098/stats?ym=202602&region=%EC%84%9C%EC%9A%B8&type=%EC%8A%B9%EC%9A%A9) — 용도별 등록 대수 세 건이 반환됩니다.

### 입력값을 바꿔 보기

| 기준년월 | 지역 | 차종 | HTTP | 화면에서 확인할 내용 |
|---|---|---|---|---|
| 202602 | 서울 | 승용 | 200 | 관용 4,834대, 자가용 2,658,313대, 영업용 107,041대. 합계 2,770,188대 |
| 202603 | 서울 | 승용 | 200 | 지역과 차종은 등록돼 있지만 해당 월의 통계가 없습니다. API는 빈 배열을 반환합니다. |
| 202613 | 서울 | 승용 | 400 | 월을 01~12 범위로 입력하도록 안내합니다. |
| 202602 | 서울시 | 승용 | 404 | ‘서울시’ 대신 등록된 지역명 ‘서울’을 안내합니다. |
| 202602 | 서울 | 미등록차종 | 404 | 등록된 지역과 차종을 선택하도록 안내합니다. |

[H2 초기 데이터](src/main/resources/schema.sql)에는 [기존 팀 프로젝트의 서울 승용차 표본 3행](https://github.com/SKNETWORKS-FAMILY-AICAMP/SKN29-1st-4team/blob/main/database/car_db.sql#L52-L55)과 필터·합산 검증용 가상 행이 들어 있습니다. 위 결과는 이 표본 기준입니다.

## 요청 처리 순서

1. 화면 요청은 [StatsPageController](src/main/java/demo/stats/StatsPageController.java)가, JSON 요청은 [StatsController](src/main/java/demo/stats/StatsController.java)가 받습니다. 두 컨트롤러는 [StatsService](src/main/java/demo/stats/StatsService.java)의 같은 메서드를 호출합니다.
2. 서비스는 기준년월과 필수 입력값을 검사합니다. [StatsRepository](src/main/java/demo/stats/StatsRepository.java)는 JdbcTemplate으로 입력값을 바인딩하고 두 서브쿼리로 지역과 차종 ID를 먼저 조회합니다. 한쪽이라도 없으면 서비스에서 404로 처리합니다.
3. 두 ID가 있으면 용도 테이블을 JOIN하고 GROUP BY로 집계합니다. 해당 월의 행이 없어도 이름은 유효하므로 200으로 응답합니다.
4. 화면 컨트롤러가 응답 코드와 표에 필요한 값을 모델에 넣습니다. [stats.jsp](src/main/webapp/WEB-INF/views/stats.jsp)는 JSTL의 `c:choose`로 안내 문구 또는 표를 선택하고, `c:out`으로 입력값의 HTML 특수문자를 이스케이프합니다.

## 테스트와 범위

`mvn test`로 H2 기반 테스트 14건을 실행합니다. `mvn package`에도 테스트가 포함됩니다.

- [API 테스트 8건](src/test/java/demo/stats/StatsApiTest.java) — MockMvc로 정상 조회, 빈 결과, 잘못된 월과 형식, 공백 지역, 차종 누락, 미등록 이름, 복수 행 합산을 검사합니다.
- [JSP 화면 테스트 6건](src/test/java/demo/stats/StatsPageTest.java) — 내장 Tomcat에 HTTP 요청을 보내 위 다섯 경우의 상태 코드와 응답 HTML을 검사합니다. 여섯 번째는 사용자가 입력한 HTML 태그가 문자로 표시되는지 확인합니다.

기존 API는 별도로 로컬 MySQL 8.4.10에서 [팀 SQL의 자동차 등록 부분](https://github.com/SKNETWORKS-FAMILY-AICAMP/SKN29-1st-4team/blob/main/database/car_db.sql#L5-L177)을 적용한 4개 테이블과 통계 204행으로 다섯 요청을 확인했습니다. 이 브랜치의 JSP 검증은 H2에서 진행했습니다.

MySQL을 사용할 경우 조회 전용 계정과 별도 실습 DB를 준비한 뒤 환경 변수 `STATS_DB_URL`, `STATS_DB_USER`, `STATS_DB_PASSWORD`를 설정하고 WAR를 실행합니다. 외부 DB에서는 초기화 SQL이 실행되지 않습니다.
