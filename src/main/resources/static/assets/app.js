const API_BASE = '';

// Helper for API calls
async function api(path, { method = 'GET', body } = {}) {
  const opts = { method, headers: { 'Content-Type': 'application/json' } };
  if (body) opts.body = JSON.stringify(body);
  const res = await fetch(API_BASE + path, opts);
  if (!res.ok) {
    let msg = 'Unknown error';
    try {
      const err = await res.json();
      msg = err.message || msg;
    } catch {}
    throw new Error(msg);
  }
  return res.status === 204 ? null : res.json();
}

// Toast
function showToast(msg, type = 'success') {
  let t = document.querySelector('.toast');
  if (!t) return;
  t.textContent = msg;
  t.className = `toast ${type} show`;
  setTimeout(() => t.classList.remove('show'), 3000);
}

// Connection status
function updateConnectionStatus(connected) {
  const dot = document.querySelector('.dot');
  if (dot) {
    dot.style.background = connected ? '#27ae60' : '#e74c3c';
  }
}

// Test backend connection
async function testConnection() {
  try {
    await fetch(`${API_BASE}/api/groups`);
    updateConnectionStatus(true);
    console.log('✅ Backend connected');
  } catch (error) {
    updateConnectionStatus(false);
    console.warn('⚠️ Backend disconnected');
  }
}

// Load users
async function loadUsers(selectId) {
  try {
    const users = await api('/api/users');
    const sel = document.getElementById(selectId);
    if (sel) {
      sel.innerHTML = '<option value="">Select user</option>' +
        users.map(u => `<option value="${u.id}">${u.fullName || u.name} (${u.phoneE164 || u.phone})</option>`).join('');
    }
    return users;
  } catch (err) {
    showToast('Failed to load users', 'error');
    return [];
  }
}

// Load groups
async function loadGroups(selectId) {
  try {
    const groups = await api('/api/groups');
    const sel = document.getElementById(selectId);
    if (sel) {
      sel.innerHTML = '<option value="">Select group</option>' +
        groups.map(g => `<option value="${g.id}">${g.name}</option>`).join('');
    }
    return groups;
  } catch (err) {
    showToast('Failed to load groups', 'error');
    return [];
  }
}

// Single message
async function handleSingleMsg(e) {
  e.preventDefault();
  const f = e.target;
  const userId = +f.userId.value;
  const channel = f.channel.value;
  const content = f.content.value.trim();

  if (!userId || !channel || !content) {
    showToast('All fields are required', 'error');
    return;
  }

  try {
    const user = await api(`/api/users/${userId}`);
    if (!user) return showToast('User not found', 'error');

    const payload = {
      recipientName: user.fullName || user.name,
      message: content,
      channel,
      recipientEmail: user.email
    };

    if (channel === 'SMS' || channel === 'WHATSAPP') {
      payload.recipientPhone = user.phoneE164 || user.phone;
    }

    await api('/api/messages/single', {
      method: 'POST',
      body: payload
    });

    showToast('✅ Message sent successfully!');
    f.reset();
  } catch (err) {
    console.error('❌ Error sending message:', err);
    showToast(err.message, 'error');
  }
}

// Group message
async function handleGroupMsg(e) {
  e.preventDefault();
  const f = e.target;
  const groupId = +f.groupId.value;
  const channel = f.channel.value;
  const content = f.content.value.trim();

  if (!groupId || !channel || !content) {
    showToast('All fields are required', 'error');
    return;
  }

  try {
    await api('/api/messages/group', {
      method: 'POST',
      body: { groupId, channel, message: content }
    });
    showToast('✅ Group message sent!');
    f.reset();
  } catch (err) {
    showToast(err.message, 'error');
  }
}

// Register user
async function handleRegister(e) {
  e.preventDefault();
  const form = e.target;
  const formData = new FormData(form);
  const name = formData.get('name');
  const phone = formData.get('phone');
  const email = formData.get('email');

  if (!name || !phone || !email) {
    showToast('All fields are required', 'error');
    return;
  }

  const userData = {
    fullName: name,
    phone,
    email
  };

  try {
    await api('/api/users', { method: 'POST', body: userData });
    showToast('User registered successfully!');
    form.reset();
  } catch (err) {
    showToast(err.message, 'error');
  }
}

// Admin Register
async function handleAdminRegister(e) {
  e.preventDefault();
  const form = e.target;
  const username = form.username.value.trim();
  const password = form.password.value;

  if (!username || !password) {
    showToast('Username and password required', 'error');
    return;
  }

  try {
    await api('/api/admin/register', {
      method: 'POST',
      body: { username, password }
    });
    showToast('Admin registered successfully!');
    form.reset();
    const alertDiv = document.getElementById('adminRegisterAlert');
    if (alertDiv) {
      alertDiv.style.display = 'block';
      setTimeout(() => { alertDiv.style.display = 'none'; }, 4000);
    }
  } catch (err) {
    showToast(err.message, 'error');
  }
}

// Admin Login
async function handleAdminLogin(e) {
  e.preventDefault();
  const form = e.target;
  const username = form.username.value.trim();
  const password = form.password.value;
  const errorDiv = document.getElementById('adminLoginError');
  if (errorDiv) errorDiv.style.display = 'none';

  if (!username || !password) {
    if (errorDiv) {
      errorDiv.textContent = 'Username and password required';
      errorDiv.style.display = 'block';
    }
    return showToast('Username and password required', 'error');
  }

  try {
    const result = await api('/api/admin/login', {
      method: 'POST',
      body: { username, password }
    });
    if (result && result.username) {
      showToast('Login successful!');
      window.location.href = 'assign.html';
    } else {
      if (errorDiv) {
        errorDiv.textContent = 'Login failed.';
        errorDiv.style.display = 'block';
      }
      showToast('Login failed', 'error');
    }
  } catch (err) {
    if (errorDiv) {
      errorDiv.textContent = 'Invalid username or password.';
      errorDiv.style.display = 'block';
    }
    showToast('Login failed', 'error');
  }
}

// Assign user to group
async function handleAssign(e) {
  e.preventDefault();
  const f = e.target;
  const userId = +f.userId.value;
  const groupId = +f.groupId.value;

  if (!userId || !groupId) {
    showToast('Please select both user and group', 'error');
    return;
  }

  try {
    await api(`/api/groups/${groupId}/assign`, {
      method: 'POST',
      body: { userId }
    });
    showToast('User assigned to group successfully!');
    f.reset();
  } catch (err) {
    showToast(err.message, 'error');
  }
}

// Deliveries
async function handleDeliveries(e) {
  e.preventDefault();
  const f = e.target;
  const msgId = f.messageId.value.trim();
  if (!msgId) return showToast('Please enter a message ID', 'error');
  try {
    const deliveries = await api(`/api/messages/${msgId}/deliveries`);
    const tbody = document.getElementById('deliveriesList');
    if (tbody) {
      tbody.innerHTML = deliveries.map(d => `
        <tr>
          <td>${d.id}</td>
          <td>${d.user?.name || 'N/A'}</td>
          <td>${d.provider || 'N/A'}</td>
          <td><span class="status-badge status-${(d.status || '').toLowerCase()}">${d.status || 'N/A'}</span></td>
          <td>${d.errorReason || 'N/A'}</td>
          <td>${d.sentAt || 'N/A'}</td>
        </tr>
      `).join('') || '<tr><td colspan=6>No deliveries found</td></tr>';
    }
  } catch (err) {
    showToast('Failed to load deliveries', 'error');
  }
}

// Page Initialization
window.addEventListener('DOMContentLoaded', () => {
  testConnection();
  setInterval(testConnection, 30000);

  const reg = document.getElementById('registerForm');
  if (reg) reg.addEventListener('submit', handleRegister);

  const adminReg = document.getElementById('adminRegisterForm');
  if (adminReg) adminReg.addEventListener('submit', handleAdminRegister);

  const adminLogin = document.getElementById('adminLoginForm');
  if (adminLogin) adminLogin.addEventListener('submit', handleAdminLogin);

  const gform = document.getElementById('groupForm');
  if (gform) {
    gform.onsubmit = handleGroupCreate;
    renderGroups();
  }

  const assign = document.getElementById('assignForm');
  if (assign) {
    loadUsers('userId');
    loadGroups('groupId');
    assign.onsubmit = handleAssign;
  }

  const sform = document.getElementById('messageSingleForm');
  if (sform) {
    loadUsers('userId');
    sform.onsubmit = handleSingleMsg;
  }

  const gmsg = document.getElementById('messageGroupForm');
  if (gmsg) {
    loadGroups('groupId');
    gmsg.onsubmit = handleGroupMsg;
  }

  const dform = document.getElementById('deliveriesForm');
  if (dform) dform.onsubmit = handleDeliveries;
});
