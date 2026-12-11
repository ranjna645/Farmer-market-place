/* The Farmer Marketplace - Leaflet.js Interactive Map Engine */

class MarketMapEngine {
  static initMap(containerId, markets = MOCK_DATA.markets) {
    const container = document.getElementById(containerId);
    if (!container || typeof L === 'undefined') return null;

    // Center near Karnataka / Bengaluru coordinates
    const map = L.map(containerId).setView([13.0000, 76.5000], 7);

    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      maxZoom: 19,
      attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors | 🌾 The Farmer Marketplace'
    }).addTo(map);

    const customIcon = L.divIcon({
      className: 'custom-leaflet-marker',
      html: `<div class="w-9 h-9 bg-emerald-800 text-amber-400 rounded-full flex items-center justify-center shadow-lg border-2 border-white text-base hover:scale-110 transition"><i class="fa-solid fa-store"></i></div>`,
      iconSize: [36, 36],
      iconAnchor: [18, 18]
    });

    markets.forEach(mkt => {
      const marker = L.marker([mkt.lat, mkt.lng], { icon: customIcon }).addTo(map);
      marker.bindPopup(`
        <div class="p-1 font-sans">
          <div class="text-xs font-bold text-emerald-800 uppercase tracking-wide mb-1">${mkt.city}, ${mkt.state}</div>
          <h4 class="font-extrabold text-base text-gray-900 leading-tight mb-2">${mkt.name}</h4>
          <div class="flex items-center gap-2 mb-3">
            <span class="agri-badge agri-badge-success">${mkt.status}</span>
            <span class="text-xs text-gray-600 font-semibold">${mkt.cropCount} Crops</span>
          </div>
          <p class="text-xs text-gray-600 mb-3">${mkt.description}</p>
          <div class="flex items-center justify-between pt-2 border-t border-gray-100">
            <div>
              <span class="text-[10px] text-gray-400 block font-medium uppercase">Avg Price</span>
              <span class="font-bold text-emerald-700 text-sm">${mkt.avgPrice}</span>
            </div>
            <a href="market-details.html?id=${mkt.id}" class="px-3 py-1.5 bg-emerald-800 text-white rounded-lg text-xs font-semibold hover:bg-emerald-700 transition">
              View Market <i class="fa-solid fa-arrow-right ml-1"></i>
            </a>
          </div>
        </div>
      `, { maxWidth: 280 });
    });

    return map;
  }
}
