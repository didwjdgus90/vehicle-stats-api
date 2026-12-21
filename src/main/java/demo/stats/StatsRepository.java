package demo.stats;

import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

record FilterIds(Integer regionId, Integer typeId) {}
record UsageTotal(String usage, long total) {}

@Repository
class StatsRepository {
    private final JdbcTemplate jdbc;

    StatsRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // Each unique name yields one ID or NULL, even when the month has no statistics.
    FilterIds lookup(String region, String type) {
        String sql = """
            SELECT (SELECT region_id FROM region WHERE region_name = ?) AS region_id,
                   (SELECT type_id FROM vehicle_type WHERE type_name = ?) AS type_id
            """;
        return jdbc.queryForObject(sql, (row, i) ->
            new FilterIds(row.getObject("region_id", Integer.class),
                          row.getObject("type_id", Integer.class)),
            region, type);
    }

    List<UsageTotal> find(String ym, FilterIds ids) {
        String sql = """
            SELECT u.usage_name, SUM(v.vehicle_count) AS total
            FROM vehicle_stat v
            JOIN usage_type u ON v.usage_id = u.usage_id
            WHERE v.stat_year_month = ?
              AND v.region_id = ? AND v.type_id = ?
            GROUP BY u.usage_id, u.usage_name
            ORDER BY u.usage_id
            """;
        return jdbc.query(sql, (row, i) ->
            new UsageTotal(row.getString("usage_name"), row.getLong("total")),
            ym, ids.regionId(), ids.typeId());
    }
}
