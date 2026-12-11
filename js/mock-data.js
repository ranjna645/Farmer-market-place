/* The Farmer Marketplace - Mock Data Architecture */

const MOCK_DATA = {
  // Categories
  categories: [
    { id: 'cat-veg', name: 'Vegetables', icon: 'fa-carrot', count: 48 },
    { id: 'cat-fruit', name: 'Fruits', icon: 'fa-apple-whole', count: 32 },
    { id: 'cat-grain', name: 'Grains', icon: 'fa-wheat-awn', count: 24 },
    { id: 'cat-pulse', name: 'Pulses', icon: 'fa-bowl-rice', count: 18 },
    { id: 'cat-spice', name: 'Spices', icon: 'fa-pepper-hot', count: 15 },
    { id: 'cat-oil', name: 'Oilseeds', icon: 'fa-droplet', count: 12 }
  ],

  // Markets
  markets: [
    {
      id: 'mkt-1',
      name: 'KR Market (Kalasipalyam)',
      city: 'Bengaluru',
      state: 'Karnataka',
      lat: 12.9634,
      lng: 77.5785,
      status: 'Active',
      cropCount: 64,
      avgPrice: '₹38.50/kg',
      image: 'https://images.unsplash.com/photo-1542838132-92c53300491e?auto=format&fit=crop&w=600&q=80',
      description: 'Major central wholesale agricultural market in heart of Bengaluru.',
      phone: '+91 80 2670 1122'
    },
    {
      id: 'mkt-2',
      name: 'Yeshwanthpur APMC Yard',
      city: 'Bengaluru',
      state: 'Karnataka',
      lat: 13.0238,
      lng: 77.5503,
      status: 'Active',
      cropCount: 78,
      avgPrice: '₹36.20/kg',
      image: 'https://images.unsplash.com/photo-1488459716781-31db52582fe9?auto=format&fit=crop&w=600&q=80',
      description: 'Largest regulated market yard for grains, pulses, and onions.',
      phone: '+91 80 2337 4455'
    },
    {
      id: 'mkt-3',
      name: 'Bandipalya APMC Market',
      city: 'Mysuru',
      state: 'Karnataka',
      lat: 12.2852,
      lng: 76.6698,
      status: 'Active',
      cropCount: 52,
      avgPrice: '₹34.80/kg',
      image: 'https://images.unsplash.com/photo-1610348725531-843dff563e2c?auto=format&fit=crop&w=600&q=80',
      description: 'Key distribution hub for Southern Karnataka produce.',
      phone: '+91 821 248 9900'
    },
    {
      id: 'mkt-4',
      name: 'Hassan APMC Yard',
      city: 'Hassan',
      state: 'Karnataka',
      lat: 13.0048,
      lng: 76.1028,
      status: 'Active',
      cropCount: 45,
      avgPrice: '₹33.50/kg',
      image: 'https://images.unsplash.com/photo-1595855759920-86582396756a?auto=format&fit=crop&w=600&q=80',
      description: 'Specialized market for potato, coconut and commercial crops.',
      phone: '+91 8172 268 111'
    },
    {
      id: 'mkt-5',
      name: 'Tumakuru Grain Market',
      city: 'Tumakuru',
      state: 'Karnataka',
      lat: 13.3392,
      lng: 77.1015,
      status: 'Active',
      cropCount: 40,
      avgPrice: '₹35.00/kg',
      image: 'https://images.unsplash.com/photo-1509358271058-acd02cc93898?auto=format&fit=crop&w=600&q=80',
      description: 'Major procurement hub for oilseeds, ragi and millets.',
      phone: '+91 816 227 3344'
    },
    {
      id: 'mkt-6',
      name: 'Hubballi APMC Market',
      city: 'Hubballi',
      state: 'Karnataka',
      lat: 15.3647,
      lng: 75.1240,
      status: 'Active',
      cropCount: 58,
      avgPrice: '₹37.10/kg',
      image: 'https://images.unsplash.com/photo-1578916171728-46686eac8d58?auto=format&fit=crop&w=600&q=80',
      description: 'North Karnataka central trading depot for chilli and cotton.',
      phone: '+91 836 235 6677'
    }
  ],

  // Crops
  crops: [
    {
      id: 'crop-1',
      name: 'Hybrid Tomato',
      category: 'Vegetables',
      price: 42,
      unit: 'kg',
      change: 8.2,
      trend: 'up',
      market: 'KR Market (Kalasipalyam)',
      marketId: 'mkt-1',
      updated: '2 min ago',
      image: 'https://images.unsplash.com/photo-1592924357228-91a4daadcfea?auto=format&fit=crop&w=500&q=80',
      quality: 'Grade A',
      minPrice: 38,
      maxPrice: 46,
      avgPrice: 41.5,
      availability: 'High (450 Quintals)',
      description: 'Fresh red firm hybrid tomatoes ideal for bulk retail and culinary use.'
    },
    {
      id: 'crop-2',
      name: 'Red Onion (Nasik)',
      category: 'Vegetables',
      price: 28,
      unit: 'kg',
      change: -3.2,
      trend: 'down',
      market: 'Yeshwanthpur APMC Yard',
      marketId: 'mkt-2',
      updated: '5 min ago',
      image: 'https://images.unsplash.com/photo-1618512496248-a07fe83aa8cf?auto=format&fit=crop&w=500&q=80',
      quality: 'Grade A',
      minPrice: 24,
      maxPrice: 31,
      avgPrice: 27.8,
      availability: 'High (800 Quintals)',
      description: 'Pungent, dry, medium-sized red onions sourced directly from cooperative farms.'
    },
    {
      id: 'crop-3',
      name: 'Kufri Potato',
      category: 'Vegetables',
      price: 24,
      unit: 'kg',
      change: 4.5,
      trend: 'up',
      market: 'Hassan APMC Yard',
      marketId: 'mkt-4',
      updated: '12 min ago',
      image: 'https://images.unsplash.com/photo-1518977676601-b53f82aba655?auto=format&fit=crop&w=500&q=80',
      quality: 'Grade A',
      minPrice: 21,
      maxPrice: 26,
      avgPrice: 23.5,
      availability: 'Medium (300 Quintals)',
      description: 'Smooth skin, disease-resistant table potatoes from Hassan highland farms.'
    },
    {
      id: 'crop-4',
      name: 'Sona Masoori Rice',
      category: 'Grains',
      price: 54,
      unit: 'kg',
      change: 0.8,
      trend: 'up',
      market: 'Yeshwanthpur APMC Yard',
      marketId: 'mkt-2',
      updated: '18 min ago',
      image: 'https://images.unsplash.com/photo-1586201375761-83865001e31c?auto=format&fit=crop&w=500&q=80',
      quality: 'Premium Aged 1 Year',
      minPrice: 50,
      maxPrice: 58,
      avgPrice: 53.8,
      availability: 'High (1200 Bags)',
      description: 'Aromatic, lightweight medium-grain rice preferred for daily home cooking.'
    },
    {
      id: 'crop-5',
      name: 'Sharbati Wheat',
      category: 'Grains',
      price: 36,
      unit: 'kg',
      change: 0.0,
      trend: 'stable',
      market: 'Tumakuru Grain Market',
      marketId: 'mkt-5',
      updated: '25 min ago',
      image: 'https://images.unsplash.com/photo-1574323347407-f5e1ad6d020b?auto=format&fit=crop&w=500&q=80',
      quality: 'Grade A Golden',
      minPrice: 34,
      maxPrice: 38,
      avgPrice: 36.0,
      availability: 'Medium (600 Bags)',
      description: 'Golden shiny wheat grains producing soft, fluffy rotis and chapatis.'
    },
    {
      id: 'crop-6',
      name: 'Yellow Maize',
      category: 'Grains',
      price: 22,
      unit: 'kg',
      change: 2.1,
      trend: 'up',
      market: 'Bandipalya APMC Market',
      marketId: 'mkt-3',
      updated: '30 min ago',
      image: 'https://images.unsplash.com/photo-1551754655-cd27e38d2076?auto=format&fit=crop&w=500&q=80',
      quality: 'Feed & Starch Grade',
      minPrice: 20,
      maxPrice: 24,
      avgPrice: 21.9,
      availability: 'High (950 Quintals)',
      description: 'Cleaned yellow corn grains with low moisture content for feed mills.'
    },
    {
      id: 'crop-7',
      name: 'Ooty Carrot',
      category: 'Vegetables',
      price: 52,
      unit: 'kg',
      change: -4.1,
      trend: 'down',
      market: 'KR Market (Kalasipalyam)',
      marketId: 'mkt-1',
      updated: '35 min ago',
      image: 'https://images.unsplash.com/photo-1598170845058-12ef4a45753b?auto=format&fit=crop&w=500&q=80',
      quality: 'Grade A Crunchy',
      minPrice: 46,
      maxPrice: 56,
      avgPrice: 51.0,
      availability: 'Medium (220 Bags)',
      description: 'Sweet, vibrant orange carrots harvested from Nilgiri hill farms.'
    },
    {
      id: 'crop-8',
      name: 'Green Cabbage',
      category: 'Vegetables',
      price: 18,
      unit: 'kg',
      change: 5.6,
      trend: 'up',
      market: 'Bandipalya APMC Market',
      marketId: 'mkt-3',
      updated: '42 min ago',
      image: 'https://images.unsplash.com/photo-1594282486552-05b4d80fbb9f?auto=format&fit=crop&w=500&q=80',
      quality: 'Grade A Firm',
      minPrice: 15,
      maxPrice: 20,
      avgPrice: 17.5,
      availability: 'High (400 Quintals)',
      description: 'Compact green cabbage heads with high crunch factor.'
    },
    {
      id: 'crop-9',
      name: 'Byadgi Red Chilli',
      category: 'Spices',
      price: 210,
      unit: 'kg',
      change: 12.4,
      trend: 'up',
      market: 'Hubballi APMC Market',
      marketId: 'mkt-6',
      updated: '1 hour ago',
      image: 'https://images.unsplash.com/photo-1588252303782-cb80119abd6d?auto=format&fit=crop&w=500&q=80',
      quality: 'Deep Red GI Tag',
      minPrice: 190,
      maxPrice: 230,
      avgPrice: 205.0,
      availability: 'Low (150 Quintals)',
      description: 'Famous wrinkled deep-red chillies with mild pungency and rich color.'
    },
    {
      id: 'crop-10',
      name: 'Robusta Banana',
      category: 'Fruits',
      price: 26,
      unit: 'kg',
      change: -1.5,
      trend: 'down',
      market: 'KR Market (Kalasipalyam)',
      marketId: 'mkt-1',
      updated: '1 hour ago',
      image: 'https://images.unsplash.com/photo-1571771894821-ce9b6c11b08e?auto=format&fit=crop&w=500&q=80',
      quality: 'Unripe Harvest',
      minPrice: 22,
      maxPrice: 28,
      avgPrice: 25.5,
      availability: 'High (600 Crates)',
      description: 'Large, clean green Robusta bananas ready for ripening chambers.'
    },
    {
      id: 'crop-11',
      name: 'Alphonso Mango',
      category: 'Fruits',
      price: 180,
      unit: 'kg',
      change: 15.2,
      trend: 'up',
      market: 'Yeshwanthpur APMC Yard',
      marketId: 'mkt-2',
      updated: '2 hours ago',
      image: 'https://images.unsplash.com/photo-1553279768-865429fa0078?auto=format&fit=crop&w=500&q=80',
      quality: 'Export Grade',
      minPrice: 160,
      maxPrice: 210,
      avgPrice: 178.0,
      availability: 'Low (80 Boxes)',
      description: 'King of mangoes with rich saffron aroma and non-fibrous pulp.'
    },
    {
      id: 'crop-12',
      name: 'Toor Dal (Pigeon Pea)',
      category: 'Pulses',
      price: 135,
      unit: 'kg',
      change: 1.2,
      trend: 'up',
      market: 'Tumakuru Grain Market',
      marketId: 'mkt-5',
      updated: '2 hours ago',
      image: 'https://images.unsplash.com/photo-1546069901-ba9599a7e63c?auto=format&fit=crop&w=500&q=80',
      quality: 'Polished Unadulterated',
      minPrice: 128,
      maxPrice: 142,
      avgPrice: 134.5,
      availability: 'Medium (500 Bags)',
      description: 'Cleaned yellow pigeon pea split pulse free from husk.'
    }
  ],

  // Farmer My Crops
  farmerListings: [
    {
      id: 'lst-101',
      crop: 'Hybrid Tomato',
      quantity: '500 kg',
      expectedPrice: '₹44/kg',
      market: 'KR Market (Kalasipalyam)',
      status: 'Active',
      date: '2026-08-12',
      harvestDate: '2026-08-14'
    },
    {
      id: 'lst-102',
      crop: 'Red Onion (Nasik)',
      quantity: '1,200 kg',
      expectedPrice: '₹30/kg',
      market: 'Yeshwanthpur APMC Yard',
      status: 'Sold',
      date: '2026-08-08',
      harvestDate: '2026-08-07'
    },
    {
      id: 'lst-103',
      crop: 'Green Cabbage',
      quantity: '800 kg',
      expectedPrice: '₹19/kg',
      market: 'Bandipalya APMC Market',
      status: 'Pending',
      date: '2026-08-11',
      harvestDate: '2026-08-15'
    }
  ],

  // Farmer Price Alerts
  priceAlerts: [
    {
      id: 'alt-1',
      crop: 'Hybrid Tomato',
      targetPrice: '₹45/kg',
      currentPrice: '₹42/kg',
      condition: 'Price reaches or exceeds',
      market: 'KR Market (Kalasipalyam)',
      enabled: true,
      status: 'Waiting'
    },
    {
      id: 'alt-2',
      crop: 'Red Onion (Nasik)',
      targetPrice: '₹32/kg',
      currentPrice: '₹28/kg',
      condition: 'Price reaches or exceeds',
      market: 'Yeshwanthpur APMC Yard',
      enabled: true,
      status: 'Waiting'
    },
    {
      id: 'alt-3',
      crop: 'Byadgi Red Chilli',
      targetPrice: '₹200/kg',
      currentPrice: '₹210/kg',
      condition: 'Price exceeds',
      market: 'Hubballi APMC Market',
      enabled: true,
      status: 'Triggered 🔥'
    }
  ],

  // Buyer Requirements
  buyerRequirements: [
    {
      id: 'req-1',
      crop: 'Hybrid Tomato',
      quantity: '2,000 kg',
      maxPrice: '₹40/kg',
      market: 'KR Market (Kalasipalyam)',
      date: '2026-08-10',
      status: 'Open'
    },
    {
      id: 'req-2',
      crop: 'Sona Masoori Rice',
      quantity: '5,000 kg',
      maxPrice: '₹52/kg',
      market: 'Yeshwanthpur APMC Yard',
      date: '2026-08-05',
      status: 'Fulfilled'
    }
  ],

  // Buyer Purchase History
  purchaseHistory: [
    {
      id: 'ord-8801',
      crop: 'Sona Masoori Rice',
      market: 'Yeshwanthpur APMC Yard',
      quantity: '1,500 kg',
      price: '₹53/kg',
      total: '₹79,500',
      date: '2026-08-09',
      status: 'Completed'
    },
    {
      id: 'ord-8802',
      crop: 'Kufri Potato',
      market: 'Hassan APMC Yard',
      quantity: '800 kg',
      price: '₹23.50/kg',
      total: '₹18,800',
      date: '2026-08-02',
      status: 'Completed'
    }
  ],

  // Admin Registered Farmers
  farmers: [
    { id: 'FMR-1001', name: 'Ramesh Gowda', phone: '+91 98450 11223', location: 'Mandya, KA', mainCrop: 'Sugarcane & Tomato', status: 'Active', date: '2026-01-15' },
    { id: 'FMR-1002', name: 'Basavaraj Patil', phone: '+91 97412 55667', location: 'Haveri, KA', mainCrop: 'Byadgi Chilli', status: 'Active', date: '2026-02-10' },
    { id: 'FMR-1003', name: 'Siddappa Kuruba', phone: '+91 99801 88990', location: 'Tumakuru, KA', mainCrop: 'Groundnut & Ragi', status: 'Active', date: '2026-03-22' },
    { id: 'FMR-1004', name: 'Venkatesh Naidu', phone: '+91 96321 44112', location: 'Kolar, KA', mainCrop: 'Tomato & Mango', status: 'Inactive', date: '2026-04-05' }
  ],

  // Admin Registered Buyers
  buyers: [
    { id: 'BYR-3001', name: 'Bangalore Fresh Foods Pvt Ltd', business: 'Wholesale Distributor', phone: '+91 80 4112 9900', location: 'Bengaluru, KA', status: 'Active', date: '2026-01-20' },
    { id: 'BYR-3002', name: 'AgriCorp Processing Ltd', business: 'Food Processor', phone: '+91 821 250 8877', location: 'Mysuru, KA', status: 'Active', date: '2026-02-18' },
    { id: 'BYR-3003', name: 'GreenCart Supermarkets', business: 'Retail Chain', phone: '+91 80 6789 1234', location: 'Bengaluru, KA', status: 'Active', date: '2026-03-30' }
  ],

  // ADBMS Query Demonstrations Mock Output
  adbmsQueries: {
    join: [
      { cropName: 'Hybrid Tomato', marketName: 'KR Market', price: '₹42/kg', updatedBy: 'APMC Inspector #12', timestamp: '11:20 AM' },
      { cropName: 'Red Onion', marketName: 'Yeshwanthpur APMC', price: '₹28/kg', updatedBy: 'APMC Inspector #04', timestamp: '11:15 AM' },
      { cropName: 'Kufri Potato', marketName: 'Hassan APMC', price: '₹24/kg', updatedBy: 'APMC Inspector #08', timestamp: '11:08 AM' }
    ],
    aggregate: [
      { category: 'Vegetables', totalCrops: 4, avgPrice: '₹34.00/kg', maxPrice: '₹52/kg', minPrice: '₹18/kg' },
      { category: 'Grains', totalCrops: 3, avgPrice: '₹37.33/kg', maxPrice: '₹54/kg', minPrice: '₹22/kg' },
      { category: 'Spices', totalCrops: 1, avgPrice: '₹210.00/kg', maxPrice: '₹210/kg', minPrice: '₹210/kg' }
    ],
    subquery: [
      { cropName: 'Hybrid Tomato', market: 'KR Market', price: '₹42/kg', diffFromAvg: '+₹4.50' },
      { cropName: 'Byadgi Red Chilli', market: 'Hubballi APMC', price: '₹210/kg', diffFromAvg: '+₹32.00' }
    ],
    view: [
      { viewName: 'vw_LiveHighValueCrops', rows: 8, status: 'Materialized / Fast Cache' },
      { viewName: 'vw_MarketWiseDailyAvg', rows: 6, status: 'Standard SQL View' }
    ],
    procedure: [
      { procedureName: 'sp_UpdatePriceAndNotifyAlerts', params: 'P_CropID=1, P_NewPrice=42', executionTime: '14 ms', result: '3 Alerts Triggered' }
    ]
  }
};

// State Store
let currentUserRole = localStorage.getItem('agri_user_role') || 'public';
