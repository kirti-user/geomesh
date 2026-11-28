package com.kirti.geomesh.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kirti.geomesh.model.PoiRecord;
import com.kirti.geomesh.repository.PoiRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SpatialSearchService {

    private final PoiRepository poiRepository;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public SpatialSearchService(PoiRepository poiRepository,
                                StringRedisTemplate redisTemplate,
                                ObjectMapper objectMapper) {
        this.poiRepository = poiRepository;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    public Map<String, Object> searchNearby(double lat, double lon, double radiusMeters, boolean accessibleOnly) {
        long startNs = System.nanoTime();
        String bucketKey = buildSpatialBucketKey(lat, lon, radiusMeters, accessibleOnly);

        List<PoiRecord> results = readFromCache(bucketKey);
        String source = "REDIS_GEOHASH_CACHE";

        if (results == null) {
            results = poiRepository.findNearbyIndexed(lat, lon, radiusMeters, accessibleOnly);
            writeToCache(bucketKey, results);
            source = "POSTGIS_GIST_INDEX";
        }

        double latencyMs = Math.round(((System.nanoTime() - startNs) / 1_000_000.0) * 100.0) / 100.0;

        Map<String, Object> response = new HashMap<>();
        response.put("source", source);
        response.put("latencyMs", latencyMs);
        response.put("count", results.size());
        response.put("places", results);
        return response;
    }

    private String buildSpatialBucketKey(double lat, double lon, double radius, boolean accessibleOnly) {
        double gridLat = Math.round(lat * 1000.0) / 1000.0;
        double gridLon = Math.round(lon * 1000.0) / 1000.0;
        return "geo:nearby:" + gridLat + ":" + gridLon + ":" + (int) radius + ":" + accessibleOnly;
    }

    private List<PoiRecord> readFromCache(String key) {
        try {
            String raw = redisTemplate.opsForValue().get(key);
            if (raw != null) {
                return objectMapper.readValue(raw, new TypeReference<List<PoiRecord>>() {});
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private void writeToCache(String key, List<PoiRecord> records) {
        try {
            String serialized = objectMapper.writeValueAsString(records);
            redisTemplate.opsForValue().set(key, serialized, Duration.ofMinutes(5));
        } catch (Exception ignored) {
        }
    }
}
