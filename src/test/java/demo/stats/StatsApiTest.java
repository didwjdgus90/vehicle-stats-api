package demo.stats;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:stats_test;MODE=MySQL",
    "spring.datasource.username=sa", "spring.datasource.password="
})
@AutoConfigureMockMvc
class StatsApiTest {
    @Autowired MockMvc mvc;

    private ResultActions query(String ym, String region, String type) throws Exception {
        return mvc.perform(get("/stats").param("ym", ym).param("region", region).param("type", type));
    }

    @Test void seoulPassengerVehicles() throws Exception {
        query("202602", "서울", "승용").andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(3))
            .andExpect(jsonPath("$[0].usage").value("관용")).andExpect(jsonPath("$[0].total").value(4834))
            .andExpect(jsonPath("$[1].usage").value("자가용")).andExpect(jsonPath("$[1].total").value(2658313))
            .andExpect(jsonPath("$[2].usage").value("영업용")).andExpect(jsonPath("$[2].total").value(107041));
    }

    @Test void noMatchingRows() throws Exception {
        query("202603", "서울", "승용").andExpect(status().isOk()).andExpect(content().json("[]"));
    }

    @Test void invalidMonth() throws Exception {
        query("202613", "서울", "승용").andExpect(status().isBadRequest());
    }

    @Test void rejectsWrongFormat() throws Exception {
        query("2026-2", "서울", "승용").andExpect(status().isBadRequest());
    }

    @Test void blankRegion() throws Exception {
        query("202602", " ", "승용").andExpect(status().isBadRequest());
    }

    @Test void missingType() throws Exception {
        mvc.perform(get("/stats").param("ym","202602").param("region","서울"))
            .andExpect(status().isBadRequest());
    }

    @Test void unknownRegionOrTypeReturnsNotFound() throws Exception {
        query("202602", "서울시", "승용").andExpect(status().isNotFound());
        query("202602", "서울", "미등록차종").andExpect(status().isNotFound());
    }

    @Test void groupsRowsOfSameUsage() throws Exception {
        query("202602", "예시지역", "승용").andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].total").value(10));
    }
}
