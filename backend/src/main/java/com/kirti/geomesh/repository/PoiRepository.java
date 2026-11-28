package com.kirti.geomesh.repository;

import com.kirti.geomesh.model.PoiRecord;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class PoiRepository {

    private final JdbcTemplate jdbcTemplate;

    public PoiRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<PoiRecord> findNearbyIndexed(double lat, double lon, double radiusMeters, boolean accessibleOnly) {
        String sql = "SELECT id, name, category, wheelchair_accessible, "
                   + "ST_Y(geom::geometry) AS lat, ST_X(geom::geometry) AS lon, "
                   + "ST_Distance(geom, ST_SetSRID(ST_MakePoint(?, ?), 4326)::geography) AS dist "
                   + "FROM points_of_interest "
                   + "WHERE ST_DWithin(geom, ST_SetSRID(ST_MakePoint(?, ?), 4326)::geography, ?) "
                   + (accessibleOnly ? "AND wheelchair_accessible = TRUE " : "")
                   + "ORDER BY dist ASC LIMIT 100";

        return jdbcTemplate.query(sql, (rs, rowNum) -> new PoiRecord(
                rs.getLong("id"),
                rs.getString("name"),
                rs.getString("category"),
                rs.getBoolean("wheelchair_accessible"),
                rs.getDouble("lat"),
                rs.getDouble("lon"),
                Math.round(rs.getDouble("dist") * 10.0) / 10.0
        ), lon, lat, lon, lat, radiusMeters);
    }
}
