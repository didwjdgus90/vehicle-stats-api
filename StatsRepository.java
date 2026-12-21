package demo.stats;

import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

record UsageTotal(String usage, long total) {}

@Repository
class StatsRepository {
    private final JdbcTemplate jdbc;

    StatsRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    List<UsageTotal> find(String ym, String region, String type) {
        String sql = """
            SELECT u.usage_name, SUM(v.vehicle_count) AS total
            FROM vehicle_stat v
            JOIN usage_type u ON v.usage_id = u.usage_id
            WHERE v.stat_year_month = ?
              AND v.region_id = (
                  SELECT region_id FROM region WHERE region_name = ?
              )
              AND v.type_id = (
                  SELECT type_id FROM vehicle_type WHERE type_name = ?
              )
            GROUP BY u.usage_id, u.usage_name
            ORDER BY u.usage_id
            """;
        return jdbc.query(sql, (row, i) ->
            new UsageTotal(row.getString("usage_name"), row.getLong("total")),
            ym, region, type);
    }
}
