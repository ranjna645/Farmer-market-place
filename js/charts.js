/* The Farmer Marketplace - Chart.js Engine */

class ChartEngine {
  static renderPriceTrendChart(canvasId, days = 7) {
    const ctx = document.getElementById(canvasId);
    if (!ctx) return null;

    let labels = ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Today'];
    let tomatoData = [36, 38, 37, 40, 39, 41, 42];
    let onionData = [32, 31, 30, 29, 28, 29, 28];
    let potatoData = [21, 22, 22, 23, 23, 24, 24];

    if (days === 30) {
      labels = ['Week 1', 'Week 2', 'Week 3', 'Week 4'];
      tomatoData = [32, 36, 39, 42];
      onionData = [35, 32, 30, 28];
      potatoData = [19, 21, 22, 24];
    } else if (days === 90) {
      labels = ['May', 'Jun', 'Jul', 'Aug'];
      tomatoData = [28, 34, 38, 42];
      onionData = [40, 35, 30, 28];
      potatoData = [18, 20, 22, 24];
    }

    return new Chart(ctx, {
      type: 'line',
      data: {
        labels: labels,
        datasets: [
          {
            label: 'Hybrid Tomato (₹/kg)',
            data: tomatoData,
            borderColor: '#2E7D32',
            backgroundColor: 'rgba(46, 125, 50, 0.1)',
            borderWidth: 3,
            fill: true,
            tension: 0.35,
            pointBackgroundColor: '#174D35',
            pointRadius: 5
          },
          {
            label: 'Red Onion (₹/kg)',
            data: onionData,
            borderColor: '#D64545',
            backgroundColor: 'rgba(214, 69, 69, 0.05)',
            borderWidth: 2.5,
            borderDash: [5, 5],
            tension: 0.35,
            pointRadius: 4
          },
          {
            label: 'Kufri Potato (₹/kg)',
            data: potatoData,
            borderColor: '#F4C95D',
            backgroundColor: 'rgba(244, 201, 93, 0.1)',
            borderWidth: 2.5,
            tension: 0.35,
            pointRadius: 4
          }
        ]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
          legend: { position: 'top', labels: { usePointStyle: true, font: { family: 'Plus Jakarta Sans', weight: '600' } } },
          tooltip: {
            mode: 'index',
            intersect: false,
            backgroundColor: '#174D35',
            titleFont: { family: 'Outfit', size: 14 },
            bodyFont: { family: 'Plus Jakarta Sans', size: 12 },
            padding: 12,
            cornerRadius: 8
          }
        },
        scales: {
          y: { grid: { color: '#F1F5F9' }, ticks: { callback: value => '₹' + value } },
          x: { grid: { display: false } }
        }
      }
    });
  }

  static renderMarketComparisonChart(canvasId) {
    const ctx = document.getElementById(canvasId);
    if (!ctx) return null;

    return new Chart(ctx, {
      type: 'bar',
      data: {
        labels: ['KR Market', 'Yeshwanthpur APMC', 'Mysuru APMC', 'Hassan APMC', 'Tumakuru APMC', 'Hubballi APMC'],
        datasets: [{
          label: 'Average Crop Price (₹/kg)',
          data: [38.5, 36.2, 34.8, 33.5, 35.0, 37.1],
          backgroundColor: [
            '#174D35',
            '#2E7D32',
            '#4BAE4F',
            '#81C784',
            '#F4C95D',
            '#2E7D32'
          ],
          borderRadius: 8
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
          legend: { display: false },
          tooltip: {
            callbacks: { label: ctx => `Avg Price: ₹${ctx.raw}/kg` }
          }
        },
        scales: {
          y: { beginAtZero: true, grid: { color: '#F1F5F9' }, ticks: { callback: v => '₹' + v } },
          x: { grid: { display: false } }
        }
      }
    });
  }

  static renderCategoryShareChart(canvasId) {
    const ctx = document.getElementById(canvasId);
    if (!ctx) return null;

    return new Chart(ctx, {
      type: 'doughnut',
      data: {
        labels: ['Vegetables', 'Fruits', 'Grains', 'Pulses', 'Spices', 'Oilseeds'],
        datasets: [{
          data: [48, 32, 24, 18, 15, 12],
          backgroundColor: ['#174D35', '#2E7D32', '#F4C95D', '#4BAE4F', '#D64545', '#0284C7']
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
          legend: { position: 'right', labels: { font: { family: 'Plus Jakarta Sans', size: 11 } } }
        },
        cutout: '70%'
      }
    });
  }
}
