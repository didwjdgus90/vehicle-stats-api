package demo.stats;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
class StatsController {
    private final StatsRepository repository;
    private static final DateTimeFormatter YM =
        DateTimeFormatter.ofPattern("uuuuMM").withResolverStyle(ResolverStyle.STRICT);

    StatsController(StatsRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/stats")
    List<UsageTotal> stats(@RequestParam String ym,
                           @RequestParam String region,
                           @RequestParam String type) {
        if (!ym.matches("[0-9]{6}") || region.isBlank() || type.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Check ym, region and type");
        }
        try {
            YearMonth.parse(ym, YM);
        } catch (DateTimeParseException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid calendar month");
        }
        FilterIds ids = repository.lookup(region.strip(), type.strip());
        if (ids.regionId() == null || ids.typeId() == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown region or vehicle type");
        }
        return repository.find(ym, ids);
    }
}
