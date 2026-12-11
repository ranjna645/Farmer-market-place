/* The Farmer Marketplace - Toast Notifications Engine */

class ToastManager {
  constructor() {
    this.container = null;
    this.init();
  }

  init() {
    if (!document.getElementById('toast-container')) {
      this.container = document.createElement('div');
      this.container.id = 'toast-container';
      document.body.appendChild(this.container);
    } else {
      this.container = document.getElementById('toast-container');
    }
  }

  show(title, message, type = 'success', duration = 4500) {
    this.init();

    const toast = document.createElement('div');
    toast.className = `toast toast-${type}`;

    let iconClass = 'fa-circle-check text-agri-green';
    if (type === 'warning') iconClass = 'fa-triangle-exclamation text-amber-500';
    if (type === 'danger') iconClass = 'fa-circle-exclamation text-red-500';
    if (type === 'info') iconClass = 'fa-circle-info text-sky-500';

    toast.innerHTML = `
      <i class="fa-solid ${iconClass} text-xl mt-0.5"></i>
      <div class="flex-1">
        <h4 class="font-bold text-sm text-gray-900 leading-tight">${title}</h4>
        <p class="text-xs text-gray-600 mt-1 leading-snug">${message}</p>
      </div>
      <button onclick="this.parentElement.remove()" class="text-gray-400 hover:text-gray-600 transition">
        <i class="fa-solid fa-xmark text-sm"></i>
      </button>
    `;

    this.container.appendChild(toast);

    setTimeout(() => {
      toast.classList.add('hiding');
      setTimeout(() => {
        if (toast.parentElement) toast.remove();
      }, 300);
    }, duration);
  }
}

const Toast = new ToastManager();

function showToast(title, message, type = 'success') {
  Toast.show(title, message, type);
}
