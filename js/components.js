/* The Farmer Marketplace - Dynamic Components Renderer */

class ComponentRenderer {
  static getRole() {
    return localStorage.getItem('agri_user_role') || 'public';
  }

  static setRole(role) {
    localStorage.setItem('agri_user_role', role);
    showToast('Role Switched', `Active view updated to: ${role.toUpperCase()}`, 'info');
    setTimeout(() => {
      if (role === 'farmer') window.location.href = this.getPath('pages/farmer/dashboard.html');
      else if (role === 'buyer') window.location.href = this.getPath('pages/buyer/dashboard.html');
      else if (role === 'admin') window.location.href = this.getPath('pages/admin/dashboard.html');
      else window.location.href = this.getPath('index.html');
    }, 400);
  }

  static getPath(relativePath) {
    if (!relativePath) return '#';
    const inPages = window.location.pathname.includes('/pages/');
    const inSubfolder = (window.location.pathname.match(/\/pages\/(farmer|buyer|admin)\//) !== null);

    if (inSubfolder) {
      if (relativePath.startsWith('pages/')) {
        return '../' + relativePath.substring(6);
      }
      if (relativePath === 'index.html') return '../../index.html';
      return '../../' + relativePath;
    } else if (inPages) {
      if (relativePath.startsWith('pages/')) {
        return relativePath.substring(6);
      }
      if (relativePath === 'index.html') return '../index.html';
      return '../' + relativePath;
    }
    return relativePath;
  }

  static renderRoleDemoBar() {
    if (document.getElementById('top-phases-bar')) {
      return;
    }
    const path = window.location.pathname;
    const isPhase1 = path.includes('phase1-demo.html');
    const isPhase2 = path.includes('servlet-demo.html');
    const isPhase3 = path.includes('phase3-demo.html');
    const isPhase4 = path.includes('phase4-demo.html');

    const bar = document.createElement('header');
    bar.id = 'top-phases-bar';
    bar.className = 'bg-slate-950 text-white border-b-2 border-emerald-500 shadow-2xl sticky top-0 z-50';
    bar.innerHTML = `
      <div class="max-w-7xl mx-auto px-3 sm:px-6 py-2.5 flex flex-col md:flex-row md:items-center justify-between gap-3">
        <div class="flex items-center gap-2.5">
          <a href="${this.getPath('index.html')}" class="flex items-center gap-2 text-white hover:text-amber-300 transition">
            <div class="w-8 h-8 rounded-lg bg-emerald-600 flex items-center justify-center shadow">
              <i class="fa-solid fa-wheat-awn text-white text-base"></i>
            </div>
            <span class="font-extrabold text-sm sm:text-base tracking-tight text-white">THE FARMER MARKETPLACE</span>
          </a>
          <span class="text-slate-600 font-bold hidden sm:inline">|</span>
          <span class="text-[11px] font-black uppercase tracking-wider text-amber-300 bg-amber-400/15 px-2.5 py-1 rounded-lg border border-amber-400/40 flex items-center gap-1.5 shadow-sm">
            <i class="fa-solid fa-layer-group text-amber-400"></i> Course Phases:
          </span>
        </div>
        <div class="flex items-center gap-2 flex-wrap text-xs font-bold">
          <a href="${this.getPath('pages/phase1-demo.html')}" class="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-xl ${isPhase1 ? 'bg-emerald-500 ring-2 ring-emerald-300 text-white' : 'bg-emerald-600'} hover:bg-emerald-500 text-white shadow-md transition transform hover:-translate-y-0.5 border border-emerald-400" title="Phase 1: Basic Web Interface & Data Input (CLO1)">
            <i class="fa-solid fa-user-check"></i>
            <span class="bg-white/20 px-1.5 py-0.5 rounded text-[10px] font-black">PHASE 1</span>
            <span>Farmer Registration</span>
          </a>
          <a href="${this.getPath('pages/servlet-demo.html')}" class="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-xl ${isPhase2 ? 'bg-amber-400 ring-2 ring-amber-200 text-slate-950 font-black' : 'bg-amber-500'} hover:bg-amber-400 text-slate-950 shadow-md transition transform hover:-translate-y-0.5 border border-amber-300" title="Phase 2: Client-Server Data Flow & Servlets (CLO2)">
            <i class="fa-solid fa-bolt"></i>
            <span class="bg-black/15 px-1.5 py-0.5 rounded text-[10px] font-black">PHASE 2</span>
            <span>Servlets (GET/POST)</span>
          </a>
          <a href="${this.getPath('pages/phase3-demo.html')}" class="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-xl ${isPhase3 ? 'bg-sky-500 ring-2 ring-sky-200 text-white' : 'bg-sky-600'} hover:bg-sky-500 text-white shadow-md transition transform hover:-translate-y-0.5 border border-sky-400" title="Phase 3: Data Handling & State Management (CLO3)">
            <i class="fa-solid fa-memory"></i>
            <span class="bg-white/20 px-1.5 py-0.5 rounded text-[10px] font-black">PHASE 3</span>
            <span>State &amp; Sessions</span>
          </a>
          <a href="${this.getPath('pages/phase4-demo.html')}" class="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-xl ${isPhase4 ? 'bg-purple-500 ring-2 ring-purple-200 text-white' : 'bg-purple-600'} hover:bg-purple-500 text-white shadow-md transition transform hover:-translate-y-0.5 border border-purple-400" title="Phase 4: Data Processing & Final Integration (CLO3)">
            <i class="fa-solid fa-chart-line"></i>
            <span class="bg-white/20 px-1.5 py-0.5 rounded text-[10px] font-black">PHASE 4</span>
            <span>Data Analytics</span>
          </a>
        </div>
        <div class="hidden lg:flex items-center gap-2 text-xs font-mono text-emerald-400">
          <span class="w-2 h-2 rounded-full bg-emerald-400 animate-ping"></span>
          <span class="font-bold">Tomcat 8080 Live</span>
        </div>
      </div>
    `;
    document.body.prepend(bar);
  }

  static renderNavbar(containerId = 'app-navbar') {
    const el = document.getElementById(containerId);
    if (!el) return;

    const role = this.getRole();
    const path = window.location.pathname;
    const isPhase1 = path.includes('phase1-demo.html');
    const isPhase2 = path.includes('servlet-demo.html');
    const isPhase3 = path.includes('phase3-demo.html');
    const isPhase4 = path.includes('phase4-demo.html');
    const isHome = path.endsWith('index.html') || path.endsWith('/') || path === '';
    const isPrices = path.includes('prices.html');
    const isAbout = path.includes('about.html');

    const navLinks = `
      <a href="${this.getPath('index.html')}" class="hover:text-emerald-300 font-semibold transition ${isHome ? 'text-amber-300 font-bold' : ''}">Home</a>
      <a href="${this.getPath('pages/prices.html')}" class="hover:text-emerald-300 font-semibold transition ${isPrices ? 'text-amber-300 font-bold' : ''}">Market Prices</a>
      
      <a href="${this.getPath('pages/phase1-demo.html')}" class="phase-nav-tab ${isPhase1 ? 'active' : ''}" title="Phase 1: Farmer Personal Registration & Validation">
        <span class="phase-badge bg-emerald-700 text-emerald-100">Phase 1</span>
        <span>Farmer Reg</span>
      </a>

      <a href="${this.getPath('pages/servlet-demo.html')}" class="phase-nav-tab ${isPhase2 ? 'active' : ''}" title="Phase 2: Client-Server Data Flow (Servlets)">
        <span class="phase-badge bg-amber-600 text-slate-950 font-bold">Phase 2</span>
        <span>Servlets</span>
      </a>

      <a href="${this.getPath('pages/phase3-demo.html')}" class="phase-nav-tab ${isPhase3 ? 'active' : ''}" title="Phase 3: Data Handling & State Management">
        <span class="phase-badge bg-sky-600 text-slate-950 font-bold">Phase 3</span>
        <span>Sessions</span>
      </a>

      <a href="${this.getPath('pages/phase4-demo.html')}" class="phase-nav-tab ${isPhase4 ? 'active' : ''}" title="Phase 4: Data Processing & Final Integration">
        <span class="phase-badge bg-purple-600 text-white">Phase 4</span>
        <span>Analytics</span>
      </a>

      <a href="${this.getPath('pages/about.html')}" class="hover:text-emerald-300 font-semibold transition ${isAbout ? 'text-amber-300 font-bold' : ''}">About</a>
    `;

    const activeUser = typeof AuthManager !== 'undefined' ? AuthManager.getActiveUser() : null;
    let ctaSection = '';

    if (role === 'public' && !activeUser) {
      ctaSection = `
        <a href="${this.getPath('pages/login.html')}" class="text-white hover:text-amber-300 font-semibold text-sm transition">
          <i class="fa-solid fa-right-to-bracket mr-1"></i> Sign In
        </a>
        <a href="${this.getPath('pages/register.html')}" class="btn-agri-yellow text-sm py-2 px-4 shadow-sm">
          <i class="fa-solid fa-user-plus mr-1"></i> Register Account
        </a>
      `;
    } else {
      const userName = activeUser ? activeUser.fullname : (role.charAt(0).toUpperCase() + role.slice(1));
      const userProfileLink = this.getPath(`pages/${role}/profile.html`);

      ctaSection = `
        <div class="flex items-center gap-3">
          <a href="${userProfileLink}" class="flex items-center gap-2 bg-emerald-900/90 hover:bg-emerald-800 border border-emerald-700/80 rounded-full py-1 px-3 text-xs text-white transition">
            <span class="w-6 h-6 rounded-full bg-amber-400 text-emerald-950 font-bold flex items-center justify-center text-[10px]">
              ${userName.charAt(0)}
            </span>
            <span class="font-bold truncate max-w-[120px]">${userName}</span>
            <span class="text-[10px] bg-emerald-950 text-amber-300 px-1.5 py-0.5 rounded font-extrabold uppercase">${role}</span>
          </a>
          <button onclick="if(typeof AuthManager !== 'undefined'){ AuthManager.logout(); } else { ComponentRenderer.setRole('public'); }" class="text-xs text-red-300 hover:text-white font-semibold transition px-2 py-1 rounded hover:bg-red-900/40">
            <i class="fa-solid fa-power-off mr-1"></i> Logout
          </button>
        </div>
      `;
    }

    el.className = "bg-emerald-950 text-white sticky top-0 z-40 shadow-md border-b border-emerald-900";
    el.innerHTML = `
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div class="flex items-center justify-between h-16">
          <a href="${this.getPath('index.html')}" class="flex items-center gap-2.5 group">
            <div class="w-10 h-10 bg-gradient-to-tr from-emerald-600 to-amber-400 rounded-xl flex items-center justify-center shadow-lg group-hover:scale-105 transition">
              <i class="fa-solid fa-wheat-awn text-emerald-950 text-xl font-bold"></i>
            </div>
            <div>
              <span class="font-heading font-extrabold text-lg tracking-tight text-white block leading-none">MARKET PLACE</span>
              <span class="text-[10px] text-amber-400 tracking-widest font-semibold uppercase block mt-0.5">The Farmer Platform</span>
            </div>
          </a>

          <nav class="hidden lg:flex items-center gap-7 text-sm">
            ${navLinks}
          </nav>

          <div class="hidden lg:flex items-center gap-4">
            ${ctaSection}
          </div>

          <button id="mobile-menu-toggle" class="lg:hidden text-white hover:text-amber-400 text-2xl focus:outline-none">
            <i class="fa-solid fa-bars"></i>
          </button>
        </div>
      </div>

      <!-- Mobile Drawer -->
      <div id="mobile-drawer" class="hidden lg:hidden bg-emerald-900 border-t border-emerald-800 px-4 py-4 space-y-3">
        <div class="flex flex-col space-y-2 text-sm">
          ${navLinks}
        </div>
        <div class="pt-3 border-t border-emerald-800 flex items-center justify-between">
          ${ctaSection}
        </div>
      </div>
    `;

    const toggleBtn = document.getElementById('mobile-menu-toggle');
    const drawer = document.getElementById('mobile-drawer');
    if (toggleBtn && drawer) {
      toggleBtn.onclick = () => drawer.classList.toggle('hidden');
    }
  }

  static renderSidebar(containerId = 'app-sidebar', activePage = '') {
    const el = document.getElementById(containerId);
    if (!el) return;

    const role = this.getRole();
    let menuItems = [];

    if (role === 'farmer') {
      menuItems = [
        { label: 'Dashboard', icon: 'fa-gauge', link: 'pages/farmer/dashboard.html' },
        { label: 'Market Prices', icon: 'fa-chart-line', link: 'pages/prices.html' },
        { label: 'Compare Markets', icon: 'fa-scale-balanced', link: 'pages/farmer/compare-markets.html' },
        { label: 'My Crops', icon: 'fa-seedling', link: 'pages/farmer/my-crops.html' },
        { label: 'Add Crop Details', icon: 'fa-plus-circle', link: 'pages/farmer/add-crop-details.html' },
        { label: 'Sell Crop', icon: 'fa-wheat-awn', link: 'pages/farmer/sell-crop.html' },
        { label: 'Price Alerts', icon: 'fa-bell', link: 'pages/farmer/price-alerts.html' },
        { label: 'Price History', icon: 'fa-clock-rotate-left', link: 'pages/farmer/history.html' },
        { label: 'Profile', icon: 'fa-user', link: 'pages/farmer/profile.html' }
      ];
    } else if (role === 'buyer') {
      menuItems = [
        { label: 'Dashboard', icon: 'fa-gauge', link: 'pages/buyer/dashboard.html' },
        { label: 'Browse Crops', icon: 'fa-border-all', link: 'pages/buyer/browse-crops.html' },
        { label: 'Market Prices', icon: 'fa-chart-line', link: 'pages/prices.html' },
        { label: 'Compare Prices', icon: 'fa-code-compare', link: 'pages/buyer/compare-prices.html' },
        { label: 'My Requirements', icon: 'fa-clipboard-list', link: 'pages/buyer/requirements.html' },
        { label: 'Purchase History', icon: 'fa-box-archive', link: 'pages/buyer/purchase-history.html' },
        { label: 'Profile', icon: 'fa-user', link: 'pages/buyer/profile.html' }
      ];
    } else if (role === 'admin') {
      menuItems = [
        { label: 'Dashboard', icon: 'fa-gauge', link: 'pages/admin/dashboard.html' },
        { label: 'Manage Farmers', icon: 'fa-users', link: 'pages/admin/farmers.html' },
        { label: 'Manage Buyers', icon: 'fa-user-gear', link: 'pages/admin/buyers.html' },
        { label: 'Manage Crops', icon: 'fa-apple-whole', link: 'pages/admin/crops.html' },
        { label: 'Manage Markets', icon: 'fa-store', link: 'pages/admin/markets.html' },
        { label: 'Live Prices', icon: 'fa-indian-rupee-sign', link: 'pages/admin/prices.html' },
        { label: 'Price History', icon: 'fa-clock-rotate-left', link: 'pages/admin/price-history.html' },
        { label: 'Analytics', icon: 'fa-chart-pie', link: 'pages/admin/analytics.html' },
        { label: 'Reports', icon: 'fa-file-invoice', link: 'pages/admin/reports.html' },
        { label: 'ADBMS Transactions', icon: 'fa-database', link: 'pages/admin/transactions.html' },
        { label: 'ADBMS Queries', icon: 'fa-layer-group', link: 'pages/admin/system-analytics.html' },
        { label: 'Profile', icon: 'fa-gear', link: 'pages/admin/profile.html' }
      ];
    } else {
      menuItems = [
        { label: 'Home', icon: 'fa-house', link: 'index.html' },
        { label: 'Live Market Prices', icon: 'fa-chart-line', link: 'pages/prices.html' },
        { label: 'Farmer Portal', icon: 'fa-wheat-awn', link: 'pages/farmer/compare-markets.html' },
        { label: 'Buyer Marketplace', icon: 'fa-cart-shopping', link: 'pages/buyer/browse-crops.html' },
        { label: 'APMC Mandis', icon: 'fa-store', link: 'pages/markets.html' },
        { label: 'About Platform', icon: 'fa-circle-info', link: 'pages/about.html' }
      ];
    }

    el.className = "w-64 bg-white border-r border-emerald-900/10 min-h-screen p-4 flex flex-col justify-between hidden lg:flex shadow-sm";
    el.innerHTML = `
      <div>
        <div class="px-3 py-2 mb-4 bg-emerald-50 rounded-xl border border-emerald-100 flex items-center gap-3">
          <div class="w-9 h-9 bg-emerald-800 text-amber-400 rounded-lg flex items-center justify-center font-bold">
            <i class="fa-solid fa-user-check"></i>
          </div>
          <div>
            <span class="text-xs text-gray-500 font-semibold block uppercase">Logged in as</span>
            <span class="text-sm font-bold text-emerald-950 capitalize">${role} Portal</span>
          </div>
        </div>

        <nav class="space-y-1">
          ${menuItems.map(item => {
            const isCurrent = activePage === item.label || window.location.pathname.includes(item.link.split('/').pop());
            return `
              <a href="${this.getPath(item.link)}" class="flex items-center gap-3 px-3.5 py-2.5 rounded-xl font-medium text-sm transition ${isCurrent ? 'bg-emerald-800 text-white font-bold shadow-sm' : 'text-gray-600 hover:bg-emerald-50 hover:text-emerald-800'}">
                <i class="fa-solid ${item.icon} w-5 text-center text-emerald-600 ${isCurrent ? 'text-amber-300' : ''}"></i>
                <span>${item.label}</span>
              </a>
            `;
          }).join('')}
        </nav>

        <!-- Academic Lab Phases Section -->
        <div class="mt-6 pt-4 border-t border-emerald-900/10">
          <span class="text-[10px] font-extrabold uppercase tracking-widest text-gray-400 px-3 block mb-2">Academic Phases</span>
          <div class="space-y-1">
            <a href="${this.getPath('pages/servlet-demo.html')}" class="flex items-center gap-2.5 px-3 py-2 rounded-xl text-xs font-bold text-amber-700 hover:bg-amber-50 transition">
              <i class="fa-solid fa-bolt text-amber-500 w-4 text-center"></i> Phase 2 Servlets
            </a>
            <a href="${this.getPath('pages/phase3-demo.html')}" class="flex items-center gap-2.5 px-3 py-2 rounded-xl text-xs font-bold text-sky-700 hover:bg-sky-50 transition">
              <i class="fa-solid fa-memory text-sky-500 w-4 text-center"></i> Phase 3 State Store
            </a>
            <a href="${this.getPath('pages/phase4-demo.html')}" class="flex items-center gap-2.5 px-3 py-2 rounded-xl text-xs font-bold text-emerald-700 hover:bg-emerald-50 transition">
              <i class="fa-solid fa-chart-line text-emerald-500 w-4 text-center"></i> Phase 4 Analytics
            </a>
          </div>
        </div>
      </div>

      <div class="pt-4 border-t border-gray-100">
        <button onclick="ComponentRenderer.setRole('public')" class="w-full flex items-center justify-center gap-2 py-2 px-3 bg-red-50 text-red-600 rounded-xl text-xs font-bold hover:bg-red-100 transition">
          <i class="fa-solid fa-arrow-right-from-bracket"></i> Switch to Public Mode
        </button>
      </div>
    `;
  }

  static renderFooter(containerId = 'app-footer') {
    const el = document.getElementById(containerId);
    if (!el) return;

    el.className = "bg-emerald-950 text-emerald-100 pt-12 pb-8 border-t border-emerald-900 mt-16";
    el.innerHTML = `
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div class="grid grid-cols-1 md:grid-cols-5 gap-8 pb-10 border-b border-emerald-900">
          <div class="md:col-span-2">
            <div class="flex items-center gap-2.5 mb-4">
              <div class="w-9 h-9 bg-amber-400 text-emerald-950 rounded-xl flex items-center justify-center font-bold text-lg">
                🌾
              </div>
              <span class="font-heading font-extrabold text-xl text-white">MARKET PLACE</span>
            </div>
            <p class="text-xs text-emerald-300 leading-relaxed mb-4">
              Empowering farmers & buyers with transparent, real-time agricultural price intelligence across APMC markets.
            </p>
            <p class="text-xs text-amber-300 font-semibold">
              “Know the Market. Know Your Price. Make Better Decisions.”
            </p>
          </div>

          <div>
            <h4 class="font-bold text-white text-sm uppercase tracking-wider mb-3">Quick Links</h4>
            <ul class="space-y-2 text-xs">
              <li><a href="${this.getPath('index.html')}" class="hover:text-amber-300 transition">Home</a></li>
              <li><a href="${this.getPath('pages/prices.html')}" class="hover:text-amber-300 transition">Live Market Prices</a></li>
              <li><a href="${this.getPath('pages/markets.html')}" class="hover:text-amber-300 transition">Market Explorer Map</a></li>
              <li><a href="${this.getPath('pages/about.html')}" class="hover:text-amber-300 transition">About Platform</a></li>
            </ul>
          </div>

          <div>
            <h4 class="font-bold text-white text-sm uppercase tracking-wider mb-3">Platform Phases</h4>
            <ul class="space-y-2 text-xs">
              <li><a href="${this.getPath('pages/phase1-demo.html')}" class="hover:text-emerald-300 transition text-emerald-300 font-bold">Phase 1: Input & Validation</a></li>
              <li><a href="${this.getPath('pages/servlet-demo.html')}" class="hover:text-amber-300 transition text-amber-300 font-bold">Phase 2: Client-Server (GET/POST)</a></li>
              <li><a href="${this.getPath('pages/phase3-demo.html')}" class="hover:text-sky-300 transition text-sky-300 font-bold">Phase 3: State & Sessions</a></li>
              <li><a href="${this.getPath('pages/phase4-demo.html')}" class="hover:text-emerald-300 transition text-emerald-300 font-bold">Phase 4: Analytics Engine</a></li>
            </ul>
          </div>

          <div>
            <h4 class="font-bold text-white text-sm uppercase tracking-wider mb-3">Contact & APMC Hub</h4>
            <p class="text-xs text-emerald-300 mb-2">Central Market Intelligence Desk</p>
            <p class="text-xs text-emerald-200 mb-3"><i class="fa-solid fa-phone mr-1 text-amber-400"></i> Toll Free: 1800-425-AGRI</p>
            <div class="flex items-center gap-3 text-lg">
              <a href="#" class="w-8 h-8 bg-emerald-900 rounded-lg flex items-center justify-center hover:bg-amber-400 hover:text-emerald-950 transition"><i class="fa-brands fa-facebook-f"></i></a>
              <a href="#" class="w-8 h-8 bg-emerald-900 rounded-lg flex items-center justify-center hover:bg-amber-400 hover:text-emerald-950 transition"><i class="fa-brands fa-twitter"></i></a>
              <a href="#" class="w-8 h-8 bg-emerald-900 rounded-lg flex items-center justify-center hover:bg-amber-400 hover:text-emerald-950 transition"><i class="fa-brands fa-whatsapp"></i></a>
            </div>
          </div>
        </div>

        <div class="pt-6 flex flex-col sm:flex-row items-center justify-between text-xs text-emerald-400">
          <p>© 2026 THE FARMER MARKETPLACE. All Rights Reserved.</p>
          <div class="flex gap-4 mt-2 sm:mt-0">
            <span>Light Theme AgriTech Frontend</span>
            <span>|</span>
            <span>MSc Data Science ADBMS Project</span>
          </div>
        </div>
      </div>
    `;
  }

  static renderMobileBottomNav() {
    const role = this.getRole();
    const nav = document.createElement('nav');
    nav.className = 'mobile-bottom-nav';

    let homeLink = this.getPath('index.html');
    if (role === 'farmer') homeLink = this.getPath('pages/farmer/dashboard.html');
    else if (role === 'buyer') homeLink = this.getPath('pages/buyer/dashboard.html');
    else if (role === 'admin') homeLink = this.getPath('pages/admin/dashboard.html');

    nav.innerHTML = `
      <a href="${homeLink}" class="mobile-bottom-nav-item ${window.location.pathname.includes('dashboard') || window.location.pathname.endsWith('index.html') ? 'active' : ''}">
        <i class="fa-solid fa-house"></i>
        <span>Home</span>
      </a>
      <a href="${this.getPath('pages/prices.html')}" class="mobile-bottom-nav-item ${window.location.pathname.includes('prices') ? 'active' : ''}">
        <i class="fa-solid fa-chart-line"></i>
        <span>Prices</span>
      </a>
      <a href="${this.getPath('pages/markets.html')}" class="mobile-bottom-nav-item ${window.location.pathname.includes('markets') ? 'active' : ''}">
        <i class="fa-solid fa-map-location-dot"></i>
        <span>Markets</span>
      </a>
      <a href="${this.getPath('pages/farmer/price-alerts.html')}" class="mobile-bottom-nav-item ${window.location.pathname.includes('alerts') ? 'active' : ''}">
        <i class="fa-solid fa-bell"></i>
        <span>Alerts</span>
      </a>
    `;

    document.body.appendChild(nav);
  }

  static initAll() {
    this.renderRoleDemoBar();
    this.renderNavbar();
    this.renderSidebar();
    this.renderFooter();
    this.renderMobileBottomNav();
  }
}

document.addEventListener('DOMContentLoaded', () => {
  ComponentRenderer.initAll();
});
