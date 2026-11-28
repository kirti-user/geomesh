declare const L: any;

interface PoiRecord {
  id: number;
  name: string;
  category: string;
  wheelchairAccessible: boolean;
  latitude: number;
  longitude: number;
  distanceMeters: number;
}

const map = L.map("map").setView([28.6328, 77.2195], 15);
L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png", {
  attribution: "&copy; OpenStreetMap contributors"
}).addTo(map);

let markerLayer = L.layerGroup().addTo(map);

async function runSpatialSearch(): Promise<void> {
  const center = map.getCenter();
  const accessibleOnly = (document.getElementById("accessibleFilter") as HTMLInputElement).checked;
  const url = `http://localhost:8080/api/v1/pois/nearby?lat=${center.lat}&lon=${center.lng}&radius=2500&accessibleOnly=${accessibleOnly}`;

  const res = await fetch(url);
  const data = await res.json();

  markerLayer.clearLayers();
  const list = document.getElementById("resultsList") as HTMLUListElement;
  list.innerHTML = "";

  data.places.forEach((place: PoiRecord) => {
    L.marker([place.latitude, place.longitude])
      .bindPopup(`<strong>${place.name}</strong><br/>${place.distanceMeters}m away`)
      .addTo(markerLayer);

    const li = document.createElement("li");
    li.className = "card";
    li.tabIndex = 0;
    li.textContent = `${place.name} (${place.category}) — ${place.distanceMeters}m away ${place.wheelchairAccessible ? "[Wheelchair Accessible]" : ""}`;
    list.appendChild(li);
  });

  (document.getElementById("metrics") as HTMLElement).textContent =
    `Source: ${data.source} | Latency: ${data.latencyMs}ms | Found: ${data.count}`;

  const topPlace = data.places[0];
  (document.getElementById("srAnnouncer") as HTMLElement).textContent = topPlace
    ? `Nearest landmark: ${topPlace.name}, ${topPlace.distanceMeters} meters away.`
    : "No matching places found in this radius.";
}

document.getElementById("searchBtn")?.addEventListener("click", runSpatialSearch);
document.getElementById("map")?.addEventListener("keydown", (e: KeyboardEvent) => {
  if (e.key === "Enter") {
    runSpatialSearch();
  }
});

runSpatialSearch();
