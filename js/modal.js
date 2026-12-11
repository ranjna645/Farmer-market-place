/* The Farmer Marketplace - Modal Manager */

class ModalManager {
  constructor() {
    this.bindEvents();
  }

  bindEvents() {
    document.addEventListener('keydown', (e) => {
      if (e.key === 'Escape') {
        this.closeAll();
      }
    });

    document.addEventListener('click', (e) => {
      if (e.target.classList.contains('modal-overlay')) {
        this.closeModal(e.target.id);
      }
    });
  }

  openModal(modalId) {
    const modal = document.getElementById(modalId);
    if (modal) {
      modal.classList.add('active');
      document.body.style.overflow = 'hidden';
    }
  }

  closeModal(modalId) {
    const modal = document.getElementById(modalId);
    if (modal) {
      modal.classList.remove('active');
      document.body.style.overflow = '';
    }
  }

  closeAll() {
    document.querySelectorAll('.modal-overlay.active').forEach((modal) => {
      modal.classList.remove('active');
    });
    document.body.style.overflow = '';
  }

  confirm(title, message, onConfirm) {
    let confirmModal = document.getElementById('global-confirm-modal');
    if (!confirmModal) {
      confirmModal = document.createElement('div');
      confirmModal.id = 'global-confirm-modal';
      confirmModal.className = 'modal-overlay';
      confirmModal.innerHTML = `
        <div class="modal-content p-6 text-center max-w-md">
          <div class="w-12 h-12 bg-red-100 text-red-600 rounded-full flex items-center justify-center mx-auto mb-4 text-xl">
            <i class="fa-solid fa-triangle-exclamation"></i>
          </div>
          <h3 id="confirm-modal-title" class="text-xl font-bold text-gray-900 mb-2">Are you sure?</h3>
          <p id="confirm-modal-msg" class="text-sm text-gray-600 mb-6">This action cannot be undone.</p>
          <div class="flex justify-center gap-3">
            <button onclick="Modal.closeModal('global-confirm-modal')" class="px-5 py-2.5 rounded-lg border border-gray-300 font-semibold text-gray-700 hover:bg-gray-50 transition">
              Cancel
            </button>
            <button id="confirm-modal-action-btn" class="px-5 py-2.5 rounded-lg bg-red-600 hover:bg-red-700 text-white font-semibold shadow transition">
              Confirm Action
            </button>
          </div>
        </div>
      `;
      document.body.appendChild(confirmModal);
    }

    document.getElementById('confirm-modal-title').innerText = title;
    document.getElementById('confirm-modal-msg').innerText = message;

    const actionBtn = document.getElementById('confirm-modal-action-btn');
    actionBtn.onclick = () => {
      this.closeModal('global-confirm-modal');
      if (typeof onConfirm === 'function') onConfirm();
    };

    this.openModal('global-confirm-modal');
  }
}

const Modal = new ModalManager();

function openModal(id) { Modal.openModal(id); }
function closeModal(id) { Modal.closeModal(id); }
