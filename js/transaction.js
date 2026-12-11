/* The Farmer Marketplace - Order & Transaction Engine */

class TransactionEngine {
  static KEYS = {
    ORDERS: 'agri_orders_db',
    FARMER_LISTINGS: 'agri_farmer_listings_db'
  };

  static getStoredOrders() {
    try {
      const stored = localStorage.getItem(this.KEYS.ORDERS);
      return stored ? JSON.parse(stored) : [];
    } catch (e) {
      console.error('Error reading stored orders:', e);
      return [];
    }
  }

  static getOrders() {
    const customOrders = this.getStoredOrders();
    const initialHistory = (typeof MOCK_DATA !== 'undefined' && MOCK_DATA.purchaseHistory) ? MOCK_DATA.purchaseHistory : [];
    // Combine custom orders first, then mock orders avoiding duplicate IDs
    const combined = [...customOrders];
    initialHistory.forEach(ord => {
      if (!combined.some(o => o.id === ord.id)) {
        combined.push({
          id: ord.id,
          crop: ord.crop,
          market: ord.market,
          quantity: ord.quantity,
          price: ord.price,
          subtotal: ord.total,
          tax: '₹350',
          transport: '₹800',
          total: ord.total,
          date: ord.date,
          status: ord.status,
          buyerName: 'GreenCart Supermarkets',
          buyerPhone: '+91 80 6789 1234',
          deliveryAddress: 'Plot 42, Wholesale APMC Depot, Peenya, Bengaluru',
          paymentMethod: 'AgriEscrow Protection'
        });
      }
    });
    return combined;
  }

  static saveOrders(orders) {
    try {
      localStorage.setItem(this.KEYS.ORDERS, JSON.stringify(orders));
    } catch (e) {
      console.error('Error saving orders:', e);
    }
  }

  static createOrder({ cropId, cropName, market, quantity, unit, pricePerUnit, buyerName, buyerPhone, deliveryAddress, paymentMethod }) {
    const qty = parseFloat(quantity) || 1;
    const rate = parseFloat(pricePerUnit) || 10;
    const subtotal = Math.round(qty * rate);
    const tax = Math.round(subtotal * 0.015); // 1.5% APMC cess
    const transport = Math.round(subtotal > 20000 ? 1200 : 450); // Flat freight fee
    const grandTotal = subtotal + tax + transport;

    const newOrder = {
      id: `ORD-${Math.floor(1000 + Math.random() * 9000)}`,
      cropId: cropId || 'crop-1',
      crop: cropName,
      market: market || 'KR Market (Kalasipalyam)',
      quantity: `${qty.toLocaleString('en-IN')} ${unit || 'kg'}`,
      price: `₹${rate.toLocaleString('en-IN')}/${unit || 'kg'}`,
      rawSubtotal: subtotal,
      subtotal: `₹${subtotal.toLocaleString('en-IN')}`,
      tax: `₹${tax.toLocaleString('en-IN')}`,
      transport: `₹${transport.toLocaleString('en-IN')}`,
      total: `₹${grandTotal.toLocaleString('en-IN')}`,
      rawTotal: grandTotal,
      date: new Date().toISOString().split('T')[0],
      status: 'Confirmed',
      buyerName: buyerName || 'Verified Buyer',
      buyerPhone: buyerPhone || '+91 98765 43210',
      deliveryAddress: deliveryAddress || 'APMC Yard Gate #4, Central Hub',
      paymentMethod: paymentMethod || 'AgriEscrow Protection',
      timestamp: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
    };

    const stored = this.getStoredOrders();
    stored.unshift(newOrder);
    this.saveOrders(stored);

    return newOrder;
  }

  static updateOrderStatus(orderId, newStatus) {
    const stored = this.getStoredOrders();
    const orderIndex = stored.findIndex(o => o.id === orderId);
    if (orderIndex !== -1) {
      stored[orderIndex].status = newStatus;
      this.saveOrders(stored);
      return true;
    }
    return false;
  }

  // Farmer Listings Persistence
  static getStoredFarmerListings() {
    try {
      const stored = localStorage.getItem(this.KEYS.FARMER_LISTINGS);
      return stored ? JSON.parse(stored) : [];
    } catch (e) {
      console.error('Error reading farmer listings:', e);
      return [];
    }
  }

  static getFarmerListings() {
    const customListings = this.getStoredFarmerListings();
    const initialListings = (typeof MOCK_DATA !== 'undefined' && MOCK_DATA.farmerListings) ? MOCK_DATA.farmerListings : [];
    const combined = [...customListings];
    initialListings.forEach(lst => {
      if (!combined.some(l => l.id === lst.id)) {
        combined.push(lst);
      }
    });
    return combined;
  }

  static addFarmerListing(data) {
    const newListing = {
      id: `lst-${Math.floor(100 + Math.random() * 900)}`,
      crop: data.cropName,
      category: data.category || 'Vegetables',
      quantity: `${parseFloat(data.quantity).toLocaleString('en-IN')} ${data.unit || 'kg'}`,
      expectedPrice: `₹${parseFloat(data.price).toLocaleString('en-IN')}/${data.unit || 'kg'}`,
      rawPrice: parseFloat(data.price),
      market: data.market,
      harvestDate: data.harvestDate || new Date().toISOString().split('T')[0],
      description: data.description || 'Fresh harvest listing',
      status: 'Active',
      date: new Date().toISOString().split('T')[0]
    };

    const stored = this.getStoredFarmerListings();
    stored.unshift(newListing);
    try {
      localStorage.setItem(this.KEYS.FARMER_LISTINGS, JSON.stringify(stored));
    } catch (e) {
      console.error('Error saving farmer listing:', e);
    }

    // Also update dynamic crop list in MOCK_DATA if available
    if (typeof MOCK_DATA !== 'undefined' && MOCK_DATA.crops) {
      const cropImageMap = {
        'Vegetables': 'https://images.unsplash.com/photo-1592924357228-91a4daadcfea?auto=format&fit=crop&w=500&q=80',
        'Grains': 'https://images.unsplash.com/photo-1586201375761-83865001e31c?auto=format&fit=crop&w=500&q=80',
        'Fruits': 'https://images.unsplash.com/photo-1553279768-865429fa0078?auto=format&fit=crop&w=500&q=80',
        'Spices': 'https://images.unsplash.com/photo-1588252303782-cb80119abd6d?auto=format&fit=crop&w=500&q=80'
      };

      MOCK_DATA.crops.unshift({
        id: `crop-${Date.now()}`,
        name: data.cropName,
        category: data.category || 'Vegetables',
        price: parseFloat(data.price),
        unit: data.unit || 'kg',
        change: 5.0,
        trend: 'up',
        market: data.market,
        marketId: 'mkt-1',
        updated: 'Just now',
        image: cropImageMap[data.category] || cropImageMap['Vegetables'],
        quality: 'Grade A Farm Fresh',
        minPrice: Math.round(parseFloat(data.price) * 0.9),
        maxPrice: Math.round(parseFloat(data.price) * 1.1),
        avgPrice: parseFloat(data.price),
        availability: `High (${data.quantity} ${data.unit})`,
        description: data.description || 'Direct listing from verified regional farmer.'
      });
    }

    return newListing;
  }

  static updateFarmerListing(id, updatedData) {
    const stored = this.getStoredFarmerListings();
    const index = stored.findIndex(l => l.id === id);
    if (index !== -1) {
      stored[index] = { ...stored[index], ...updatedData };
      try {
        localStorage.setItem(this.KEYS.FARMER_LISTINGS, JSON.stringify(stored));
      } catch (e) {
        console.error('Error updating listing:', e);
      }
      return stored[index];
    }
    // Also check MOCK_DATA if in memory
    if (typeof MOCK_DATA !== 'undefined' && MOCK_DATA.farmerListings) {
      const mockLst = MOCK_DATA.farmerListings.find(l => l.id === id);
      if (mockLst) {
        Object.assign(mockLst, updatedData);
        return mockLst;
      }
    }
    return null;
  }

  static deleteFarmerListing(id) {
    const stored = this.getStoredFarmerListings();
    const filtered = stored.filter(l => l.id !== id);
    try {
      localStorage.setItem(this.KEYS.FARMER_LISTINGS, JSON.stringify(filtered));
    } catch (e) {
      console.error('Error deleting listing:', e);
    }
    if (typeof MOCK_DATA !== 'undefined' && MOCK_DATA.farmerListings) {
      const idx = MOCK_DATA.farmerListings.findIndex(l => l.id === id);
      if (idx !== -1) MOCK_DATA.farmerListings.splice(idx, 1);
    }
    return true;
  }
}

// Order Modal UI Handler
function openOrderModal(cropId) {
  const cropList = (typeof MOCK_DATA !== 'undefined' && MOCK_DATA.crops) ? MOCK_DATA.crops : [];
  const crop = cropList.find(c => c.id === cropId) || cropList[0] || {
    id: 'crop-1',
    name: 'Hybrid Tomato',
    category: 'Vegetables',
    price: 42,
    unit: 'kg',
    market: 'KR Market (Kalasipalyam)',
    image: 'https://images.unsplash.com/photo-1592924357228-91a4daadcfea?auto=format&fit=crop&w=500&q=80'
  };

  let modalEl = document.getElementById('order-modal-container');
  if (!modalEl) {
    modalEl = document.createElement('div');
    modalEl.id = 'order-modal-container';
    modalEl.className = 'modal-overlay';
    document.body.appendChild(modalEl);
  }

  const defaultQty = 100;
  const unitPrice = crop.price;
  const initialSubtotal = defaultQty * unitPrice;
  const initialTax = Math.round(initialSubtotal * 0.015);
  const initialFreight = initialSubtotal > 20000 ? 1200 : 450;
  const initialTotal = initialSubtotal + initialTax + initialFreight;

  modalEl.innerHTML = `
    <div class="modal-content max-w-2xl p-0 rounded-3xl overflow-hidden shadow-2xl bg-white border border-gray-100">
      
      <!-- Modal Header -->
      <div class="bg-emerald-950 text-white p-6 relative flex items-center justify-between">
        <div class="flex items-center gap-3">
          <div class="w-10 h-10 bg-amber-400 text-emerald-950 rounded-2xl flex items-center justify-center font-black text-xl shadow-lg">
            🛒
          </div>
          <div>
            <h3 class="text-xl font-extrabold tracking-tight">Direct Farm Procurement</h3>
            <p class="text-xs text-emerald-300">Secure APMC Mandi Order & AgriEscrow Payment</p>
          </div>
        </div>
        <button onclick="Modal.closeModal('order-modal-container')" class="w-9 h-9 rounded-full bg-emerald-900/80 hover:bg-emerald-800 text-emerald-200 flex items-center justify-center transition">
          <i class="fa-solid fa-xmark text-lg"></i>
        </button>
      </div>

      <!-- Modal Body -->
      <form id="active-order-form" class="p-6 space-y-6 max-h-[80vh] overflow-y-auto" onsubmit="handleOrderSubmission(event, '${crop.id}')">
        
        <!-- Crop Summary Card -->
        <div class="bg-emerald-50/70 border border-emerald-200/80 rounded-2xl p-4 flex items-center gap-4">
          <img src="${crop.image}" alt="${crop.name}" class="w-20 h-20 rounded-xl object-cover border border-emerald-600/30 shadow-sm" />
          <div class="flex-1">
            <div class="flex items-center justify-between">
              <h4 class="font-extrabold text-lg text-emerald-950">${crop.name}</h4>
              <span class="agri-badge bg-emerald-700 text-white font-bold">₹${crop.price}/${crop.unit}</span>
            </div>
            <p class="text-xs text-emerald-800 font-medium mt-1">
              <i class="fa-solid fa-store text-emerald-600 mr-1"></i> ${crop.market}
            </p>
            <div class="text-[11px] text-emerald-700 font-semibold mt-1">
              ✓ Quality Verified • ${crop.quality || 'Grade A Fresh Produce'}
            </div>
          </div>
        </div>

        <!-- Quantity & Calculation Selector -->
        <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <div>
            <label class="block text-xs font-bold text-gray-700 mb-1">Quantity Required *</label>
            <div class="flex items-center gap-2">
              <button type="button" onclick="adjustOrderQuantity(-20, ${unitPrice})" class="w-10 h-10 rounded-xl bg-gray-100 hover:bg-gray-200 text-gray-800 font-bold flex items-center justify-center transition text-lg">-</button>
              <input type="number" id="order-qty-input" value="${defaultQty}" min="1" required 
                oninput="updateOrderCalculations(${unitPrice})"
                class="w-full text-center bg-gray-50 border border-gray-200 rounded-xl py-2 font-extrabold text-gray-900 text-lg focus:outline-none focus:ring-2 focus:ring-emerald-600" />
              <button type="button" onclick="adjustOrderQuantity(20, ${unitPrice})" class="w-10 h-10 rounded-xl bg-gray-100 hover:bg-gray-200 text-gray-800 font-bold flex items-center justify-center transition text-lg">+</button>
            </div>
            <span class="text-[11px] text-gray-400 mt-1 block">Unit measure: ${crop.unit}</span>
          </div>

          <div>
            <label class="block text-xs font-bold text-gray-700 mb-1">Payment Method *</label>
            <select id="order-payment-method" class="w-full bg-gray-50 border border-gray-200 rounded-xl p-2.5 text-xs font-bold text-gray-800 focus:outline-none focus:ring-2 focus:ring-emerald-600">
              <option value="AgriEscrow Protection">🛡️ AgriEscrow (Locked until inspection)</option>
              <option value="UPI / Instant Transfer">📱 Instant UPI / NetBanking</option>
              <option value="Cash on APMC Delivery">💵 Cash on Mandi Delivery (COD)</option>
            </select>
            <span class="text-[11px] text-emerald-700 mt-1 block">✓ 100% Guaranteed Refund Protection</span>
          </div>
        </div>

        <!-- Buyer Information -->
        <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <div>
            <label class="block text-xs font-bold text-gray-700 mb-1">Buyer Business / Contact Name *</label>
            <input type="text" id="order-buyer-name" value="GreenCart Fresh Logistics" required class="w-full bg-gray-50 border border-gray-200 rounded-xl px-3 py-2 text-xs font-medium focus:outline-none focus:ring-2 focus:ring-emerald-600" />
          </div>
          <div>
            <label class="block text-xs font-bold text-gray-700 mb-1">Contact Phone Number *</label>
            <input type="tel" id="order-buyer-phone" value="+91 98450 77889" required class="w-full bg-gray-50 border border-gray-200 rounded-xl px-3 py-2 text-xs font-medium focus:outline-none focus:ring-2 focus:ring-emerald-600" />
          </div>
        </div>

        <div>
          <label class="block text-xs font-bold text-gray-700 mb-1">APMC Delivery Address / Cold Storage Location *</label>
          <textarea id="order-delivery-address" rows="2" required class="w-full bg-gray-50 border border-gray-200 rounded-xl p-3 text-xs font-medium focus:outline-none focus:ring-2 focus:ring-emerald-600">Warehouse #14, APMC Market Yard Complex, Kalasipalyam, Bengaluru - 560002</textarea>
        </div>

        <!-- Detailed Invoice Calculation Breakdown -->
        <div class="bg-gray-50 p-4 rounded-2xl border border-gray-200 space-y-2 text-xs">
          <div class="flex justify-between text-gray-600 font-medium">
            <span>Crop Base Price (${defaultQty} ${crop.unit} × ₹${unitPrice})</span>
            <span id="calc-subtotal" class="font-bold text-gray-900">₹${initialSubtotal.toLocaleString('en-IN')}</span>
          </div>
          <div class="flex justify-between text-gray-600 font-medium">
            <span>Mandatory APMC Yard Cess & Tax (1.5%)</span>
            <span id="calc-tax" class="font-bold text-gray-900">₹${initialTax.toLocaleString('en-IN')}</span>
          </div>
          <div class="flex justify-between text-gray-600 font-medium">
            <span>Regional APMC Cold-Chain Freight & Handling</span>
            <span id="calc-freight" class="font-bold text-gray-900">₹${initialFreight.toLocaleString('en-IN')}</span>
          </div>
          <div class="pt-2 border-t border-gray-200 flex justify-between items-center text-emerald-950 font-extrabold text-base">
            <span>Total Payable Amount</span>
            <span id="calc-grand-total" class="text-xl text-emerald-900">₹${initialTotal.toLocaleString('en-IN')}</span>
          </div>
        </div>

        <!-- Submit Button -->
        <div class="flex items-center justify-end gap-3 pt-2">
          <button type="button" onclick="Modal.closeModal('order-modal-container')" class="px-5 py-3 rounded-xl border border-gray-300 font-bold text-xs text-gray-700 hover:bg-gray-50">
            Cancel
          </button>
          <button type="submit" id="btn-submit-order" class="btn-agri-yellow text-xs py-3 px-8 shadow-lg flex items-center gap-2">
            <i class="fa-solid fa-lock"></i> Place Secure Order & Pay
          </button>
        </div>

      </form>
    </div>
  `;

  Modal.openModal('order-modal-container');
}

function adjustOrderQuantity(delta, unitPrice) {
  const qtyInput = document.getElementById('order-qty-input');
  if (!qtyInput) return;
  let current = parseFloat(qtyInput.value) || 0;
  current = Math.max(1, current + delta);
  qtyInput.value = current;
  updateOrderCalculations(unitPrice);
}

function updateOrderCalculations(unitPrice) {
  const qtyInput = document.getElementById('order-qty-input');
  if (!qtyInput) return;
  const qty = parseFloat(qtyInput.value) || 0;
  const subtotal = Math.round(qty * unitPrice);
  const tax = Math.round(subtotal * 0.015);
  const freight = subtotal > 20000 ? 1200 : 450;
  const total = subtotal + tax + freight;

  const subEl = document.getElementById('calc-subtotal');
  const taxEl = document.getElementById('calc-tax');
  const freightEl = document.getElementById('calc-freight');
  const totalEl = document.getElementById('calc-grand-total');

  if (subEl) subEl.innerText = `₹${subtotal.toLocaleString('en-IN')}`;
  if (taxEl) taxEl.innerText = `₹${tax.toLocaleString('en-IN')}`;
  if (freightEl) freightEl.innerText = `₹${freight.toLocaleString('en-IN')}`;
  if (totalEl) totalEl.innerText = `₹${total.toLocaleString('en-IN')}`;
}

function handleOrderSubmission(event, cropId) {
  event.preventDefault();
  const cropList = (typeof MOCK_DATA !== 'undefined' && MOCK_DATA.crops) ? MOCK_DATA.crops : [];
  const crop = cropList.find(c => c.id === cropId) || cropList[0];

  const qty = document.getElementById('order-qty-input').value;
  const paymentMethod = document.getElementById('order-payment-method').value;
  const buyerName = document.getElementById('order-buyer-name').value;
  const buyerPhone = document.getElementById('order-buyer-phone').value;
  const deliveryAddress = document.getElementById('order-delivery-address').value;

  const submitBtn = document.getElementById('btn-submit-order');
  if (submitBtn) {
    submitBtn.disabled = true;
    submitBtn.innerHTML = `<i class="fa-solid fa-spinner animate-spin"></i> Processing Escrow...`;
  }

  setTimeout(() => {
    const order = TransactionEngine.createOrder({
      cropId: crop.id,
      cropName: crop.name,
      market: crop.market,
      quantity: qty,
      unit: crop.unit,
      pricePerUnit: crop.price,
      buyerName,
      buyerPhone,
      deliveryAddress,
      paymentMethod
    });

    Modal.closeModal('order-modal-container');
    showToast('Order Confirmed! 🎉', `Order ${order.id} placed successfully for ${order.quantity} of ${crop.name}.`, 'success');

    // Open Invoice Modal
    setTimeout(() => {
      openInvoiceModal(order.id);
    }, 600);
  }, 1200);
}

// Invoice Modal Viewer
function openInvoiceModal(orderId) {
  const orders = TransactionEngine.getOrders();
  const order = orders.find(o => o.id === orderId) || orders[0];
  if (!order) return;

  let modalEl = document.getElementById('invoice-modal-container');
  if (!modalEl) {
    modalEl = document.createElement('div');
    modalEl.id = 'invoice-modal-container';
    modalEl.className = 'modal-overlay';
    document.body.appendChild(modalEl);
  }

  modalEl.innerHTML = `
    <div class="modal-content max-w-2xl p-0 rounded-3xl overflow-hidden shadow-2xl bg-white border border-gray-100">
      <div class="bg-gradient-to-r from-emerald-900 to-emerald-950 text-white p-6 relative flex items-center justify-between">
        <div>
          <span class="agri-badge bg-amber-400 text-emerald-950 font-black text-xs uppercase mb-1 inline-block">OFFICIAL APMC RECEIPT</span>
          <h3 class="text-2xl font-black">Transaction Invoice</h3>
          <p class="text-xs text-emerald-200">Order Ref: ${order.id} • Date: ${order.date}</p>
        </div>
        <button onclick="Modal.closeModal('invoice-modal-container')" class="w-9 h-9 rounded-full bg-emerald-800 hover:bg-emerald-700 text-white flex items-center justify-center transition">
          <i class="fa-solid fa-xmark text-lg"></i>
        </button>
      </div>

      <div class="p-6 space-y-6 max-h-[80vh] overflow-y-auto">
        <!-- Status Banner -->
        <div class="bg-emerald-50 border border-emerald-200 rounded-2xl p-4 flex items-center justify-between">
          <div class="flex items-center gap-3">
            <div class="w-10 h-10 bg-emerald-600 text-white rounded-full flex items-center justify-center font-bold text-xl">✓</div>
            <div>
              <h4 class="font-extrabold text-emerald-950 text-sm">Payment Escrow Locked</h4>
              <p class="text-xs text-emerald-700">Funds reserved safely in Escrow Account</p>
            </div>
          </div>
          <span class="agri-badge agri-badge-success text-xs font-bold">${order.status}</span>
        </div>

        <!-- Grid Info -->
        <div class="grid grid-cols-2 gap-4 text-xs bg-gray-50 p-4 rounded-2xl border border-gray-200">
          <div>
            <span class="text-gray-400 font-bold uppercase block text-[10px]">Buyer Details</span>
            <div class="font-extrabold text-gray-900 mt-0.5">${order.buyerName}</div>
            <div class="text-gray-600">${order.buyerPhone}</div>
            <div class="text-gray-500 mt-1">${order.deliveryAddress}</div>
          </div>
          <div>
            <span class="text-gray-400 font-bold uppercase block text-[10px]">Seller APMC Yard</span>
            <div class="font-extrabold text-gray-900 mt-0.5">${order.market}</div>
            <div class="text-gray-600">APMC Reg # KA-BLR-8840</div>
            <div class="text-emerald-700 font-bold mt-1">Payment Method: ${order.paymentMethod}</div>
          </div>
        </div>

        <!-- Item Table -->
        <div class="border border-gray-200 rounded-2xl overflow-hidden">
          <table class="w-full text-xs text-left">
            <thead class="bg-gray-100 font-bold text-gray-700 uppercase">
              <tr>
                <th class="p-3">Commodity Description</th>
                <th class="p-3">Quantity</th>
                <th class="p-3">Rate</th>
                <th class="p-3 text-right">Amount</th>
              </tr>
            </thead>
            <tbody class="divide-y divide-gray-100 font-medium">
              <tr>
                <td class="p-3 font-extrabold text-gray-900">${order.crop}</td>
                <td class="p-3">${order.quantity}</td>
                <td class="p-3">${order.price}</td>
                <td class="p-3 text-right font-extrabold text-gray-900">${order.subtotal}</td>
              </tr>
              <tr class="bg-gray-50/50">
                <td colspan="3" class="p-2.5 text-gray-500">APMC Mandi Cess & Taxes (1.5%)</td>
                <td class="p-2.5 text-right font-semibold text-gray-700">${order.tax}</td>
              </tr>
              <tr class="bg-gray-50/50">
                <td colspan="3" class="p-2.5 text-gray-500">Regional APMC Freight & Logistics</td>
                <td class="p-2.5 text-right font-semibold text-gray-700">${order.transport}</td>
              </tr>
              <tr class="bg-emerald-50 text-emerald-950 font-black text-sm">
                <td colspan="3" class="p-3">Total Payable Bill</td>
                <td class="p-3 text-right text-emerald-900 text-base">${order.total}</td>
              </tr>
            </tbody>
          </table>
        </div>

        <!-- Action Footer -->
        <div class="flex items-center justify-between pt-2">
          <a href="pages/buyer/purchase-history.html" onclick="Modal.closeModal('invoice-modal-container')" class="text-xs text-emerald-800 font-bold hover:underline">
            <i class="fa-solid fa-list-check mr-1"></i> View All Orders
          </a>
          <div class="flex gap-2">
            <button onclick="window.print()" class="btn-agri-secondary text-xs py-2.5 px-4">
              <i class="fa-solid fa-print"></i> Print Invoice
            </button>
            <button onclick="Modal.closeModal('invoice-modal-container')" class="btn-agri-primary text-xs py-2.5 px-5">
              Done
            </button>
          </div>
        </div>
      </div>
    </div>
  `;

  Modal.openModal('invoice-modal-container');
}

// Farmer Add Crop Modal Handler
function openAddCropModal(onSuccess) {
  let modalEl = document.getElementById('farmer-add-crop-modal');
  if (!modalEl) {
    modalEl = document.createElement('div');
    modalEl.id = 'farmer-add-crop-modal';
    modalEl.className = 'modal-overlay';
    document.body.appendChild(modalEl);
  }

  modalEl.innerHTML = `
    <div class="modal-content max-w-2xl p-0 rounded-3xl overflow-hidden shadow-2xl bg-white border border-gray-100">
      <div class="bg-gradient-to-r from-emerald-900 to-emerald-950 text-white p-6 relative flex items-center justify-between">
        <div class="flex items-center gap-3">
          <div class="w-10 h-10 bg-amber-400 text-emerald-950 rounded-2xl flex items-center justify-center font-black text-xl">🌾</div>
          <div>
            <h3 class="text-xl font-extrabold">List New Crop Harvest</h3>
            <p class="text-xs text-emerald-200">Publish commodity to regional APMC mandis & wholesale buyers</p>
          </div>
        </div>
        <button onclick="Modal.closeModal('farmer-add-crop-modal')" class="w-9 h-9 rounded-full bg-emerald-900/80 hover:bg-emerald-800 text-emerald-200 flex items-center justify-center transition">
          <i class="fa-solid fa-xmark text-lg"></i>
        </button>
      </div>

      <form id="inline-add-crop-form" class="p-6 space-y-4 max-h-[80vh] overflow-y-auto" onsubmit="handleInlineAddCropSubmit(event, ${onSuccess ? 'true' : 'false'})">
        <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <div>
            <label class="block text-xs font-bold text-gray-700 mb-1">Crop Name *</label>
            <input type="text" id="add-crop-name" placeholder="e.g. Hybrid Tomato, Nasik Red Onion" required class="w-full bg-gray-50 border border-gray-200 rounded-xl p-2.5 text-xs font-semibold focus:outline-none focus:ring-2 focus:ring-emerald-600" />
          </div>
          <div>
            <label class="block text-xs font-bold text-gray-700 mb-1">Category *</label>
            <select id="add-crop-cat" required class="w-full bg-gray-50 border border-gray-200 rounded-xl p-2.5 text-xs font-semibold focus:outline-none focus:ring-2 focus:ring-emerald-600">
              <option value="Vegetables">Vegetables</option>
              <option value="Grains">Grains</option>
              <option value="Fruits">Fruits</option>
              <option value="Spices">Spices</option>
              <option value="Pulses">Pulses</option>
              <option value="Oilseeds">Oilseeds</option>
            </select>
          </div>
        </div>

        <div class="grid grid-cols-3 gap-3">
          <div>
            <label class="block text-xs font-bold text-gray-700 mb-1">Quantity *</label>
            <input type="number" id="add-crop-qty" placeholder="500" min="1" required class="w-full bg-gray-50 border border-gray-200 rounded-xl p-2.5 text-xs font-semibold focus:outline-none focus:ring-2 focus:ring-emerald-600" />
          </div>
          <div>
            <label class="block text-xs font-bold text-gray-700 mb-1">Unit *</label>
            <select id="add-crop-unit" class="w-full bg-gray-50 border border-gray-200 rounded-xl p-2.5 text-xs font-semibold focus:outline-none">
              <option value="kg">Kilograms (kg)</option>
              <option value="quintal">Quintals (100 kg)</option>
              <option value="ton">Metric Tons</option>
              <option value="bag">Bags</option>
            </select>
          </div>
          <div>
            <label class="block text-xs font-bold text-gray-700 mb-1">Price (₹/unit) *</label>
            <input type="number" id="add-crop-price" placeholder="44" min="1" required class="w-full bg-gray-50 border border-gray-200 rounded-xl p-2.5 text-xs font-semibold focus:outline-none focus:ring-2 focus:ring-emerald-600" />
          </div>
        </div>

        <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <div>
            <label class="block text-xs font-bold text-gray-700 mb-1">Preferred APMC Mandi *</label>
            <select id="add-crop-market" class="w-full bg-gray-50 border border-gray-200 rounded-xl p-2.5 text-xs font-semibold focus:outline-none">
              <option value="KR Market (Kalasipalyam)">KR Market (Bengaluru)</option>
              <option value="Yeshwanthpur APMC Yard">Yeshwanthpur APMC</option>
              <option value="Bandipalya APMC Market">Bandipalya (Mysuru)</option>
              <option value="Hassan APMC Yard">Hassan APMC Yard</option>
              <option value="Hubballi APMC Market">Hubballi APMC</option>
              <option value="Tumakuru Grain Market">Tumakuru Market</option>
            </select>
          </div>
          <div>
            <label class="block text-xs font-bold text-gray-700 mb-1">Harvest Date *</label>
            <input type="date" id="add-crop-date" value="${new Date().toISOString().split('T')[0]}" required class="w-full bg-gray-50 border border-gray-200 rounded-xl p-2.5 text-xs font-semibold focus:outline-none" />
          </div>
        </div>

        <div>
          <label class="block text-xs font-bold text-gray-700 mb-1">Grade & Description</label>
          <textarea id="add-crop-desc" rows="2" placeholder="Grade A Farm Fresh, organic harvest, firm quality ready for transport..." class="w-full bg-gray-50 border border-gray-200 rounded-xl p-2.5 text-xs font-medium focus:outline-none"></textarea>
        </div>

        <div class="flex items-center justify-end gap-3 pt-3 border-t border-gray-100">
          <button type="button" onclick="Modal.closeModal('farmer-add-crop-modal')" class="px-5 py-2.5 rounded-xl border border-gray-300 font-semibold text-gray-700 text-xs hover:bg-gray-50">
            Cancel
          </button>
          <button type="submit" class="btn-agri-primary text-xs py-2.5 px-6 shadow-md">
            Publish Harvest Listing
          </button>
        </div>
      </form>
    </div>
  `;

  Modal.openModal('farmer-add-crop-modal');
}

function handleInlineAddCropSubmit(e, hasCallback) {
  e.preventDefault();
  const cropName = document.getElementById('add-crop-name').value;
  const category = document.getElementById('add-crop-cat').value;
  const quantity = document.getElementById('add-crop-qty').value;
  const unit = document.getElementById('add-crop-unit').value;
  const price = document.getElementById('add-crop-price').value;
  const market = document.getElementById('add-crop-market').value;
  const harvestDate = document.getElementById('add-crop-date').value;
  const description = document.getElementById('add-crop-desc').value;

  TransactionEngine.addFarmerListing({
    cropName,
    category,
    quantity,
    unit,
    price,
    market,
    harvestDate,
    description
  });

  Modal.closeModal('farmer-add-crop-modal');
  showToast('Crop Published! 🌱', `Harvest listing for ${cropName} (${quantity} ${unit}) is now live.`, 'success');

  if (hasCallback && typeof renderMyCrops === 'function') {
    renderMyCrops();
  }
}

// Farmer Edit Crop Modal Handler
function openEditCropModal(listingId, onSaveCallback) {
  const listings = TransactionEngine.getFarmerListings();
  const listing = listings.find(l => l.id === listingId);
  if (!listing) return;

  const rawQty = parseFloat(listing.quantity) || 100;
  const rawPrice = listing.rawPrice || parseFloat(listing.expectedPrice.replace(/[^0-9.]/g, '')) || 40;

  let modalEl = document.getElementById('farmer-edit-crop-modal');
  if (!modalEl) {
    modalEl = document.createElement('div');
    modalEl.id = 'farmer-edit-crop-modal';
    modalEl.className = 'modal-overlay';
    document.body.appendChild(modalEl);
  }

  modalEl.innerHTML = `
    <div class="modal-content max-w-lg p-0 rounded-3xl overflow-hidden shadow-2xl bg-white border border-gray-100">
      <div class="bg-gradient-to-r from-emerald-900 to-emerald-950 text-white p-5 relative flex items-center justify-between">
        <div>
          <h3 class="text-lg font-black">Edit Listing: ${listing.crop}</h3>
          <p class="text-xs text-emerald-200">Listing ID: ${listing.id}</p>
        </div>
        <button onclick="Modal.closeModal('farmer-edit-crop-modal')" class="w-8 h-8 rounded-full bg-emerald-800 text-white flex items-center justify-center">
          <i class="fa-solid fa-xmark text-sm"></i>
        </button>
      </div>

      <form id="edit-crop-form" class="p-6 space-y-4" onsubmit="handleEditCropSubmit(event, '${listing.id}')">
        <div>
          <label class="block text-xs font-bold text-gray-700 mb-1">Expected Price (₹/unit)</label>
          <input type="number" id="edit-crop-price" value="${rawPrice}" required class="w-full bg-gray-50 border border-gray-200 rounded-xl p-2.5 text-sm font-bold text-gray-900 focus:outline-none focus:ring-2 focus:ring-emerald-600" />
        </div>

        <div class="grid grid-cols-2 gap-3">
          <div>
            <label class="block text-xs font-bold text-gray-700 mb-1">Quantity Available</label>
            <input type="number" id="edit-crop-qty" value="${rawQty}" required class="w-full bg-gray-50 border border-gray-200 rounded-xl p-2.5 text-xs font-semibold focus:outline-none" />
          </div>
          <div>
            <label class="block text-xs font-bold text-gray-700 mb-1">Status</label>
            <select id="edit-crop-status" class="w-full bg-gray-50 border border-gray-200 rounded-xl p-2.5 text-xs font-bold text-gray-800 focus:outline-none">
              <option value="Active" ${listing.status === 'Active' ? 'selected' : ''}>Active (Live)</option>
              <option value="Pending" ${listing.status === 'Pending' ? 'selected' : ''}>Pending Bids</option>
              <option value="Sold" ${listing.status === 'Sold' ? 'selected' : ''}>Sold Out</option>
            </select>
          </div>
        </div>

        <div>
          <label class="block text-xs font-bold text-gray-700 mb-1">Preferred APMC Yard</label>
          <input type="text" id="edit-crop-market" value="${listing.market}" required class="w-full bg-gray-50 border border-gray-200 rounded-xl p-2.5 text-xs font-medium focus:outline-none" />
        </div>

        <div class="flex items-center justify-end gap-3 pt-3 border-t border-gray-100">
          <button type="button" onclick="Modal.closeModal('farmer-edit-crop-modal')" class="px-4 py-2 rounded-xl border border-gray-300 text-xs font-semibold">Cancel</button>
          <button type="submit" class="btn-agri-primary text-xs py-2 px-5 shadow">Save Changes</button>
        </div>
      </form>
    </div>
  `;

  Modal.openModal('farmer-edit-crop-modal');
}

function handleEditCropSubmit(e, id) {
  e.preventDefault();
  const price = document.getElementById('edit-crop-price').value;
  const qty = document.getElementById('edit-crop-qty').value;
  const status = document.getElementById('edit-crop-status').value;
  const market = document.getElementById('edit-crop-market').value;

  TransactionEngine.updateFarmerListing(id, {
    expectedPrice: `₹${parseFloat(price).toLocaleString('en-IN')}/kg`,
    rawPrice: parseFloat(price),
    quantity: `${parseFloat(qty).toLocaleString('en-IN')} kg`,
    status,
    market
  });

  Modal.closeModal('farmer-edit-crop-modal');
  showToast('Listing Updated! ✏️', `Listing ${id} changes saved successfully.`, 'success');

  if (typeof renderMyCrops === 'function') {
    renderMyCrops();
  }
}

// Farmer Crop Detailed Inspector Modal
function openFarmerCropDetailsModal(listingId) {
  const listings = TransactionEngine.getFarmerListings();
  const listing = listings.find(l => l.id === listingId) || listings[0];
  if (!listing) return;

  const rawQty = parseFloat(listing.quantity) || 500;
  const rawRate = listing.rawPrice || parseFloat(listing.expectedPrice.replace(/[^0-9.]/g, '')) || 40;
  const estimatedRevenue = Math.round(rawQty * rawRate);

  let modalEl = document.getElementById('farmer-crop-inspect-modal');
  if (!modalEl) {
    modalEl = document.createElement('div');
    modalEl.id = 'farmer-crop-inspect-modal';
    modalEl.className = 'modal-overlay';
    document.body.appendChild(modalEl);
  }

  modalEl.innerHTML = `
    <div class="modal-content max-w-xl p-0 rounded-3xl overflow-hidden shadow-2xl bg-white border border-gray-100">
      <div class="bg-gradient-to-r from-emerald-950 to-emerald-900 text-white p-6 relative flex items-center justify-between">
        <div>
          <span class="agri-badge bg-amber-400 text-emerald-950 font-black text-xs uppercase mb-1 inline-block">HARVEST COMMODITY RECORD</span>
          <h3 class="text-2xl font-black">${listing.crop}</h3>
          <p class="text-xs text-emerald-300">Listing Ref: ${listing.id} • Target APMC: ${listing.market}</p>
        </div>
        <button onclick="Modal.closeModal('farmer-crop-inspect-modal')" class="w-9 h-9 rounded-full bg-emerald-800 text-white flex items-center justify-center">
          <i class="fa-solid fa-xmark text-lg"></i>
        </button>
      </div>

      <div class="p-6 space-y-5">
        <!-- Yield Revenue Card -->
        <div class="bg-emerald-50 border border-emerald-200 p-4 rounded-2xl flex items-center justify-between">
          <div>
            <span class="text-xs text-emerald-800 font-bold uppercase tracking-wider block">Estimated Total Harvest Yield</span>
            <div class="text-2xl font-extrabold text-emerald-950 mt-1">₹${estimatedRevenue.toLocaleString('en-IN')}</div>
            <span class="text-[11px] text-emerald-700">Calculated based on ${listing.quantity} @ ${listing.expectedPrice}</span>
          </div>
          <span class="agri-badge ${listing.status === 'Active' ? 'agri-badge-success' : 'agri-badge-warning'} font-bold">${listing.status}</span>
        </div>

        <!-- Details Grid -->
        <div class="grid grid-cols-2 gap-3 text-xs bg-gray-50 p-4 rounded-2xl border border-gray-200">
          <div>
            <span class="text-gray-400 font-bold uppercase text-[10px]">Harvest / Availability</span>
            <div class="font-extrabold text-gray-900 mt-0.5">${listing.harvestDate || 'Ready Now'}</div>
          </div>
          <div>
            <span class="text-gray-400 font-bold uppercase text-[10px]">Quality Grade</span>
            <div class="font-extrabold text-emerald-900 mt-0.5">Grade A Organic</div>
          </div>
          <div>
            <span class="text-gray-400 font-bold uppercase text-[10px]">Listed Date</span>
            <div class="font-semibold text-gray-700 mt-0.5">${listing.date || '2026-08-12'}</div>
          </div>
          <div>
            <span class="text-gray-400 font-bold uppercase text-[10px]">Active APMC Mandi</span>
            <div class="font-semibold text-gray-800 mt-0.5">${listing.market}</div>
          </div>
        </div>

        <div class="p-3.5 bg-amber-50 rounded-xl border border-amber-200 text-xs">
          <span class="font-bold text-amber-900 block mb-1">💡 Smart APMC Selling Advice</span>
          <p class="text-amber-800 text-[11px] leading-relaxed">
            Market rates for <strong>${listing.crop}</strong> in ${listing.market} are trending up +5.2% today. Sellers in this yard report fast inventory turnover with direct Escrow payments.
          </p>
        </div>

        <!-- Actions -->
        <div class="flex items-center justify-end gap-2 pt-2 border-t border-gray-100">
          <button onclick="openEditCropModal('${listing.id}')" class="btn-agri-secondary text-xs py-2 px-4 flex items-center gap-1">
            <i class="fa-solid fa-pen-to-square"></i> Edit Details
          </button>
          <button onclick="Modal.closeModal('farmer-crop-inspect-modal'); renderMyCrops();" class="btn-agri-primary text-xs py-2 px-5">
            Done
          </button>
        </div>
      </div>
    </div>
  `;

  Modal.openModal('farmer-crop-inspect-modal');
}
