/* The Farmer Marketplace - Comprehensive Form Validation Engine */

class FormValidator {
  static validateFullName(name) {
    const clean = String(name).trim();
    const re = /^[a-zA-Z\s\.']{3,50}$/;
    return re.test(clean);
  }

  static validateEmail(email) {
    const re = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    return re.test(String(email).toLowerCase().trim());
  }

  static validateMobile(phone) {
    const digits = String(phone).replace(/[\s\-\+]/g, '').slice(-10);
    const re = /^[6-9]\d{9}$/;
    return re.test(digits);
  }

  static validatePincode(pincode) {
    const clean = String(pincode).trim();
    const re = /^\d{6}$/;
    return re.test(clean);
  }

  static validateGSTIN(gstin) {
    const clean = String(gstin).trim().toUpperCase();
    if (!clean) return true; // Optional unless required
    const re = /^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z]{1}[1-9A-Z]{1}Z[0-9A-Z]{1}$/;
    return re.test(clean);
  }

  static validateUPI(upi) {
    const clean = String(upi).trim();
    if (!clean) return true;
    const re = /^[\w\.\-]+@[\w\-]+$/;
    return re.test(clean);
  }

  static validateLandArea(acres) {
    const num = parseFloat(acres);
    return !isNaN(num) && num > 0 && num <= 10000;
  }

  static getPasswordStrength(password) {
    const val = String(password || '');
    let score = 0;
    let feedback = [];

    if (val.length >= 8) score += 25;
    else feedback.push('Min 8 chars');

    if (/[A-Z]/.test(val)) score += 25;
    else feedback.push('1 uppercase letter');

    if (/[0-9]/.test(val)) score += 25;
    else feedback.push('1 number');

    if (/[@$!%*?&#_\-]/.test(val)) score += 25;
    else feedback.push('1 special char (@$!%*?&)');

    let label = 'Weak';
    let colorClass = 'bg-red-500 text-red-600';
    let borderColor = 'border-red-500';

    if (score >= 100) {
      label = 'Strong';
      colorClass = 'bg-emerald-600 text-emerald-700';
      borderColor = 'border-emerald-600';
    } else if (score >= 50) {
      label = 'Medium';
      colorClass = 'bg-amber-500 text-amber-600';
      borderColor = 'border-amber-500';
    }

    return {
      score,
      label,
      colorClass,
      borderColor,
      isValid: score >= 50,
      feedback: feedback.join(', ')
    };
  }

  static showError(inputEl, message) {
    if (!inputEl) return false;
    const parent = inputEl.closest('.form-group') || inputEl.parentElement;
    let errorEl = parent.querySelector('.error-msg');

    if (!errorEl) {
      errorEl = document.createElement('p');
      errorEl.className = 'error-msg text-xs text-red-600 font-semibold mt-1 flex items-center gap-1 animate-fade-in';
      parent.appendChild(errorEl);
    }

    errorEl.innerHTML = `<i class="fa-solid fa-circle-exclamation text-red-500"></i> ${message}`;
    inputEl.classList.add('border-red-500', 'focus:ring-red-500', 'bg-red-50/20');
    inputEl.classList.remove('border-emerald-500', 'focus:ring-emerald-500', 'bg-emerald-50/20');
    return false;
  }

  static showSuccess(inputEl) {
    if (!inputEl) return true;
    const parent = inputEl.closest('.form-group') || inputEl.parentElement;
    let errorEl = parent.querySelector('.error-msg');
    if (errorEl) errorEl.remove();

    inputEl.classList.remove('border-red-500', 'focus:ring-red-500', 'bg-red-50/20');
    inputEl.classList.add('border-emerald-500', 'focus:ring-emerald-500');
    return true;
  }

  static validateField(inputEl) {
    if (!inputEl) return true;
    const name = inputEl.name;
    const value = inputEl.value ? inputEl.value.trim() : '';
    const type = inputEl.type;
    const required = inputEl.hasAttribute('required');

    if (required && !value) {
      if (type === 'checkbox') {
        return this.showError(inputEl, 'You must accept the terms to continue');
      }
      return this.showError(inputEl, 'This field is required');
    }

    if (type === 'checkbox' && required && !inputEl.checked) {
      return this.showError(inputEl, 'You must accept the terms to continue');
    }

    if (!value) {
      return this.showSuccess(inputEl);
    }

    // Specific field validation rules
    if (name === 'fullname') {
      if (!this.validateFullName(value)) {
        return this.showError(inputEl, 'Full name must contain at least 3 letters (letters & spaces only)');
      }
    }

    if (type === 'email' || name === 'email') {
      if (!this.validateEmail(value)) {
        return this.showError(inputEl, 'Please enter a valid email address (e.g. name@domain.com)');
      }
    }

    if (name === 'phone' || name === 'mobile' || type === 'tel') {
      if (!this.validateMobile(value)) {
        return this.showError(inputEl, 'Enter a valid 10-digit Indian mobile number (e.g. 9845011223)');
      }
    }

    if (name === 'pincode') {
      if (!this.validatePincode(value)) {
        return this.showError(inputEl, 'Pincode must be exactly 6 digits');
      }
    }

    if (name === 'password') {
      const strength = this.getPasswordStrength(value);
      if (value.length < 6) {
        return this.showError(inputEl, 'Password must be at least 6 characters long');
      }
    }

    if (name === 'confirmPassword') {
      const pwdVal = document.getElementById('reg-pwd') ? document.getElementById('reg-pwd').value : '';
      if (value !== pwdVal) {
        return this.showError(inputEl, 'Password and Confirm Password do not match');
      }
    }

    if (name === 'landArea') {
      if (!this.validateLandArea(value)) {
        return this.showError(inputEl, 'Enter a valid land area in Acres (e.g. 2.5)');
      }
    }

    if (name === 'gstin') {
      if (value && !this.validateGSTIN(value)) {
        return this.showError(inputEl, 'Enter a valid 15-character GSTIN (e.g. 29ABCDE1234F1Z5)');
      }
    }

    if (name === 'upiId') {
      if (value && !this.validateUPI(value)) {
        return this.showError(inputEl, 'Enter a valid UPI ID (e.g. name@upi)');
      }
    }

    if (type === 'number') {
      const num = parseFloat(value);
      if (isNaN(num) || num <= 0) {
        return this.showError(inputEl, 'Please enter a positive number');
      }
    }

    return this.showSuccess(inputEl);
  }

  static attach(formId, onSuccess) {
    const form = document.getElementById(formId);
    if (!form) return;

    const inputs = form.querySelectorAll('input, select, textarea');
    inputs.forEach(input => {
      input.addEventListener('blur', () => this.validateField(input));
      input.addEventListener('input', () => {
        if (input.classList.contains('border-red-500')) {
          this.validateField(input);
        }
      });
    });

    form.addEventListener('submit', (e) => {
      e.preventDefault();
      let isValid = true;
      inputs.forEach(input => {
        // Skip hidden section inputs
        if (input.closest('.hidden')) return;
        if (!this.validateField(input)) isValid = false;
      });

      if (isValid) {
        const formData = new FormData(form);
        const dataObj = {};
        formData.forEach((value, key) => {
          if (dataObj[key]) {
            if (!Array.isArray(dataObj[key])) dataObj[key] = [dataObj[key]];
            dataObj[key].push(value);
          } else {
            dataObj[key] = value;
          }
        });
        if (typeof onSuccess === 'function') onSuccess(dataObj, formData);
      } else {
        if (typeof showToast === 'function') {
          showToast('Validation Error', 'Please check highlighted errors in the form before submitting.', 'danger');
        }
      }
    });
  }
}
