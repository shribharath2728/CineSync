// ═══════════════════════════════════════════
//  MyTicket — Frontend Application Logic
// ═══════════════════════════════════════════

let currentUser   = JSON.parse(localStorage.getItem('user')) || null;
let authToken     = localStorage.getItem('token') || null;
let currentMovie  = null;
let currentShow   = null;
let selectedSeats = [];
let allMovies     = [];
let prevView      = 'hero';
let useCredits    = false;
let creditsUsed   = 0;
let seatPollInterval = null;

async function fetchApi(url, options = {}) {
    if (!options.headers) options.headers = {};
    if (authToken) options.headers['Authorization'] = `Bearer ${authToken}`;
    if (!options.headers['Content-Type'] && options.body) options.headers['Content-Type'] = 'application/json';
    
    const res = await fetch(url, options);
    if (res.status === 401) {
        logout();
        throw new Error('Unauthorized');
    }
    return res;
}

function clearSeatPoll() { if (seatPollInterval) clearInterval(seatPollInterval); seatPollInterval = null; }

// ── Particle System ─────────────────────────
function spawnParticles() {
  const container = document.getElementById('particles');
  const emojis = ['🎬','🎥','🍿','🎭','⭐','🎞️','✨'];
  for (let i = 0; i < 30; i++) {
    const p = document.createElement('div');
    p.className = 'particle';
    const size = Math.random() * 14 + 8;
    p.style.cssText = `
      left: ${Math.random()*100}%;
      width: ${size}px; height: ${size}px;
      font-size: ${size}px;
      animation-duration: ${Math.random()*15+10}s;
      animation-delay: ${Math.random()*10}s;
      background: transparent;
    `;
    p.textContent = emojis[Math.floor(Math.random()*emojis.length)];
    container.appendChild(p);
  }
}
spawnParticles();

// ── Utilities ──────────────────────────────
function show(id)   { document.getElementById(id).style.display = 'block'; }
function hide(id)   { document.getElementById(id).style.display = 'none'; }
function toast(msg, type='info') {
  const t = document.getElementById('toast');
  t.textContent = (type==='error'?'❌ ':type==='ok'?'✅ ':'ℹ️ ') + msg;
  t.className = 'toast';
  setTimeout(()=>{ t.className = 'toast hidden'; }, 3000);
}

// ── Auth Modal ─────────────────────────────
function showAuthModal(tab='signin') {
  document.getElementById('auth-overlay').classList.remove('hidden');
  switchTab(tab);
}
function closeAuthModal() {
  document.getElementById('auth-overlay').classList.add('hidden');
}
function switchTab(tab) {
  document.getElementById('form-signin').style.display = tab==='signin'?'block':'none';
  document.getElementById('form-signup').style.display = tab==='signup'?'block':'none';
  document.querySelectorAll('.auth-tab').forEach(t => t.classList.remove('active'));
  document.getElementById('tab-'+tab)?.classList.add('active');
  document.getElementById('si-error').textContent = '';
  document.getElementById('su-error').textContent = '';
}

// ── Guest Browse ───────────────────────────
function guestBrowse() {
  closeAuthModal();
  showDashboard();
}

// ── Sign In ────────────────────────────────
async function login() {
  const username = document.getElementById('si-username').value.trim();
  const password = document.getElementById('si-password').value;
  if (!username || !password) { document.getElementById('si-error').textContent = 'Please fill all fields.'; return; }

  try {
    const res  = await fetch('/api/auth/login', { 
        method:'POST', 
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({username, password}) 
    });
    const data = await res.json();
    if (res.ok) {
      authToken   = data.token;
      currentUser = data.user;
      localStorage.setItem('token', authToken);
      localStorage.setItem('user', JSON.stringify(currentUser));
      
      closeAuthModal();
      updateNav();
      toast(`Welcome back, ${currentUser.username}! 🎬`, 'ok');
      showDashboard();
    } else {
      document.getElementById('si-error').textContent = data.error || 'Login failed.';
    }
  } catch { document.getElementById('si-error').textContent = 'Server error. Is the backend running?'; }
}

// ── Sign Up ────────────────────────────────
async function register() {
  const username = document.getElementById('su-username').value.trim();
  const email    = document.getElementById('su-email').value.trim();
  const password = document.getElementById('su-password').value;
  if (!username || !password) { document.getElementById('su-error').textContent = 'Username and password required.'; return; }
  if (password.length < 4)   { document.getElementById('su-error').textContent = 'Password must be at least 4 characters.'; return; }

  try {
    const res  = await fetch('/api/auth/register', { 
        method:'POST', 
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({username, email, password}) 
    });
    const data = await res.json();
    if (res.ok) {
      authToken   = data.token;
      currentUser = data.user;
      localStorage.setItem('token', authToken);
      localStorage.setItem('user', JSON.stringify(currentUser));
      
      closeAuthModal();
      updateNav();
      toast(`Account created! Welcome, ${currentUser.username} 🎉`, 'ok');
      showDashboard();
    } else {
      document.getElementById('su-error').textContent = data.error || 'Registration failed.';
    }
  } catch { document.getElementById('su-error').textContent = 'Server error.'; }
}

// ── Sign Out ───────────────────────────────
function logout() {
  currentUser = null;
  authToken   = null;
  localStorage.removeItem('token');
  localStorage.removeItem('user');
  updateNav();
  showHero();
  toast('Signed out successfully.', 'info');
}

// ── Nav ────────────────────────────────────
function updateNav() {
  if (currentUser) {
    document.getElementById('nav-user').style.display = 'inline';
    document.getElementById('nav-user').textContent = `👤 ${currentUser.username}`;
    document.getElementById('nav-credits').style.display = 'inline-block';
    document.getElementById('nav-credits').textContent = `💎 ${currentUser.cyber_credits || 0} CC`;
    document.getElementById('nav-mybookings').style.display = 'inline-block';
    if (currentUser.role === 'admin') document.getElementById('nav-admin').style.display = 'inline-block';
    else document.getElementById('nav-admin').style.display = 'none';
    document.getElementById('nav-logout').style.display   = 'inline-block';
    document.getElementById('nav-signin').style.display   = 'none';
  } else {
    document.getElementById('nav-user').style.display = 'none';
    document.getElementById('nav-credits').style.display = 'none';
    document.getElementById('nav-mybookings').style.display = 'none';
    document.getElementById('nav-admin').style.display = 'none';
    document.getElementById('nav-logout').style.display   = 'none';
    document.getElementById('nav-signin').style.display   = 'inline-block';
  }
}

// ── Views ──────────────────────────────────
function showHero() {
  clearSeatPoll();
  show('hero'); hide('dashboard'); hide('booking-view'); hide('mybookings-view'); hide('admin-view'); prevView = 'hero';
}
async function showDashboard() {
  clearSeatPoll();
  hide('hero'); show('dashboard'); hide('booking-view'); hide('mybookings-view'); hide('admin-view'); prevView='dashboard';
  await loadMovies();
}
function goBack() {
  clearSeatPoll();
  if (prevView === 'hero') showHero(); else showDashboard();
}

// ── Movies ─────────────────────────────────
async function loadMovies() {
  const grid = document.getElementById('movie-grid');
  grid.innerHTML = `<div class="skeleton" style="aspect-ratio:2/3;border-radius:14px"></div>`.repeat(8);

  try {
    const res = await fetchApi('/api/movies');
    allMovies  = await res.json();
    renderMovies(allMovies);
  } catch {
    grid.innerHTML = '<p style="color:var(--muted);">Could not load movies. Is the backend running?</p>';
  }
}

function renderMovies(movies) {
  const emojis = {'Action':'🦸','Sci-Fi':'🚀','Horror':'👻','Comedy':'😂','Drama':'🎭','Animation':'🎨','War':'⚔️','Sports':'🏎️','Fantasy':'🧙','Historical':'🏛️'};
  const grid = document.getElementById('movie-grid');
  grid.innerHTML = '';
  movies.forEach((m, i) => {
    const genre0 = m.genre ? m.genre.split('/')[0] : '';
    const emoji  = emojis[genre0] || '🎬';
    const card   = document.createElement('div');
    card.className = 'movie-card';
    card.style.animationDelay = (i*0.05)+'s';
    card.dataset.lang = (m.language||'').toLowerCase();

    card.innerHTML = `
      <div class="poster-wrap">
        ${m.poster_url
          ? `<img class="poster-img" src="${m.poster_url}" alt="${m.title}" onerror="this.parentNode.innerHTML=fallbackPoster('${emoji}','${m.title.replace(/'/g,"\\'")}','${m.language}')"/>`
          : fallbackPoster(emoji, m.title, m.language)}
        <span class="movie-lang-tag">${m.language}</span>
        <div class="poster-overlay">
          <button class="poster-btn">Book Now</button>
        </div>
      </div>
      <div class="card-info">
        <div class="card-title">${m.title}</div>
        <div class="card-genre">${m.genre}</div>
        <div class="card-rating">⭐ ${m.rating}</div>
      </div>`;
    card.onclick = () => showBookingView(m);
    grid.appendChild(card);
  });
}

function fallbackPoster(emoji, title, lang) {
  return `<div class="poster-fallback"><div class="movie-emoji">${emoji}</div><div style="font-weight:700;font-size:.85rem;line-height:1.3;">${title}</div><div style="font-size:.75rem;color:var(--blue)">${lang}</div></div>`;
}

function filterMovies(lang, el) {
  document.querySelectorAll('.pill').forEach(p => p.classList.remove('active'));
  el.classList.add('active');
  const filtered = lang === 'all' ? allMovies : allMovies.filter(m => (m.language||'').toLowerCase() === lang);
  renderMovies(filtered);
}

// ── Booking View ───────────────────────────
async function showBookingView(movie) {
  currentMovie  = movie;
  currentShow   = null;
  selectedSeats = [];
  useCredits    = false;
  creditsUsed   = 0;
  if(document.getElementById('use-credits-toggle')) document.getElementById('use-credits-toggle').checked = false;
  
  prevView      = 'dashboard';
  hide('hero'); hide('dashboard'); hide('mybookings-view'); show('booking-view');
  hide('seat-section');

  // Show directly without trailer
  // Movie hero
  document.getElementById('bv-poster').src    = movie.poster_url || '';
  document.getElementById('bv-poster').style.display = movie.poster_url ? 'block' : 'none';
  document.getElementById('bv-title').textContent    = movie.title;
  document.getElementById('bv-lang').textContent     = movie.language;
  document.getElementById('bv-genre').textContent    = `🎭 ${movie.genre}`;
  document.getElementById('bv-dur').textContent      = `⏱ ${movie.duration} min`;
  document.getElementById('bv-rating').textContent   = `⭐ ${movie.rating}`;
  document.getElementById('bv-desc').textContent     = movie.description;

  // Load shows
  const showList = document.getElementById('show-list');
  showList.innerHTML = '<div class="skeleton" style="width:190px;height:90px;border-radius:12px"></div>'.repeat(4);
  try {
    const res   = await fetchApi(`/api/shows?movie_id=${movie.movie_id}`);
    const shows = await res.json();
    showList.innerHTML = '';
    if (!shows.length) { showList.innerHTML='<p style="color:var(--muted);">No shows available.</p>'; return; }
    shows.forEach(s => {
      const card = document.createElement('div');
      card.className = 'show-card';
      card.innerHTML = `
        <div class="show-time">${s.show_time}</div>
        <div class="show-date">📅 ${formatDate(s.show_date)}</div>
        <div class="show-price">₹${s.price}</div>`;
      card.onclick = () => selectShow(s, card);
      showList.appendChild(card);
    });
  } catch { showList.innerHTML = '<p style="color:var(--muted);">Error loading shows.</p>'; }
}

async function selectShow(showData, el) {
  clearSeatPoll();
  currentShow   = showData;
  selectedSeats = [];
  document.querySelectorAll('.show-card').forEach(c => c.classList.remove('active'));
  el.classList.add('active');
  show('seat-section');
  
  if (currentShow.show_time.includes("09:00") && currentShow.price > 250) document.getElementById('surge-indicator').style.display = 'block';
  else document.getElementById('surge-indicator').style.display = 'none';
  
  if (currentShow.show_time.includes("10:00")) document.getElementById('discount-indicator').style.display = 'block';
  else document.getElementById('discount-indicator').style.display = 'none';

  updateSummary();

  document.getElementById('theatre-name-disp').textContent = showData.theatre_name;
  document.getElementById('screen-name-disp').textContent  = showData.screen;

  await reloadSeats();
  seatPollInterval = setInterval(reloadSeats, 2000);
  initHologram();
}

function initHologram() {
  const seatSection = document.getElementById('seat-section');
  const wrapper = document.querySelector('.isometric-wrapper');
  if(!wrapper || !seatSection) return;
  
  // Make transitions fluid for mouse movement
  wrapper.style.transition = 'transform 0.1s linear';
  
  seatSection.onmousemove = (e) => {
    const rect = seatSection.getBoundingClientRect();
    const x = e.clientX - rect.left - rect.width / 2;
    const y = e.clientY - rect.top - rect.height / 2;
    
    // Dynamic Hologram Rotation!
    const rotX = 25 - (y / rect.height) * 20; // Tilt up/down
    const rotZ = (x / rect.width) * 15; // Subtle spin left/right
    
    wrapper.style.transform = `rotateX(${rotX}deg) rotateZ(${rotZ}deg)`;
  };
  
  seatSection.onmouseleave = () => {
    wrapper.style.transition = 'transform 1s cubic-bezier(0.175, 0.885, 0.32, 1.275)';
    wrapper.style.transform = `rotateX(25deg) rotateZ(0deg)`;
    setTimeout(() => { wrapper.style.transition = 'transform 0.1s linear'; }, 1000);
  };
}

async function reloadSeats() {
  try {
    const res   = await fetchApi(`/api/seats?show_id=${currentShow.show_id}`);
    const seats = await res.json();
    renderSeats(seats);
  } catch (e) { console.error('Error reloading seats'); }
}

function renderSeats(seats) {
  const grid = document.getElementById('seat-grid');
  grid.innerHTML = '';
  seats.forEach(s => {
    const div = document.createElement('div');
    
    let c = '';
    if (s.is_booked) c = 'booked';
    else if (s.is_locked) {
      if (currentUser && s.locked_user_id === currentUser.user_id) c = 'selected';
      else c = 'locked';
    }
    
    if (selectedSeats.includes(s.seat_number) && c !== 'booked' && c !== 'locked') c = 'selected';
    
    div.className = `seat ${c}`;
    div.title = s.seat_number;
    div.textContent = s.seat_number;
    if (c !== 'booked' && c !== 'locked') div.onclick = () => toggleSeat(s.seat_number, div);
    grid.appendChild(div);
  });
}

async function toggleSeat(num, el) {
  if (!currentUser) { showAuthModal('signin'); return; }
  const idx = selectedSeats.indexOf(num);
  
  if (idx > -1) {
    await fetchApi('/api/unlock_seat', { method:'POST', body: JSON.stringify({show_id: currentShow.show_id, seat_number: num, user_id: currentUser.user_id}) });
    selectedSeats.splice(idx,1); 
    el.classList.remove('selected');
  } else {
    const res = await fetchApi('/api/lock_seat', { method:'POST', body: JSON.stringify({show_id: currentShow.show_id, seat_number: num, user_id: currentUser.user_id}) });
    if (res.ok) {
      selectedSeats.push(num);
      el.classList.add('selected');
    } else {
      toast('Seat is locked by another user! Try later.', 'error');
      reloadSeats();
      return;
    }
  }
  updateSummary();
}

function toggleCredits() {
  useCredits = document.getElementById('use-credits-toggle').checked;
  updateSummary();
}

function updateSummary() {
  let subtotal = selectedSeats.length * (currentShow ? currentShow.price : 0);
  document.getElementById('sum-seats').textContent = selectedSeats.length ? selectedSeats.join(', ') : '—';
  
  if (currentUser && (currentUser.cyber_credits || 0) > 0 && subtotal > 0) {
    document.getElementById('credits-toggle-container').style.display = 'flex';
    let maxUsable = Math.min(currentUser.cyber_credits, subtotal);
    document.getElementById('credits-discount-amt').textContent = `₹${maxUsable}`;
    creditsUsed = useCredits ? maxUsable : 0;
  } else {
    document.getElementById('credits-toggle-container').style.display = 'none';
    creditsUsed = 0;
  }
  
  let total = subtotal - creditsUsed;
  document.getElementById('sum-total').textContent = `₹${total}`;
}

// ── Razorpay Payment Gateway (Simulated) ─────────────
async function openRazorpayCheckout() {
  if (!currentUser) { showAuthModal('signin'); toast('Please sign in to book!','error'); return; }
  if (!selectedSeats.length) { toast('Select at least one seat!','error'); return; }

  const totalAmount = (selectedSeats.length * currentShow.price) - creditsUsed;
  
  try {
      // 0. Get Razorpay Config
      const configRes = await fetchApi('/api/payments/config');
      const configData = await configRes.json();
      const rzpKey = configData.key_id;

      // 1. Create Order in Backend
      const orderRes = await fetchApi('/api/payments/create-order', {
          method: 'POST',
          body: JSON.stringify({ amount: totalAmount, currency: 'INR' })
      });
      const orderData = await orderRes.json();
      
      // 2. Open Razorpay Checkout
      const options = {
          "key": rzpKey, 
          "amount": totalAmount * 100,
          "currency": "INR",
          "name": "CineSync",
          "description": `Booking for ${currentMovie.title}`,
          "order_id": orderData.order_id,
          "handler": async function (response) {
              // 3. Verify Payment and Book
              await verifyAndBook(response, totalAmount);
          },
          "prefill": {
              "name": currentUser.username,
              "email": currentUser.email
          },
          "theme": { "color": "#00f0ff" }
      };

      if (orderData.order_id.startsWith('order_simulated')) {
          toast('Keys missing. Simulating payment...', 'info');
          setTimeout(() => {
              verifyAndBook({
                  razorpay_order_id: orderData.order_id,
                  razorpay_payment_id: 'pay_simulated_' + Date.now(),
                  razorpay_signature: 'sig_simulated'
              }, totalAmount);
          }, 1500);
      } else {
          const rzp1 = new Razorpay(options);
          rzp1.open();
      }
  } catch (err) {
      toast('Failed to initialize payment', 'error');
  }
}

async function verifyAndBook(rzpResponse, finalAmount) {
    try {
        const verifyRes = await fetchApi('/api/payments/verify-payment', {
            method: 'POST',
            body: JSON.stringify(rzpResponse)
        });
        
        if (verifyRes.ok) {
            // 4. Book the ticket
            const payload = {
                user_id:      currentUser.user_id,
                show_id:      currentShow.show_id,
                seat_numbers: selectedSeats.join(','),
                total_price:  selectedSeats.length * currentShow.price,
                credits_used: creditsUsed
            };
            
            const bookRes = await fetchApi('/api/book', { method:'POST', body: JSON.stringify(payload) });
            if (bookRes.ok) {
                const jsonData = await bookRes.json();
                currentUser.cyber_credits = (currentUser.cyber_credits || 0) - creditsUsed + jsonData.credits_earned;
                localStorage.setItem('user', JSON.stringify(currentUser));
                updateNav();

                const qrContainer = document.getElementById('qrcode-container');
                qrContainer.innerHTML = '';
                new QRCode(qrContainer, {
                    text: `CineSync|${Date.now()}|${currentUser.username}|${currentMovie.title}|Seats:${selectedSeats.join(',')}`,
                    width: 150, height: 150, colorDark : "#030613", colorLight : "#00f0ff"
                });

                document.getElementById('ticket-info').innerHTML = `
                  <strong>Movie:</strong> ${currentMovie.title}<br>
                  <strong>Date:</strong> ${formatDate(currentShow.show_date)}<br>
                  <strong>Time:</strong> ${currentShow.show_time}<br>
                  <strong>Theatre:</strong> ${currentShow.theatre_name}<br>
                  <strong>Screen:</strong> ${currentShow.screen}<br>
                  <strong>Seats:</strong> ${selectedSeats.join(', ')}<br>
                  <strong>Amount Paid:</strong> ₹${finalAmount}<br>
                  <strong style="color:var(--accent);">Credits Earned:</strong> +${jsonData.credits_earned || 0} CC`;
                document.getElementById('success-overlay').classList.remove('hidden');
            } else {
                toast('Booking failed after payment!', 'error');
            }
        } else {
            toast('Payment verification failed!', 'error');
        }
    } catch (err) {
        toast('Error processing payment', 'error');
    }
}

function closeSuccessModal() {
  document.getElementById('success-overlay').classList.add('hidden');
  showDashboard();
}

// ── My Bookings ────────────────────────────
async function showMyBookings() {
  hide('hero'); hide('dashboard'); hide('booking-view'); show('mybookings-view');
  const list = document.getElementById('bookings-list');
  list.innerHTML = '<div class="skeleton" style="height:100px;border-radius:14px"></div>'.repeat(3);
  try {
    const res  = await fetchApi(`/api/mybookings?user_id=${currentUser.user_id}`);
    const data = await res.json();
    list.innerHTML = '';
    if (!data.length) { list.innerHTML = '<p style="color:var(--muted)">No bookings yet.</p>'; return; }
    data.forEach(b => {
      const card = document.createElement('div');
      card.className = 'booking-card glass-card';
      card.innerHTML = `
        <div>
          <div class="booking-movie">${b.show.movie.title}</div>
          <div class="booking-details">
            📅 ${formatDate(b.show.show_date)} &nbsp;⏱ ${b.show.show_time}<br>
            🏛️ ${b.show.theatre_name} · ${b.show.screen}<br>
            💺 ${b.seat_numbers}
          </div>
        </div>
        <div class="booking-price">₹${b.total_price}</div>`;
      list.appendChild(card);
    });
  } catch { list.innerHTML = '<p style="color:var(--muted)">Error loading bookings.</p>'; }
}

// ── Admin Dashboard ──────────────────────────
let adminCharts = [];

async function showAdminDashboard() {
  clearSeatPoll();
  hide('hero'); hide('dashboard'); hide('booking-view'); hide('mybookings-view'); show('admin-view');
  
  try {
    const res = await fetchApi('/api/admin/stats');
    const data = await res.json();
    
    document.getElementById('stat-rev').textContent = `₹${data.total_revenue || 0}`;
    document.getElementById('stat-bks').textContent = data.total_bookings || 0;
    document.getElementById('stat-users').textContent = data.total_users || 0;
    document.getElementById('stat-credits').textContent = `${data.total_credits || 0} CC`;
    
    // Clear old charts
    adminCharts.forEach(c => c.destroy());
    adminCharts = [];
    
    // Bar Chart
    const revCtx = document.getElementById('revenueChart').getContext('2d');
    adminCharts.push(new Chart(revCtx, {
      type: 'bar',
      data: {
        labels: data.top_theatres.map(t => t.name),
        datasets: [{
          label: 'Bookings per Theatre',
          data: data.top_theatres.map(t => t.count),
          backgroundColor: '#00e5ff',
          borderRadius: 6
        }]
      },
      options: {
        responsive: true,
        plugins: { legend: { labels: { color: '#e8f0f2' } } },
        scales: {
          x: { ticks: { color: '#788f9e' }, grid: { color: 'rgba(255,255,255,0.05)' } },
          y: { ticks: { color: '#788f9e' }, grid: { color: 'rgba(255,255,255,0.05)' } }
        }
      }
    }));
    
    // Doughnut
    const thCtx = document.getElementById('theatreChart').getContext('2d');
    adminCharts.push(new Chart(thCtx, {
      type: 'doughnut',
      data: {
        labels: ['Users', 'Active Credits/100', 'Total Bookings'],
        datasets: [{
          data: [data.total_users, (data.total_credits || 0)/100, data.total_bookings],
          backgroundColor: ['#00e5ff', '#b200ff', '#ff007f'],
          borderWidth: 0
        }]
      },
      options: {
        responsive: true,
        plugins: { legend: { position: 'right', labels: { color: '#e8f0f2' } } }
      }
    }));
    
  } catch (err) {
    toast('Error loading admin stats', 'error');
  }
}

// ── Helpers ────────────────────────────────
function formatDate(d) {
  const date = new Date(d);
  return date.toLocaleDateString('en-IN', { weekday:'short', day:'numeric', month:'short', year:'numeric' });
}

function switchRzpMethod(method, el) {
  document.querySelectorAll('.rzp-method').forEach(e => e.classList.remove('active'));
  el.classList.add('active');
  document.getElementById('rzp-card-ui').style.display = 'none';
  document.getElementById('rzp-upi-ui').style.display = 'none';
  document.getElementById('rzp-net-ui').style.display = 'none';
  document.getElementById('rzp-' + method + '-ui').style.display = 'flex';
  if (method === 'upi') document.getElementById('rzp-' + method + '-ui').style.flexDirection = 'column';
}

// Keyboard close
document.addEventListener('keydown', e => { if (e.key==='Escape') { closeAuthModal(); closeSuccessModal(); } });

// ── Admin Panel: Tab Switching ──────────────────
function switchAdminTab(tab, el) {
  document.querySelectorAll('.admin-tab').forEach(t => t.classList.remove('active'));
  el.classList.add('active');
  document.getElementById('admin-analytics-tab').style.display = 'none';
  document.getElementById('admin-movies-tab').style.display = 'none';
  document.getElementById('admin-shows-tab').style.display = 'none';
  document.getElementById(`admin-${tab}-tab`).style.display = 'block';

  if (tab === 'movies') loadAdminMovieList();
  if (tab === 'shows') populateMovieDropdown();
}

// ── Admin Panel: Add Movie ──────────────────────
async function adminAddMovie() {
  const title    = document.getElementById('am-title').value.trim();
  const genre    = document.getElementById('am-genre').value.trim();
  const duration = parseInt(document.getElementById('am-duration').value) || 0;
  const language = document.getElementById('am-language').value.trim();
  const rating   = document.getElementById('am-rating').value.trim();
  const poster   = document.getElementById('am-poster').value.trim();
  const desc     = document.getElementById('am-desc').value.trim();
  const trailer  = document.getElementById('am-trailer').value.trim();
  const status   = document.getElementById('am-status');

  if (!title) { status.textContent = 'Movie title is required.'; status.className = 'form-error'; return; }

  try {
    const res = await fetchApi('/api/admin/movies', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        title, genre, duration, language, rating,
        poster_url: poster, description: desc, trailer_id: trailer
      })
    });
    const data = await res.json();
    if (res.ok) {
      status.textContent = `✅ "${title}" added successfully!`;
      status.className = 'form-error form-success';
      // Clear form
      ['am-title','am-genre','am-duration','am-language','am-rating','am-poster','am-desc','am-trailer']
        .forEach(id => document.getElementById(id).value = '');
      toast(`Movie "${title}" added! 🎬`, 'ok');
      loadAdminMovieList();
    } else {
      status.textContent = data.error || 'Failed to add movie.';
      status.className = 'form-error';
    }
  } catch (e) {
    status.textContent = 'Server error: ' + e.message;
    status.className = 'form-error';
  }
}

// ── Admin Panel: Load Movie List ────────────────
async function loadAdminMovieList() {
  const list = document.getElementById('admin-movie-list');
  list.innerHTML = '<div class="skeleton" style="height:70px;border-radius:14px"></div>'.repeat(4);
  try {
    const res = await fetchApi('/api/movies');
    const movies = await res.json();
    list.innerHTML = '';
    if (!movies.length) { list.innerHTML = '<p style="color:var(--muted)">No movies in the database.</p>'; return; }
    movies.forEach(m => {
      const card = document.createElement('div');
      card.className = 'admin-movie-card';
      card.innerHTML = `
        <div class="admin-movie-info">
          <h4>${m.title}</h4>
          <p>${m.language || ''} · ${m.genre || ''} · ${m.duration || 0} min</p>
        </div>
        <button class="btn-delete" onclick="adminDeleteMovie(${m.movie_id}, '${m.title.replace(/'/g,"\\'")}')">🗑 Delete</button>`;
      list.appendChild(card);
    });
  } catch { list.innerHTML = '<p style="color:var(--muted)">Error loading movies.</p>'; }
}

// ── Admin Panel: Delete Movie ───────────────────
async function adminDeleteMovie(movieId, title) {
  if (!confirm(`Are you sure you want to delete "${title}"? This will also remove all its shows and seats.`)) return;
  try {
    const res = await fetchApi(`/api/admin/movies/${movieId}`, { method: 'DELETE' });
    if (res.ok) {
      toast(`"${title}" deleted successfully 🗑`, 'ok');
      loadAdminMovieList();
    } else {
      const data = await res.json();
      toast(data.error || 'Failed to delete movie', 'error');
    }
  } catch { toast('Server error while deleting movie', 'error'); }
}

// ── Admin Panel: Populate Movie Dropdown ────────
async function populateMovieDropdown() {
  const select = document.getElementById('as-movie');
  select.innerHTML = '<option value="">Loading...</option>';
  try {
    const res = await fetchApi('/api/movies');
    const movies = await res.json();
    select.innerHTML = '<option value="">-- Select a Movie --</option>';
    movies.forEach(m => {
      const opt = document.createElement('option');
      opt.value = m.movie_id;
      opt.textContent = `${m.title} (${m.language || 'N/A'})`;
      select.appendChild(opt);
    });
  } catch { select.innerHTML = '<option value="">Error loading movies</option>'; }
}

// ── Admin Panel: Schedule Show ──────────────────
async function adminScheduleShow() {
  const movieId  = document.getElementById('as-movie').value;
  const theatre  = document.getElementById('as-theatre').value.trim();
  const screen   = document.getElementById('as-screen').value.trim() || 'Screen 1';
  const date     = document.getElementById('as-date').value;
  const time     = document.getElementById('as-time').value;
  const price    = parseFloat(document.getElementById('as-price').value) || 0;
  const status   = document.getElementById('as-status');

  if (!movieId) { status.textContent = 'Please select a movie.'; status.className = 'form-error'; return; }
  if (!theatre) { status.textContent = 'Theatre name is required.'; status.className = 'form-error'; return; }
  if (!date)    { status.textContent = 'Show date is required.'; status.className = 'form-error'; return; }
  if (price <= 0) { status.textContent = 'Ticket price must be greater than 0.'; status.className = 'form-error'; return; }

  try {
    const res = await fetchApi('/api/admin/shows', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        movie_id: parseInt(movieId),
        theatre_name: theatre,
        screen: screen,
        show_date: date,
        show_time: time,
        price: price
      })
    });
    const data = await res.json();
    if (res.ok) {
      status.textContent = `✅ Show scheduled! 60 seats generated automatically.`;
      status.className = 'form-error form-success';
      toast('Show scheduled with 60 seats! 🎭', 'ok');
      // Reset some fields
      document.getElementById('as-theatre').value = '';
      document.getElementById('as-date').value = '';
    } else {
      status.textContent = data.error || 'Failed to schedule show.';
      status.className = 'form-error';
    }
  } catch (e) {
    status.textContent = 'Server error: ' + e.message;
    status.className = 'form-error';
  }
}

