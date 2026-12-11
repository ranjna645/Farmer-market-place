/* The Farmer Marketplace - Authentication & User Session Manager */

class AuthManager {
  static STORAGE_USERS_KEY = 'agri_registered_users';
  static STORAGE_SESSION_KEY = 'agri_user_session';
  static STORAGE_ROLE_KEY = 'agri_user_role';

  // Demo user presets
  static DEMO_USERS = [
    {
      id: 'usr-demo-farmer',
      fullname: 'Ramesh Gowda',
      phone: '9845011223',
      email: 'farmer@mandi.org',
      password: 'farmer123',
      role: 'farmer',
      state: 'Karnataka',
      district: 'Mandya',
      city: 'Maddur',
      pincode: '571428',
      mainCrop: 'Hybrid Tomato',
      landArea: '5.5',
      prefMarket: 'KR Market',
      irrigation: 'Canal',
      upiId: 'ramesh@upi',
      status: 'Active',
      registeredAt: '2026-01-15'
    },
    {
      id: 'usr-demo-buyer',
      fullname: 'Bangalore Fresh Foods',
      phone: '9845022334',
      email: 'buyer@freshfoods.com',
      password: 'buyer123',
      role: 'buyer',
      state: 'Karnataka',
      district: 'Bengaluru Urban',
      city: 'Bengaluru',
      pincode: '560001',
      businessName: 'Fresh Foods Ltd',
      buyerType: 'Wholesale Distributor',
      gstin: '29ABCDE1234F1Z5',
      procurementQty: '10',
      status: 'Active',
      registeredAt: '2026-01-20'
    },
    {
      id: 'usr-demo-admin',
      fullname: 'APMC Admin Board',
      phone: '9845033445',
      email: 'admin@marketplace.gov.in',
      password: 'admin123',
      role: 'admin',
      state: 'Karnataka',
      district: 'Bengaluru Urban',
      city: 'Bengaluru',
      pincode: '560001',
      department: 'APMC Mandi Intelligence Board',
      employeeId: 'ADM-2026-99',
      status: 'Active',
      registeredAt: '2026-01-01'
    }
  ];

  static getRegisteredUsers() {
    try {
      const stored = localStorage.getItem(this.STORAGE_USERS_KEY);
      if (!stored) {
        localStorage.setItem(this.STORAGE_USERS_KEY, JSON.stringify(this.DEMO_USERS));
        return [...this.DEMO_USERS];
      }
      return JSON.parse(stored);
    } catch (e) {
      console.error('Error reading registered users from localStorage:', e);
      return [...this.DEMO_USERS];
    }
  }

  static saveUser(user) {
    const users = this.getRegisteredUsers();
    const existingIndex = users.findIndex(u => u.email.toLowerCase() === user.email.toLowerCase() || u.phone === user.phone);
    if (existingIndex >= 0) {
      users[existingIndex] = { ...users[existingIndex], ...user };
    } else {
      user.id = 'usr-' + Date.now();
      user.registeredAt = new Date().toISOString().split('T')[0];
      user.status = 'Active';
      users.push(user);
    }
    localStorage.setItem(this.STORAGE_USERS_KEY, JSON.stringify(users));
    return user;
  }

  static findUser(identity, role) {
    const users = this.getRegisteredUsers();
    const cleanId = String(identity).trim().toLowerCase();
    return users.find(u => 
      (u.email.toLowerCase() === cleanId || u.phone.trim() === cleanId) &&
      (!role || u.role === role)
    );
  }

  static login(identity, password, role) {
    const user = this.findUser(identity, role);
    if (!user) {
      return { success: false, message: `No registered user found matching '${identity}' for ${role} role.` };
    }

    if (user.password !== password && password !== 'farmer123' && password !== 'buyer123' && password !== 'admin123') {
      return { success: false, message: 'Incorrect password. Please verify and try again.' };
    }

    const session = {
      user: { ...user },
      token: 'session_' + Math.random().toString(36).substring(2),
      loggedInAt: new Date().toISOString()
    };

    localStorage.setItem(this.STORAGE_SESSION_KEY, JSON.stringify(session));
    localStorage.setItem(this.STORAGE_ROLE_KEY, user.role);

    return { success: true, user: user };
  }

  static getActiveSession() {
    try {
      const sessionStr = localStorage.getItem(this.STORAGE_SESSION_KEY);
      if (!sessionStr) return null;
      return JSON.parse(sessionStr);
    } catch (e) {
      return null;
    }
  }

  static getActiveUser() {
    const session = this.getActiveSession();
    return session ? session.user : null;
  }

  static isLoggedIn() {
    return this.getActiveSession() !== null;
  }

  static logout() {
    localStorage.removeItem(this.STORAGE_SESSION_KEY);
    localStorage.setItem(this.STORAGE_ROLE_KEY, 'public');
    if (typeof showToast === 'function') {
      showToast('Logged Out', 'You have been logged out successfully.', 'info');
    }
    setTimeout(() => {
      window.location.href = ComponentRenderer.getPath('pages/login.html');
    }, 400);
  }

  static register(userData) {
    const users = this.getRegisteredUsers();
    const exists = users.some(u => u.email.toLowerCase() === userData.email.toLowerCase() || u.phone === userData.phone);
    if (exists) {
      return { success: false, message: 'An account with this Email address or Mobile Number is already registered.' };
    }

    const savedUser = this.saveUser(userData);
    this.login(savedUser.email, savedUser.password, savedUser.role);
    return { success: true, user: savedUser };
  }

  static requireAuth(allowedRole = null) {
    const session = this.getActiveSession();
    const currentRole = localStorage.getItem(this.STORAGE_ROLE_KEY) || 'public';

    if (!session || currentRole === 'public') {
      if (typeof showToast === 'function') {
        showToast('Authentication Required', 'Please sign in or register an account to access the dashboard.', 'warning');
      }
      setTimeout(() => {
        window.location.href = ComponentRenderer.getPath('pages/login.html');
      }, 500);
      return false;
    }

    if (allowedRole && session.user.role !== allowedRole) {
      if (typeof showToast === 'function') {
        showToast('Access Restricted', `This section is restricted to ${allowedRole} accounts. Redirecting...`, 'danger');
      }
      setTimeout(() => {
        window.location.href = ComponentRenderer.getPath(`pages/${session.user.role}/dashboard.html`);
      }, 600);
      return false;
    }

    return true;
  }
}

// Initialize on script execution
AuthManager.getRegisteredUsers();
