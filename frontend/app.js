const map = L.map("map").setView([28.6328, 77.2195], 15);
L.tileLayer("https://server.arcgisonline.com/ArcGIS/rest/services/World_Street_Map/MapServer/tile/{z}/{y}/{x}", {
  attribution: "Tiles &copy; Esri &mdash; Source: Esri, HERE, Garmin, USGS, Intermap, NGA",
  maxZoom: 19
}).addTo(map);

let markerLayer = L.layerGroup().addTo(map);

async function runSpatialSearch() {
  const center = map.getCenter();
  const accessibleOnly = document.getElementById("accessibleFilter").checked;
  const url = `http://localhost:8080/api/v1/pois/nearby?lat=${center.lat}&lon=${center.lng}&radius=2500&accessibleOnly=${accessibleOnly}`;

  try {
    const res = await fetch(url);
    if (!res.ok) {
      throw new Error(`HTTP ${res.status}`);
    }
    const data = await res.json();

    markerLayer.clearLayers();
    const list = document.getElementById("resultsList");
    list.innerHTML = "";

    data.places.forEach((place) => {
      L.marker([place.latitude, place.longitude])
        .bindPopup(`<strong>${place.name}</strong><br/>${place.distanceMeters}m away`)
        .addTo(markerLayer);

      const li = document.createElement("li");
      li.className = "card";
      li.tabIndex = 0;
      li.textContent = `${place.name} (${place.category}) — ${place.distanceMeters}m away ${place.wheelchairAccessible ? "[Wheelchair Accessible]" : ""}`;
      list.appendChild(li);
    });

    document.getElementById("metrics").textContent =
      `Source: ${data.source} | Latency: ${data.latencyMs}ms | Found: ${data.count}`;

    const topPlace = data.places[0];
    document.getElementById("srAnnouncer").textContent = topPlace
      ? `Nearest landmark: ${topPlace.name}, ${topPlace.distanceMeters} meters away.`
      : "No matching places found in this radius.";
  } catch (err) {
    document.getElementById("metrics").textContent = `Query failed: ${err.message} (Check backend logs on port 8080)`;
  }
}

document.getElementById("searchBtn")?.addEventListener("click", runSpatialSearch);
document.getElementById("map")?.addEventListener("keydown", (e) => {
  if (e.key === "Enter") {
    runSpatialSearch();
  }
});

runSpatialSearch();