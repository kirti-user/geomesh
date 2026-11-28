# GeoMesh

Full-stack spatial proximity search and accessible landmark discovery service built with Spring Boot, PostGIS, Redis, and TypeScript.

## Why I Built This
Standard web maps rely heavily on visual canvas interactions and run expensive radius queries when unindexed. GeoMesh explores two practical geospatial engineering patterns:
1. **Two-tier spatial retrieval:** Combining PostGIS GiST R-Tree geography indexes (`ST_DWithin`) with grid-bucketed Redis caching for sub-15ms repeat queries.
2. **Keyboard and screen-reader map exploration:** Exposing ARIA live announcements and keyboard focus navigation alongside Leaflet map tiles so landmarks can be queried without a mouse.

## Architecture
- **Backend:** Java 17, Spring Boot, JdbcTemplate (explicit SQL without heavy ORM overhead), Redis
- **Spatial Database:** PostgreSQL 16 + PostGIS 3.4 (`GEOGRAPHY(Point, 4326)` with GiST index)
- **Frontend:** TypeScript, HTML5, CSS3, Leaflet, ARIA Live Regions

## Running Locally
1. Start PostGIS and Redis:
   ```bash
   docker-compose up -d
   ```
2. Run the Spring Boot API:
   ```bash
   cd backend && mvn spring-boot:run
   ```
3. Open `frontend/index.html` in your browser (both `app.ts` and pre-compiled `app.js` are included).

## Sample Query & Benchmark
```bash
curl "http://localhost:8080/api/v1/pois/nearby?lat=28.6328&lon=77.2195&radius=2500&accessibleOnly=true"
```
- **Cold query (PostGIS GiST index):** ~18–35 ms
- **Warm query (Redis spatial bucket cache):** ~2–6 ms
