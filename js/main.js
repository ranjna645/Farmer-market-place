/* The Farmer Marketplace - Main Application Script */

document.addEventListener('DOMContentLoaded', () => {
  console.log('🌾 The Farmer Marketplace - Client initialized in light theme mode.');

  // Tab Component Handler
  document.querySelectorAll('.tab-btn').forEach(btn => {
    btn.addEventListener('click', (e) => {
      const targetTab = btn.getAttribute('data-tab');
      const parent = btn.closest('.tab-wrapper') || document;
      
      parent.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
      parent.querySelectorAll('.tab-content').forEach(c => c.classList.add('hidden'));

      btn.classList.add('active');
      const contentEl = parent.querySelector(`#${targetTab}`);
      if (contentEl) contentEl.classList.remove('hidden');
    });
  });

  // Accordion Handler
  document.querySelectorAll('.accordion-header').forEach(header => {
    header.addEventListener('click', () => {
      const body = header.nextElementSibling;
      const icon = header.querySelector('.accordion-icon');
      if (body) {
        body.classList.toggle('hidden');
        if (icon) icon.classList.toggle('rotate-180');
      }
    });
  });
});

// Helper to format currency
function formatINR(val) {
  return '₹' + parseFloat(val).toLocaleString('en-IN');
}
