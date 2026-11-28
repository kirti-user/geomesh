package com.kirti.geomesh.controller;

import com.kirti.geomesh.service.SpatialSearchService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/pois")
@CrossOrigin(origins = "*")
public class PoiSearchController {

    private final SpatialSearchService searchService;

    public PoiSearchController(SpatialSearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping("/nearby")
    public ResponseEntity<Map<String, Object>> getNearbyPlaces(
            @RequestParam double lat,
            @RequestParam double lon,
            @RequestParam(defaultValue = "1000") double radius,
            @RequestParam(defaultValue = "false") boolean accessibleOnly) {

        if (lat < -90 || lat > 90 || lon < -180 || lon > 180 || radius <= 0 || radius > 50000) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid coordinates or radius"));
        }

        return ResponseEntity.ok(searchService.searchNearby(lat, lon, radius, accessibleOnly));
    }
}
