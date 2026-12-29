package demo.stats;

import java.util.List;
import java.util.Map;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

@Controller
class StatsPageController {
    private final StatsService service;

    StatsPageController(StatsService service) {
        this.service = service;
    }

    @GetMapping("/")
    String show(@RequestParam(required = false) String ym,
                @RequestParam(required = false) String region,
                @RequestParam(required = false) String type,
                Model model, HttpServletResponse response) {
        // Only the initial page load gets defaults. Keep invalid inputs editable.
        if (ym == null && region == null && type == null) {
            ym = "202602";
            region = "서울";
            type = "승용";
        }
        ym = ym == null ? "" : ym;
        region = region == null ? "" : region.strip();
        type = type == null ? "" : type.strip();
        model.addAttribute("ym", ym);
        model.addAttribute("region", region);
        model.addAttribute("type", type);
        try {
            List<UsageTotal> totals = service.find(ym, region, type);
            model.addAttribute("rows", totals.stream()
                .map(row -> Map.of("name", row.usage(), "count", row.total())).toList());
            model.addAttribute("sum", totals.stream().mapToLong(UsageTotal::total).sum());
            model.addAttribute("status", 200);
        } catch (ResponseStatusException error) {
            int status = error.getStatusCode().value();
            if (status != 400 && status != 404) throw error;
            response.setStatus(status);
            model.addAttribute("status", status);
        }
        return "stats";
    }
}
