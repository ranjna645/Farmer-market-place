/* The Farmer Marketplace - Interactive Price & Revenue Calculator */

class PriceCalculator {
  static calculate(cropId, quantity, selectedMarketId = null) {
    const crop = MOCK_DATA.crops.find(c => c.id === cropId || c.name.toLowerCase() === String(cropId).toLowerCase());
    if (!crop) return null;

    const qty = parseFloat(quantity) || 0;
    const currentPrice = crop.price;
    const currentMarket = crop.market;
    const baseRevenue = currentPrice * qty;

    // Calculate simulated alternative market prices for comparison
    const highestPriceMarket = MOCK_DATA.crops
      .filter(c => c.name.toLowerCase().includes(crop.name.split(' ')[0].toLowerCase()))
      .reduce((max, item) => item.price > max.price ? item : max, crop);

    const bestPrice = highestPriceMarket ? highestPriceMarket.price + 3 : currentPrice + 3;
    const maxPotentialRevenue = bestPrice * qty;
    const potentialExtraEarnings = Math.max(0, maxPotentialRevenue - baseRevenue);

    return {
      cropName: crop.name,
      quantity: qty,
      unit: crop.unit,
      currentPrice: currentPrice,
      currentMarket: currentMarket,
      baseRevenue: baseRevenue,
      recommendedMarket: highestPriceMarket ? highestPriceMarket.market : 'KR Market (Kalasipalyam)',
      bestPrice: bestPrice,
      maxPotentialRevenue: maxPotentialRevenue,
      potentialExtraEarnings: potentialExtraEarnings
    };
  }

  static renderCalculatorWidget(containerId) {
    const container = document.getElementById(containerId);
    if (!container) return;

    container.innerHTML = `
      <div class="bg-gradient-to-br from-emerald-900 to-emerald-800 text-white rounded-2xl p-6 shadow-xl border border-emerald-700/50 relative overflow-hidden">
        <div class="absolute -right-10 -bottom-10 opacity-10 text-9xl text-white pointer-events-none">
          <i class="fa-solid fa-calculator"></i>
        </div>
        
        <div class="flex items-center gap-3 mb-4">
          <div class="w-10 h-10 bg-emerald-700/80 rounded-xl flex items-center justify-center text-amber-400 font-bold text-lg">
            <i class="fa-solid fa-wheat-awn"></i>
          </div>
          <div>
            <h3 class="text-xl font-bold text-white leading-tight">Farmer Price & Revenue Calculator</h3>
            <p class="text-xs text-emerald-200">Estimate earnings & compare market yield live</p>
          </div>
        </div>

        <div class="grid grid-cols-1 md:grid-cols-3 gap-4 mb-6">
          <div>
            <label class="block text-xs font-semibold text-emerald-200 mb-1">Select Crop</label>
            <select id="calc-crop-select" class="w-full bg-emerald-950/80 border border-emerald-600/60 rounded-xl px-3 py-2 text-sm text-white focus:outline-none focus:ring-2 focus:ring-amber-400">
              ${MOCK_DATA.crops.map(c => `<option value="${c.id}">${c.name} (₹${c.price}/${c.unit})</option>`).join('')}
            </select>
          </div>

          <div>
            <label class="block text-xs font-semibold text-emerald-200 mb-1">Total Quantity (kg)</label>
            <input type="number" id="calc-qty-input" value="500" min="1" class="w-full bg-emerald-950/80 border border-emerald-600/60 rounded-xl px-3 py-2 text-sm text-white focus:outline-none focus:ring-2 focus:ring-amber-400" />
          </div>

          <div class="flex items-end">
            <button id="calc-submit-btn" class="w-full btn-agri-yellow text-sm py-2.5">
              <i class="fa-solid fa-chart-line"></i> Calculate Revenue
            </button>
          </div>
        </div>

        <div id="calc-result-box" class="bg-emerald-950/90 rounded-xl p-5 border border-emerald-700/60">
          <!-- Dynamic Result Filled via JS -->
        </div>
      </div>
    `;

    const cropSelect = document.getElementById('calc-crop-select');
    const qtyInput = document.getElementById('calc-qty-input');
    const btn = document.getElementById('calc-submit-btn');

    const updateResults = () => {
      const cropId = cropSelect.value;
      const qty = qtyInput.value;
      const res = PriceCalculator.calculate(cropId, qty);
      if (!res) return;

      document.getElementById('calc-result-box').innerHTML = `
        <div class="grid grid-cols-1 md:grid-cols-3 gap-4 text-center md:text-left">
          <div class="border-b md:border-b-0 md:border-r border-emerald-800/80 pb-3 md:pb-0 md:pr-4">
            <span class="text-xs text-emerald-300 font-medium">Estimated Revenue</span>
            <div class="text-2xl font-extrabold text-white mt-1">₹${res.baseRevenue.toLocaleString('en-IN')}</div>
            <span class="text-xs text-emerald-400">At current market price (₹${res.currentPrice}/${res.unit})</span>
          </div>

          <div class="border-b md:border-b-0 md:border-r border-emerald-800/80 pb-3 md:pb-0 md:pr-4">
            <span class="text-xs text-amber-300 font-medium">🏆 Recommended Market</span>
            <div class="text-base font-bold text-amber-300 mt-1">${res.recommendedMarket}</div>
            <span class="text-xs text-emerald-400">Best price: ₹${res.bestPrice}/${res.unit}</span>
          </div>

          <div>
            <span class="text-xs text-emerald-200 font-medium">Potential Extra Revenue</span>
            <div class="text-2xl font-extrabold text-amber-400 mt-1">+₹${res.potentialExtraEarnings.toLocaleString('en-IN')}</div>
            <span class="text-xs text-amber-200">By choosing recommended market</span>
          </div>
        </div>
      `;
    };

    btn.addEventListener('click', updateResults);
    cropSelect.addEventListener('change', updateResults);
    qtyInput.addEventListener('input', updateResults);

    // Initial run
    updateResults();
  }
}
