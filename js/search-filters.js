/* The Farmer Marketplace - Search, Filter, & Sorting Engine */

class SearchFilterEngine {
  constructor(data = MOCK_DATA.crops) {
    this.originalData = [...data];
    this.filteredData = [...data];
    this.currentView = 'grid'; // 'grid' or 'table'
    this.currentPage = 1;
    this.itemsPerPage = 8;
  }

  filter({ query = '', category = '', market = '', minPrice = 0, maxPrice = Infinity, sortBy = 'latest' }) {
    this.filteredData = this.originalData.filter(item => {
      const matchQuery = !query || 
        item.name.toLowerCase().includes(query.toLowerCase()) || 
        item.category.toLowerCase().includes(query.toLowerCase()) ||
        item.market.toLowerCase().includes(query.toLowerCase());

      const matchCategory = !category || item.category === category;
      const matchMarket = !market || item.marketId === market || item.market.includes(market);
      const matchPrice = item.price >= minPrice && item.price <= maxPrice;

      return matchQuery && matchCategory && matchMarket && matchPrice;
    });

    // Sorting
    if (sortBy === 'price-low') {
      this.filteredData.sort((a, b) => a.price - b.price);
    } else if (sortBy === 'price-high') {
      this.filteredData.sort((a, b) => b.price - a.price);
    } else if (sortBy === 'name-az') {
      this.filteredData.sort((a, b) => a.name.localeCompare(b.name));
    } else if (sortBy === 'name-za') {
      this.filteredData.sort((a, b) => b.name.localeCompare(a.name));
    }

    this.currentPage = 1;
    return this.getPaginatedResults();
  }

  getPaginatedResults() {
    const start = (this.currentPage - 1) * this.itemsPerPage;
    const end = start + this.itemsPerPage;
    return {
      items: this.filteredData.slice(start, end),
      total: this.filteredData.length,
      totalPages: Math.ceil(this.filteredData.length / this.itemsPerPage),
      currentPage: this.currentPage
    };
  }

  renderCropCard(crop) {
    const trendIcon = crop.trend === 'up' 
      ? '<i class="fa-solid fa-arrow-trend-up text-emerald-600"></i>' 
      : (crop.trend === 'down' ? '<i class="fa-solid fa-arrow-trend-down text-red-500"></i>' : '<i class="fa-solid fa-minus text-gray-400"></i>');
    
    const badgeClass = crop.trend === 'up' ? 'agri-badge-success' : (crop.trend === 'down' ? 'agri-badge-danger' : 'agri-badge-warning');

    return `
      <div class="agri-card p-4 flex flex-col justify-between group">
        <div>
          <div class="relative rounded-xl overflow-hidden mb-3 h-40 bg-gray-100">
            <img src="${crop.image}" alt="${crop.name}" class="w-full h-full object-cover group-hover:scale-105 transition duration-500" loading="lazy" />
            <span class="absolute top-2.5 left-2.5 ${badgeClass} text-[11px] font-bold shadow-sm">
              ${trendIcon} ${crop.change > 0 ? '+' : ''}${crop.change}%
            </span>
            <span class="absolute bottom-2.5 right-2.5 bg-emerald-950/80 backdrop-blur-md text-white text-xs px-2.5 py-1 rounded-md font-medium">
              ${crop.category}
            </span>
          </div>

          <div class="flex items-start justify-between gap-2 mb-1">
            <h3 class="font-bold text-base text-gray-900 leading-tight group-hover:text-emerald-800 transition">${crop.name}</h3>
            <span class="text-xs text-gray-400 whitespace-nowrap"><i class="fa-regular fa-clock mr-1"></i>${crop.updated}</span>
          </div>

          <p class="text-xs text-gray-500 font-medium mb-3 flex items-center gap-1">
            <i class="fa-solid fa-store text-emerald-600"></i> ${crop.market}
          </p>
        </div>

        <div class="pt-3 border-t border-gray-100 flex items-center justify-between gap-2">
          <div>
            <span class="text-[10px] text-gray-400 uppercase font-bold tracking-wider block">Live Price</span>
            <div class="text-xl font-extrabold text-emerald-900">₹${crop.price}<span class="text-xs font-semibold text-gray-500">/${crop.unit}</span></div>
          </div>
          <div class="flex items-center gap-1.5">
            <a href="crop-details.html?id=${crop.id}" class="btn-agri-secondary text-xs px-2.5 py-2">
              Details
            </a>
            <button onclick="openOrderModal('${crop.id}')" class="btn-agri-yellow text-xs px-3 py-2 flex items-center gap-1 shadow-sm">
              <i class="fa-solid fa-cart-shopping"></i> Buy
            </button>
          </div>
        </div>
      </div>
    `;
  }

  renderCropTableRow(crop) {
    const trendIcon = crop.trend === 'up' ? 'fa-arrow-trend-up text-emerald-600' : (crop.trend === 'down' ? 'fa-arrow-trend-down text-red-500' : 'fa-minus text-gray-400');
    return `
      <tr>
        <td class="font-bold text-gray-900 flex items-center gap-3">
          <img src="${crop.image}" class="w-10 h-10 rounded-lg object-cover" />
          <div>
            <div class="font-extrabold text-emerald-950">${crop.name}</div>
            <div class="text-xs text-gray-400">${crop.quality || 'Grade A'}</div>
          </div>
        </td>
        <td><span class="agri-badge bg-gray-100 text-gray-700">${crop.category}</span></td>
        <td class="text-gray-700 font-medium">${crop.market}</td>
        <td class="font-extrabold text-emerald-900 text-base">₹${crop.price}/${crop.unit}</td>
        <td>
          <span class="font-semibold text-xs ${crop.change >= 0 ? 'text-emerald-700' : 'text-red-600'}">
            <i class="fa-solid ${trendIcon} mr-1"></i> ${crop.change > 0 ? '+' : ''}${crop.change}%
          </span>
        </td>
        <td class="text-xs text-gray-500">${crop.updated}</td>
        <td>
          <div class="flex items-center gap-1.5">
            <a href="crop-details.html?id=${crop.id}" class="btn-agri-secondary text-xs px-2.5 py-1.5">
              Details
            </a>
            <button onclick="openOrderModal('${crop.id}')" class="btn-agri-yellow text-xs px-2.5 py-1.5 flex items-center gap-1">
              <i class="fa-solid fa-cart-shopping"></i> Buy
            </button>
          </div>
        </td>
      </tr>
    `;
  }
}
