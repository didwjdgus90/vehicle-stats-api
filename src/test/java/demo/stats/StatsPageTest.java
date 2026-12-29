package demo.stats;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.ResponseEntity;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
    "spring.datasource.url=jdbc:h2:mem:stats_views;MODE=MySQL",
    "spring.datasource.username=sa", "spring.datasource.password="
})
class StatsPageTest {
    @Autowired TestRestTemplate client;

    private String page(String ym, String region, String type, int status) {
        ResponseEntity<String> res = client.getForEntity("/?ym={ym}&region={region}&type={type}",
                String.class, ym, region, type);
        assertThat(res.getStatusCode().value()).isEqualTo(status);
        return res.getBody();
    }

    @Test void passengerCars() {
        assertThat(page("202602", "서울", "승용", 200))
            .contains("2,770,188대", "4,834", "2,658,313", "107,041");
    }

    @Test void emptyMonth() {
        assertThat(page("202603", "서울", "승용", 200))
            .contains("해당 월의 등록 통계가 없습니다").doesNotContain("<table");
    }

    @Test void invalidMonth() {
        assertThat(page("202613", "서울", "승용", 400))
            .contains("조회 조건을 확인", "202613").doesNotContain("<table");
    }

    @Test void unknownRegion() {
        assertThat(page("202602", "서울시", "승용", 404))
            .contains("등록되지 않은 지역", "서울시").doesNotContain("<table");
    }

    @Test void unknownType() {
        assertThat(page("202602", "서울", "미등록차종", 404))
            .contains("등록되지 않은 지역", "미등록차종").doesNotContain("<table");
    }

    @Test void escapesInput() {
        assertThat(page("202602", "<b>서울</b>", "승용", 404))
            .contains("&lt;b&gt;서울").doesNotContain("<b>서울</b>");
    }
}
