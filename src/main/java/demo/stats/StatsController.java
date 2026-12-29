package demo.stats;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
class StatsController {
    private final StatsService service;

    StatsController(StatsService service) {
        this.service = service;
    }

    @GetMapping("/stats")
    List<UsageTotal> stats(@RequestParam String ym,
                           @RequestParam String region,
                           @RequestParam String type) {
        return service.find(ym, region, type);
    }
}
