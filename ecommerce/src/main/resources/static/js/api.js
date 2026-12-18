const API_BASE = '/api';

export const Auth = {
  getToken() {
    return localStorage.getItem('slikk_token');
  },
  getUser() {
    const raw = localStorage.getItem('slikk_user');
    try { return raw ? JSON.parse(raw) : null; } catch { return null; }
  },
  setSession(token, user) {
    localStorage.setItem('slikk_token', token);
    localStorage.setItem('slikk_user', JSON.stringify(user));
  },
  clearSession() {
    localStorage.removeItem('slikk_token');
    localStorage.removeItem('slikk_user');
  },
  isLoggedIn() {
    return !!this.getToken();
  },
  isAdmin() {
    const u = this.getUser();
    return u && u.role === 'ADMIN';
  }
};

export async function apiFetch(path, options = {}) {
  const headers = { ...(options.headers || {}) };
  const token = Auth.getToken();
  if (token) {
    headers['Authorization'] = `Bearer ${token}`;
  }
  if (!(options.body instanceof FormData) && !headers['Content-Type']) {
    headers['Content-Type'] = 'application/json';
  }

  const res = await fetch(`${API_BASE}${path}`, { ...options, headers });
  if (res.status === 204) return null;

  const text = await res.text();
  let data = null;
  try { data = text ? JSON.parse(text) : null; } catch { data = text; }

  if (!res.ok) {
    if (res.status === 404 && (!options.method || options.method.toUpperCase() === 'GET')
        && (path.startsWith('/categories') || path.startsWith('/products'))) {
      const { resolveStaticCatalog } = await import('/js/static-catalog.js');
      const fallback = resolveStaticCatalog(path);
      if (fallback !== null) return fallback;
    }
    if (res.status === 401) {
      Auth.clearSession();
    }
    const msg = (data && data.message) ? data.message : `Request failed (${res.status})`;
    throw new Error(msg);
  }
  return data;
}

export function formatINR(value) {
  const num = Number(value || 0);
  return '₹' + num.toLocaleString('en-IN', { maximumFractionDigits: 0 });
}

export function formatExactDate(dateStr) {
  if (!dateStr) return '—';
  // Handle YYYY-MM-DD LocalDate without timezone shift
  const parts = String(dateStr).split('T')[0].split('-');
  const d = parts.length === 3
    ? new Date(Number(parts[0]), Number(parts[1]) - 1, Number(parts[2]))
    : new Date(dateStr);
  if (Number.isNaN(d.getTime())) return String(dateStr);
  return d.toLocaleDateString('en-IN', { weekday: 'short', day: 'numeric', month: 'short', year: 'numeric' });
}

export function getEstimatedShippingDates(isFreeExpress = false) {
  const now = new Date();
  const shipDate = new Date(now.getFullYear(), now.getMonth(), now.getDate() + 1);
  const deliveryDate = new Date(now.getFullYear(), now.getMonth(), now.getDate() + (isFreeExpress ? 3 : 4));
  const fmt = (d) => d.toLocaleDateString('en-IN', { weekday: 'short', day: 'numeric', month: 'short', year: 'numeric' });
  return {
    shippingDate: fmt(shipDate),
    deliveryDate: fmt(deliveryDate)
  };
}

export function showToast(message, isError = false) {
  let toast = document.getElementById('slikk-toast');
  if (!toast) {
    toast = document.createElement('div');
    toast.id = 'slikk-toast';
    toast.className = 'toast';
    document.body.appendChild(toast);
  }
  toast.textContent = message;
  toast.className = `toast show${isError ? ' error' : ''}`;
  clearTimeout(window.__toastTimer);
  window.__toastTimer = setTimeout(() => toast.classList.remove('show'), 3000);
}

export async function renderNavbar(activeKey = '') {
  const host = document.getElementById('navbar-host');
  if (!host) return;

  const user = Auth.getUser();
  let cartCount = 0;
  if (Auth.isLoggedIn()) {
    try {
      const cart = await apiFetch('/cart');
      cartCount = cart?.totalItems || 0;
    } catch { /* ignore */ }
  }

  host.innerHTML = `
    <div class="announcement-bar">
      ⚡ shopeva.com DROP 04 — FREE EXPRESS SHIPPING OVER ₹1,499 • <span>NEW SEASON LIVE</span>
    </div>
    <header class="navbar">
      <div class="container nav-inner">
        <a href="/index.html" class="brand-logo" aria-label="SHOPEVA Home">
          <img src="/images/shopeva-logo.png" alt="SHOPEVA" style="height:34px;width:auto;object-fit:contain;" />
        </a>
        <nav class="nav-links" id="nav-links">
          <a href="/shop.html?gender=MEN" class="${activeKey === 'MEN' ? 'active' : ''}">Men</a>
          <a href="/shop.html?gender=WOMEN" class="${activeKey === 'WOMEN' ? 'active' : ''}">Women</a>
          <a href="/shop.html?gender=KIDS" class="${activeKey === 'KIDS' ? 'active' : ''}">Kids</a>
          <a href="/shop.html?category=shoes" class="${activeKey === 'SHOES' ? 'active' : ''}">Shoes</a>
          <a href="/shop.html?category=accessories" class="${activeKey === 'ACC' ? 'active' : ''}">Accessories</a>
          <a href="/shop.html?sort=discount" class="${activeKey === 'DROPS' ? 'active' : ''}">Deals</a>
        </nav>
        <form class="nav-search" id="nav-search-form">
          <input type="search" id="nav-search-input" placeholder="Search oversized tees, cargos, dresses..." />
          <button type="submit" aria-label="Search">🔍</button>
        </form>
        <div class="nav-actions">
          <a href="/wishlist.html" class="icon-btn" title="Wishlist">♡ <span class="hide-sm">Wishlist</span></a>
          <a href="/cart.html" class="icon-btn" title="Bag">
            🛍 <span id="nav-cart-count" class="badge-count">${cartCount}</span>
          </a>
          ${user ? `
            ${user.role === 'ADMIN' ? `<a href="/admin.html" class="btn btn-accent btn-sm">⚡ Admin Console</a>` : ''}
            <a href="/profile.html" class="icon-btn">${escapeHtml(user.fullName.split(' ')[0])}</a>
          ` : `
            <a href="/login.html" class="btn btn-primary btn-sm">Login</a>
          `}
          <button class="mobile-menu-btn" id="mobile-menu-btn" type="button">☰</button>
        </div>
      </div>
    </header>
  `;

  document.getElementById('mobile-menu-btn')?.addEventListener('click', () => {
    document.getElementById('nav-links')?.classList.toggle('open');
  });

  document.getElementById('nav-search-form')?.addEventListener('submit', (e) => {
    e.preventDefault();
    const q = document.getElementById('nav-search-input').value.trim();
    window.location.href = `/shop.html?q=${encodeURIComponent(q)}`;
  });
}

export function renderFooter() {
  const host = document.getElementById('footer-host');
  if (!host) return;
  host.innerHTML = `
    <footer class="footer">
      <div class="container">
        <div class="footer-grid">
          <div>
            <a href="/index.html" class="brand-logo" style="background:#fff;padding:6px 12px;border-radius:10px;display:inline-flex;margin-bottom:12px;" aria-label="shopeva.com Home">
              <img src="/images/shopeva-logo.png" alt="shopeva.com" style="height:30px;width:auto;object-fit:contain;" />
            </a>
            <p style="color:rgba(255,255,255,0.68);font-size:0.9rem;max-width:300px;">
              Contemporary streetwear, sculpted essentials, and rapid fashion drops engineered for everyday expression.
            </p>
          </div>
          <div>
            <h4>Shop</h4>
            <a href="/shop.html?gender=MEN">Men's Edit</a>
            <a href="/shop.html?gender=WOMEN">Women's Edit</a>
            <a href="/shop.html?gender=KIDS">Kids' Edit</a>
            <a href="/shop.html?category=trip-travel">Trip &amp; Travel</a>
            <a href="/shop.html?category=festivals-ethnic">Festivals</a>
            <a href="/shop.html?category=marriage-wedding">Marriage &amp; Wedding</a>
            <a href="/shop.html?category=accessories">Accessories</a>
            <a href="/shop.html?category=sandals">Sandals</a>
            <a href="/shop.html?category=shoes">Shoes</a>
          </div>
          <div>
            <h4>Account</h4>
            <a href="/profile.html">My Profile & Orders</a>
            <a href="/wishlist.html">Saved Wishlist</a>
            <a href="/cart.html">Shopping Bag</a>
            <a href="/login.html">Sign In / Register</a>
          </div>
          <div>
            <h4>Admin</h4>
            <a href="/admin.html">Admin Dashboard</a>
            <a href="/shop.html">Catalog Explorer</a>
          </div>
        </div>
        <div class="footer-bottom">
          <span>© 2026 shopeva.com. All rights reserved.</span>
          <span>Built with Java 27 + Spring Boot + MySQL</span>
        </div>
      </div>
    </footer>
  `;
}

export function escapeHtml(str) {
  return String(str ?? '')
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#39;');
}

export function renderProductCard(product, wishlistedIds = new Set()) {
  const img = product.primaryImageUrl || 'https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?auto=format&fit=crop&w=800&q=80';
  const isWish = wishlistedIds.has(product.id);
  const stockLabel = product.stockQuantity <= 0
    ? '<span class="stock-tag out">Out of Stock</span>'
    : product.stockQuantity <= 5
      ? `<span class="stock-tag low">Only ${product.stockQuantity} left</span>`
      : '<span class="stock-tag">In Stock</span>';

  return `
    <article class="product-card">
      <div class="product-thumb">
        <a href="/product.html?slug=${encodeURIComponent(product.slug)}" target="_blank" rel="noopener noreferrer">
          <img src="${escapeHtml(img)}" alt="${escapeHtml(product.name)}" loading="lazy" />
        </a>
        ${product.discountPercent > 0 ? `<span class="discount-pill">-${product.discountPercent}% OFF</span>` : ''}
        <button class="wishlist-fab ${isWish ? 'active' : ''}" data-wish-id="${product.id}" title="Toggle Wishlist">
          ${isWish ? '♥' : '♡'}
        </button>
      </div>
      <div class="product-body" style="flex:1;display:flex;flex-direction:column;">
        <span class="product-brand">${escapeHtml(product.brand)} • ${escapeHtml(product.gender)}</span>
        <a href="/product.html?slug=${encodeURIComponent(product.slug)}" target="_blank" rel="noopener noreferrer" class="product-title">${escapeHtml(product.name)}</a>
        ${stockLabel}
        <div class="product-price-row">
          <span class="price-now">${formatINR(product.effectivePrice)}</span>
          ${product.discountPercent > 0 ? `<span class="price-old">${formatINR(product.price)}</span>` : ''}
        </div>
        <a href="/product.html?slug=${encodeURIComponent(product.slug)}" target="_blank" rel="noopener noreferrer" class="btn btn-outline btn-sm" style="margin-top:auto;padding-top:8px;padding-bottom:8px;width:100%;">View Details ↗</a>
      </div>
    </article>
  `;
}

export function bindWishlistButtons(container) {
  container.querySelectorAll('[data-wish-id]').forEach(btn => {
    btn.addEventListener('click', async (e) => {
      e.preventDefault();
      if (!Auth.isLoggedIn()) {
        showToast('Please login to save items to your wishlist', true);
        setTimeout(() => window.location.href = '/login.html', 900);
        return;
      }
      const productId = btn.dataset.wishId;
      try {
        const res = await apiFetch(`/wishlist/${productId}`, { method: 'POST' });
        btn.classList.toggle('active', res.wishlisted);
        btn.textContent = res.wishlisted ? '♥' : '♡';
        showToast(res.wishlisted ? 'Added to wishlist' : 'Removed from wishlist');
      } catch (err) {
        showToast(err.message, true);
      }
    });
  });
}

export async function fetchWishlistedIds() {
  if (!Auth.isLoggedIn()) return new Set();
  try {
    const list = await apiFetch('/wishlist');
    return new Set(list.map(item => item.product.id));
  } catch {
    return new Set();
  }
}

