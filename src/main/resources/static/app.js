let currentUser = JSON.parse(localStorage.getItem('currentUser')) || null;

document.addEventListener('DOMContentLoaded', () => {
    updateNavUser();
    loadBooks();
});

function showToast(message, isError = false) {
    const toast = document.getElementById('toast');
    toast.textContent = message;
    toast.className = isError ? 'toast error' : 'toast';
    setTimeout(() => toast.classList.add('hidden'), 3200);
}

function showSection(sectionName) {
    document.querySelectorAll('.page-section').forEach(sec => sec.classList.add('hidden'));
    document.querySelectorAll('.nav-link').forEach(btn => btn.classList.remove('active'));

    document.getElementById(`section-${sectionName}`).classList.remove('hidden');
    const navBtn = document.getElementById(`nav-${sectionName}`);
    if (navBtn) navBtn.classList.add('active');

    if (sectionName === 'catalog') loadBooks();
    if (sectionName === 'account') renderAccountView();
}

function updateNavUser() {
    const label = document.getElementById('navUserLabel');
    label.textContent = currentUser ? currentUser.fullName : 'Giriş / Hesabım';
}

let currentBooksController = null;

async function loadBooks(queryString = '') {
    if (currentBooksController) {
        currentBooksController.abort();
    }
    currentBooksController = new AbortController();

    const filterBtn = document.querySelector('#section-catalog .btn-primary');
    if (filterBtn) filterBtn.disabled = true;

    try {
        const url = queryString ? `/api/books/search?${queryString}` : '/api/books';
        const res = await fetch(url, { signal: currentBooksController.signal });
        const books = await res.json();
        renderBooksGrid(books);
    } catch (err) {
        if (err.name !== 'AbortError') {
            console.error('Kitaplar yüklenirken hata:', err);
        }
    } finally {
        if (filterBtn) filterBtn.disabled = false;
    }
}

function getConditionLabel(grade) {
    const labels = {
        A: 'Kondisyon A (Mükemmel)',
        B: 'Kondisyon B (İyi / Hafif İzli)',
        C: 'Kondisyon C (Yıpranmış)'
    };
    return labels[grade] || `Kondisyon ${grade}`;
}

let currentBooksList = [];

function getSortedBooks(books) {
    const sortBy = document.getElementById('sortSelect')?.value || 'default';
    const sorted = [...books];

    switch (sortBy) {
        case 'price_asc':
            return sorted.sort((a, b) => a.price - b.price);
        case 'price_desc':
            return sorted.sort((a, b) => b.price - a.price);
        case 'pages_asc':
            return sorted.sort((a, b) => (a.pageCount || 0) - (b.pageCount || 0));
        case 'newest':
            return sorted.sort((a, b) => b.id - a.id);
        default:
            return sorted;
    }
}

function handleSortChange() {
    renderBooksGrid(currentBooksList);
}

function renderBooksGrid(books) {
    currentBooksList =books;
    const displayBooks = getSortedBooks(books);

    const grid = document.getElementById('booksGrid');
    const countLabel = document.getElementById('bookCountLabel');
    countLabel.textContent = `${books.length} aktif ilan gösteriliyor`;

    if (books.length === 0) {
        grid.innerHTML = `<p style="color:#6B7280;">Aradığınız kriterlere uygun satılık kitap bulunamadı.</p>`;
        return;
    }

    grid.innerHTML = displayBooks.map(book => `
        <div class="book-card" onclick="openBookDetails(${book.id})">
            <div class="book-cover">
                ${book.imageUrl
                    ? `<img src="${book.imageUrl}" alt="${book.title}" onerror="this.parentElement.innerHTML='<div class=\\'book-cover-placeholder\\'>${book.title}</div>'">`
                    : `<div class="book-cover-placeholder">${book.title}</div>`}
            </div>
            <div class="book-body">
                <span class="badge badge-${book.conditionGrade}">${getConditionLabel(book.conditionGrade)}</span>
                <div class="book-title">${book.title}</div>
                <div class="book-author">${book.author} • ${book.pageCount} sf.</div>
                <div class="book-footer">
                    <span class="book-price">${book.price.toFixed(2)} TL</span>
                    <button class="btn-outline" onclick="event.stopPropagation(); openBookDetails(${book.id})">İncele</button>
                </div>
            </div>
        </div>
    `).join('');
}

function handleTopSearch(event) {
    if (event.key === 'Enter') {
        document.getElementById('filterTitle').value = event.target.value;
        applyFilters();
    }
}

function applyFilters() {
    const params = new URLSearchParams();
    const title = document.getElementById('filterTitle').value.trim() || document.getElementById('topSearchInput').value.trim();
    const author = document.getElementById('filterAuthor').value.trim();
    const conditionGrade = document.getElementById('filterCondition').value;
    const minPrice = document.getElementById('filterMinPrice').value;
    const maxPrice = document.getElementById('filterMaxPrice').value;
    const maxPageCount = document.getElementById('filterMaxPages').value;

    if (title) params.append('title', title);
    if (author) params.append('author', author);
    if (conditionGrade) params.append('conditionGrade', conditionGrade);
    if (minPrice) params.append('minPrice', minPrice);
    if (maxPrice) params.append('maxPrice', maxPrice);
    if (maxPageCount) params.append('maxPageCount', maxPageCount);

   const catalogSection = document.getElementById('section-catalog');
       if (catalogSection.classList.contains('hidden')) {
           document.querySelectorAll('.page-section').forEach(s => s.classList.add('hidden'));
           catalogSection.classList.remove('hidden');
       }
       loadBooks(params.toString());
}

function resetFilters() {
    document.getElementById('topSearchInput').value = '';
    document.getElementById('filterTitle').value = '';
    document.getElementById('filterAuthor').value = '';
    document.getElementById('filterCondition').value = '';
    document.getElementById('filterMinPrice').value = '';
    document.getElementById('filterMaxPrice').value = '';
    document.getElementById('filterMaxPages').value = '';
    const sortSelect = document.getElementById('sortSelect');
    if(sortSelect) sortSelect.value = 'default';
    loadBooks();
}


async function openBookDetails(bookId) {
    try {
        const res = await fetch(`/api/books/${bookId}`);
        if (!res.ok) throw new Error('Kitap bulunamadı');
        const book = await res.json();

        const container = document.getElementById('bookDetailContainer');
        container.innerHTML = `
            <div class="detail-cover">
                ${book.imageUrl
                    ? `<img src="${book.imageUrl}" alt="${book.title}" onerror="this.parentElement.innerHTML='<div class=\\'book-cover-placeholder\\'>${book.title}</div>'">`
                    : `<div class="book-cover-placeholder">${book.title}</div>`}
            </div>
            <div class="detail-info">
                <span class="badge badge-${book.conditionGrade}">${getConditionLabel(book.conditionGrade)}</span>
                <h1>${book.title}</h1>
                <p class="subtitle">${book.author} • ${book.pageCount} Sayfa</p>
                <div class="detail-price">${book.price.toFixed(2)} TL</div>

                <div class="seller-box">
                    <strong>Satıcı:</strong> ${book.seller.fullName} (${book.seller.city})<br>
                    <strong>Kondisyon Notu:</strong> ${book.damageDescription}
                </div>

                ${book.sold
                    ? `<p style="color:#DC2626; font-weight:700;">Bu kitap satılmıştır.</p>`
                    : `<div class="buy-box">
                        <input type="text" id="shippingAddressInput" placeholder="Teslimat adresinizi girin (Örn: Kadıköy, İstanbul)">
                        <button class="btn-primary" onclick="purchaseBook(${book.id})">Hemen Satın Al</button>
                       </div>`
                }
            </div>
        `;
        showSection('details');
    } catch (err) {
        showToast(err.message, true);
    }
}

async function purchaseBook(bookId) {
    if (!currentUser) {
        showToast('Satın almak için önce giriş yapmalısınız.', true);
        showSection('account');
        return;
    }
    const shippingAddress = document.getElementById('shippingAddressInput').value.trim();
    if (!shippingAddress) {
        showToast('Lütfen teslimat adresi girin.', true);
        return;
    }

    const res = await fetch(`/api/orders?buyerId=${currentUser.ID}`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ bookId, shippingAddress })
    });

    const data = await res.json();
    if (!res.ok) {
        showToast(data.message || 'Satın alma başarısız.', true);
        return;
    }

    showToast('Siparişiniz başarıyla oluşturuldu!');
    showSection('account');
}


async function handleCreateBook(event) {
    event.preventDefault();
    if (!currentUser) {
        showToast('İlan yayınlamak için önce giriş yapmalısınız.', true);
        showSection('account');
        return;
    }

    const fileInput = document.getElementById('bookImageFile');
        if (!fileInput.files || fileInput.files.length === 0) {
            showToast('Lütfen kitabın kondisyonunu gösteren bir fotoğraf yükleyin.', true);
            return;
        }

        const formData = new FormData();
        formData.append('file', fileInput.files[0]);

        const uploadRes = await fetch('/api/uploads', { method: 'POST', body: formData });
        const uploadData = await uploadRes.json();
        if (!uploadRes.ok) {
            showToast(uploadData.message || 'Fotoğraf yüklenemedi.', true);
            return;
        }

    const payload = {
        title: document.getElementById('bookTitle').value.trim(),
        author: document.getElementById('bookAuthor').value.trim(),
        price: parseFloat(document.getElementById('bookPrice').value),
        pageCount: parseInt(document.getElementById('bookPages').value),
        conditionGrade: document.querySelector('input[name="conditionGrade"]:checked').value,
        imageUrl: uploadData.url,
        damageDescription: document.getElementById('bookDamageDesc').value.trim()
    };

    const res = await fetch(`/api/books?sellerId=${currentUser.ID}`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload)
    });

    const data = await res.json();
    if (!res.ok) {
        showToast(data.message || 'İlan oluşturulamadı.', true);
        return;
    }

    event.target.reset();
    showToast('İlanınız başarıyla yayınlandı!');
    showSection('catalog');
}

async function handleLogin(event) {
    event.preventDefault();
    const res = await fetch('/api/users/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
            email: document.getElementById('loginEmail').value,
            password: document.getElementById('loginPassword').value
        })
    });
    const data = await res.json();
    if (!res.ok) {
        showToast(data.message || 'Giriş başarısız.', true);
        return;
    }
    currentUser = data;
    localStorage.setItem('currentUser', JSON.stringify(currentUser));
    updateNavUser();
    showToast(`Hoş geldin, ${currentUser.fullName}!`);
    renderAccountView();
}

async function handleRegister(event) {
    event.preventDefault();
    const res = await fetch('/api/users/register', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
            fullName: document.getElementById('regName').value,
            email: document.getElementById('regEmail').value,
            password: document.getElementById('regPassword').value,
            city: document.getElementById('regCity').value
        })
    });
    const data = await res.json();
    if (!res.ok) {
        showToast(data.message || 'Kayıt başarısız.', true);
        return;
    }
    currentUser = data;
    localStorage.setItem('currentUser', JSON.stringify(currentUser));
    updateNavUser();
    showToast('Hesabınız oluşturuldu!');
    renderAccountView();
}

function logout() {
    currentUser = null;
    localStorage.removeItem('currentUser');
    updateNavUser();
    renderAccountView();
    showToast('Çıkış yapıldı.');
}

function renderAccountView() {
    const authView = document.getElementById('authView');
    const dashView = document.getElementById('dashboardView');

    if (!currentUser) {
        authView.classList.remove('hidden');
        dashView.classList.add('hidden');
        return;
    }

    authView.classList.add('hidden');
    dashView.classList.remove('hidden');
    document.getElementById('profileName').textContent = currentUser.fullName;
    document.getElementById('profileCity').textContent = `Şehir: ${currentUser.city} • Kullanıcı ID: #${currentUser.ID}`;

    const firstTab = document.querySelector('.tab-btn');
    switchDashboardTab('purchases', firstTab);
}

async function switchDashboardTab(tab, btnElement) {
    document.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
    if (btnElement) btnElement.classList.add('active');

    const content = document.getElementById('dashboardContent');
    content.innerHTML = '<p>Yükleniyor...</p>';

    if (tab === 'purchases') {
        const res = await fetch(`/api/orders/buyer/${currentUser.ID}`);
        const orders = await res.json();
        content.innerHTML = orders.length ? orders.map(o => `
            <div class="list-item-card">
                <div>
                    <strong>${o.book.title}</strong> — ${o.totalPrice.toFixed(2)} TL<br>
                    <span class="subtitle">Satıcı: ${o.book.seller.fullName} • Adres: ${o.shippingAddress} • Durum: <b>${o.status}</b></span>
                </div>
                <div>
                    ${o.status === 'DELIVERED'
                        ? `<button class="btn-outline" onclick="openDamageModal(${o.id})">Hasar Bildir</button>`
                        : `<span class="subtitle">Teslimat bekleniyor</span>`}
                </div>
            </div>
        `).join('') : '<p class="subtitle">Henüz satın aldığınız bir kitap yok.</p>';
    }

    if (tab === 'sales') {
        const res = await fetch(`/api/orders/seller/${currentUser.ID}`);
        const sales = await res.json();
        content.innerHTML = sales.length ? sales.map(o => `
            <div class="list-item-card">
                <div>
                    <strong>${o.book.title}</strong> — ${o.totalPrice.toFixed(2)} TL<br>
                    <span class="subtitle">Alıcı: ${o.buyer.fullName} • Adres: ${o.shippingAddress} • Durum: <b>${o.status}</b></span>
                </div>
                <div style="display:flex; gap:8px;">
                    ${o.status === 'PENDING' ? `<button class="btn-outline" onclick="changeOrderStatus(${o.id}, 'SHIPPED')">Kargola</button>` : ''}
                    ${o.status !== 'DELIVERED' && o.status !== 'CANCELLED' ? `<button class="btn-primary" onclick="changeOrderStatus(${o.id}, 'DELIVERED')">Teslim Edildi</button>` : ''}
                </div>
            </div>
        `).join('') : '<p class="subtitle">Henüz satılan bir kitabınız yok.</p>';
    }

    if (tab === 'listings') {
        const res = await fetch(`/api/books/seller/${currentUser.ID}`);
        const books = await res.json();
        content.innerHTML = books.length ? books.map(b => `
            <div class="list-item-card">
                <div>
                    <strong>${b.title}</strong> (${b.author}) — ${b.price.toFixed(2)} TL<br>
                    <span class="subtitle">Kondisyon: ${b.conditionGrade} • Durum: ${b.sold ? 'Satıldı' : 'Yayında'}</span>
                </div>
                ${!b.sold ? `<button class="btn-danger" onclick="deleteMyBook(${b.id})">İlanı Sil</button>` : ''}
            </div>
        `).join('') : '<p class="subtitle">Henüz eklediğiniz bir ilan yok.</p>';
    }

    if (tab === 'reports') {
        const res = await fetch(`/api/damage-reports/buyer/${currentUser.ID}`);
        const reports = await res.json();
        content.innerHTML = reports.length ? reports.map(r => `
            <div class="list-item-card">
                <div>
                    <strong>Sipariş #${r.orderId} — ${r.bookTitle}</strong><br>
                    <span class="subtitle">${r.description} • Durum: <b>${r.status}</b></span>
                </div>
            </div>
        `).join('') : '<p class="subtitle">Oluşturulmuş hasar raporunuz bulunmuyor.</p>';
    }
}

async function changeOrderStatus(orderId, status) {
    const res = await fetch(`/api/orders/${orderId}/status?sellerId=${currentUser.ID}&status=${status}`, { method: 'PATCH' });
    if (res.ok) {
        showToast(`Sipariş durumu ${status} olarak güncellendi.`);
        switchDashboardTab('sales', document.querySelectorAll('.tab-btn')[1]);
    }
}

async function deleteMyBook(bookId) {
    const res = await fetch(`/api/books/${bookId}?sellerId=${currentUser.ID}`, { method: 'DELETE' });
    if (res.ok) {
        showToast('İlan silindi.');
        switchDashboardTab('listings', document.querySelectorAll('.tab-btn')[2]);
    }
}

function openDamageModal(orderId) {
    document.getElementById('damageOrderId').value = orderId;
    document.getElementById('damageModal').classList.remove('hidden');
}

function closeDamageModal() {
    document.getElementById('damageModal').classList.add('hidden');
}

async function submitDamageReport(event) {
    event.preventDefault();
    const orderId = parseInt(document.getElementById('damageOrderId').value);
    const description = document.getElementById('damageReportDesc').value.trim();
    const evidenceImageUrl = document.getElementById('damageEvidenceUrl').value.trim() || null;

    const res = await fetch(`/api/damage-reports?buyerId=${currentUser.ID}`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ orderId, description, evidenceImageUrl })
    });

    const data = await res.json();
    if (!res.ok) {
        showToast(data.message || 'Rapor oluşturulamadı.', true);
        return;
    }

    closeDamageModal();
    event.target.reset();
    showToast('Hasar raporunuz oluşturuldu!');
    switchDashboardTab('reports', document.querySelectorAll('.tab-btn')[3]);
}

function previewBookImage(event) {
    const file = event.target.files[0];
    if (!file) return;
    const previewBox = document.getElementById('imagePreviewBox');
    const previewImg = document.getElementById('imagePreview');
    previewImg.src = URL.createObjectURL(file);
    previewBox.style.display = 'block';
}