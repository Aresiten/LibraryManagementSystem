const API = '/api';

const translations = {
  en: {
    'app.title': 'Library Management System',
    'app.subtitle': 'Frontend microservice for all backend functions',
    'language.label': 'Language',
    'actions.refreshAll': 'Refresh All',
    'actions.clearOutput': 'Clear Output',
    'actions.loadBooks': 'Load Books',
    'actions.loadMembers': 'Load Members',
    'actions.loadLoans': 'Load Loans',
    'actions.loadUsers': 'Load Users',
    'actions.getById': 'Get by ID',
    'actions.delete': 'Delete',
    'actions.search': 'Search',
    'books.title': 'Books',
    'books.create': 'Create Book',
    'books.update': 'Update Book',
    'books.available': 'Available Books',
    'members.title': 'Members',
    'members.create': 'Create Member',
    'members.update': 'Update Member',
    'loans.title': 'Loans',
    'loans.issue': 'Issue Loan',
    'loans.return': 'Return Loan',
    'loans.all': 'All Loans',
    'loans.active': 'Active Loans',
    'loans.overdue': 'Overdue Loans',
    'users.title': 'Users and Authentication',
    'users.login': 'Login',
    'users.register': 'Register User',
    'users.changePassword': 'Change Password',
    'users.delete': 'Delete User',
    'notifications.title': 'Notifications',
    'notifications.send': 'Send Email',
    'exports.title': 'Exports',
    'exports.download': 'Download Export',
    'output.title': 'Output',
    'fields.title': 'Title',
    'fields.author': 'Author',
    'fields.isbn': 'ISBN',
    'fields.genre': 'Genre',
    'fields.publishedDate': 'Published date',
    'fields.availableCopies': 'Available copies',
    'fields.totalCopies': 'Total copies',
    'fields.bookId': 'Book ID',
    'fields.searchKeyword': 'Search keyword',
    'fields.fullName': 'Full name',
    'fields.email': 'Email',
    'fields.phone': 'Phone',
    'fields.registrationDate': 'Registration date',
    'fields.memberId': 'Member ID',
    'fields.searchName': 'Search name',
    'fields.dueDate': 'Due date',
    'fields.loanId': 'Loan ID',
    'fields.username': 'Username',
    'fields.password': 'Password',
    'fields.userId': 'User ID',
    'fields.newPassword': 'New password',
    'fields.toEmail': 'To email',
    'fields.subject': 'Subject',
    'fields.body': 'Body',
    'messages.success': 'Request completed successfully.',
    'messages.failed': 'Request failed',
    'messages.noData': 'No data.',
    'errors.NETWORK_ERROR': 'Cannot reach the server. Check that the containers are running.',
    'errors.VALIDATION_ERROR': 'Please check the entered data.',
    'errors.NOT_FOUND': 'The requested resource was not found.',
    'errors.BUSINESS_RULE_VIOLATION': 'The operation cannot be completed because of a business rule.',
    'errors.SERVICE_UNAVAILABLE': 'A required service is temporarily unavailable.',
    'errors.DOWNSTREAM_SERVICE_ERROR': 'A backend service returned an error.',
    'errors.INTERNAL_SERVER_ERROR': 'A server error occurred. Please try again later.',
    'errors.REQUEST_FAILED': 'The request could not be completed.',
    'errors.BAD_REQUEST': 'The request is invalid.',
    'errors.UNKNOWN': 'An unexpected error occurred.'
  },
  ro: {
    'app.title': 'Sistem de administrare a bibliotecii',
    'app.subtitle': 'Microserviciu frontend pentru toate funcțiile backend',
    'language.label': 'Limbă',
    'actions.refreshAll': 'Reîncarcă tot',
    'actions.clearOutput': 'Curăță rezultatele',
    'actions.loadBooks': 'Încarcă cărți',
    'actions.loadMembers': 'Încarcă membri',
    'actions.loadLoans': 'Încarcă împrumuturi',
    'actions.loadUsers': 'Încarcă utilizatori',
    'actions.getById': 'Caută după ID',
    'actions.delete': 'Șterge',
    'actions.search': 'Caută',
    'books.title': 'Cărți',
    'books.create': 'Creează carte',
    'books.update': 'Actualizează carte',
    'books.available': 'Cărți disponibile',
    'members.title': 'Membri',
    'members.create': 'Creează membru',
    'members.update': 'Actualizează membru',
    'loans.title': 'Împrumuturi',
    'loans.issue': 'Creează împrumut',
    'loans.return': 'Returnează împrumut',
    'loans.all': 'Toate împrumuturile',
    'loans.active': 'Împrumuturi active',
    'loans.overdue': 'Împrumuturi întârziate',
    'users.title': 'Utilizatori și autentificare',
    'users.login': 'Autentificare',
    'users.register': 'Înregistrează utilizator',
    'users.changePassword': 'Schimbă parola',
    'users.delete': 'Șterge utilizator',
    'notifications.title': 'Notificări',
    'notifications.send': 'Trimite email',
    'exports.title': 'Exporturi',
    'exports.download': 'Descarcă export',
    'output.title': 'Rezultate',
    'fields.title': 'Titlu',
    'fields.author': 'Autor',
    'fields.isbn': 'ISBN',
    'fields.genre': 'Gen',
    'fields.publishedDate': 'Data publicării',
    'fields.availableCopies': 'Exemplare disponibile',
    'fields.totalCopies': 'Total exemplare',
    'fields.bookId': 'ID carte',
    'fields.searchKeyword': 'Cuvânt de căutare',
    'fields.fullName': 'Nume complet',
    'fields.email': 'Email',
    'fields.phone': 'Telefon',
    'fields.registrationDate': 'Data înregistrării',
    'fields.memberId': 'ID membru',
    'fields.searchName': 'Caută nume',
    'fields.dueDate': 'Data scadentă',
    'fields.loanId': 'ID împrumut',
    'fields.username': 'Nume utilizator',
    'fields.password': 'Parolă',
    'fields.userId': 'ID utilizator',
    'fields.newPassword': 'Parolă nouă',
    'fields.toEmail': 'Email destinatar',
    'fields.subject': 'Subiect',
    'fields.body': 'Conținut',
    'messages.success': 'Cererea a fost finalizată cu succes.',
    'messages.failed': 'Cererea a eșuat',
    'messages.noData': 'Nu există date.',
    'errors.NETWORK_ERROR': 'Serverul nu poate fi contactat. Verifică dacă toate containerele rulează.',
    'errors.VALIDATION_ERROR': 'Verifică datele introduse.',
    'errors.NOT_FOUND': 'Resursa cerută nu a fost găsită.',
    'errors.BUSINESS_RULE_VIOLATION': 'Operația nu poate fi finalizată din cauza unei reguli de business.',
    'errors.SERVICE_UNAVAILABLE': 'Un serviciu necesar este indisponibil temporar.',
    'errors.DOWNSTREAM_SERVICE_ERROR': 'Un serviciu backend a returnat o eroare.',
    'errors.INTERNAL_SERVER_ERROR': 'A apărut o eroare pe server. Încearcă din nou mai târziu.',
    'errors.REQUEST_FAILED': 'Cererea nu a putut fi finalizată.',
    'errors.BAD_REQUEST': 'Cererea este invalidă.',
    'errors.UNKNOWN': 'A apărut o eroare neașteptată.'
  }
};

let currentLanguage = localStorage.getItem('language') || 'en';

function t(key) {
  return translations[currentLanguage][key] || translations.en[key] || key;
}
function byId(id) { return document.getElementById(id); }

function applyTranslations() {
  document.documentElement.lang = currentLanguage;
  const select = byId('languageSelect');
  if (select) select.value = currentLanguage;
  document.querySelectorAll('[data-i18n]').forEach(el => { el.textContent = t(el.dataset.i18n); });
  document.querySelectorAll('[data-i18n-placeholder]').forEach(el => { el.placeholder = t(el.dataset.i18nPlaceholder); });
}

function setLanguage(language) {
  currentLanguage = language;
  localStorage.setItem('language', language);
  applyTranslations();
}

function showAlert(type, message, errorCode) {
  const alert = byId('alert');
  alert.className = `alert ${type}`;
  alert.textContent = errorCode ? `${message} (${errorCode})` : message;
}
function clearAlert() {
  const alert = byId('alert');
  alert.className = 'alert hidden';
  alert.textContent = '';
}
function log(title, data) {
  const output = byId('output');
  const text = typeof data === 'string' ? data : JSON.stringify(data, null, 2);
  output.textContent = `[${new Date().toLocaleTimeString()}] ${title}\n${text}\n\n` + output.textContent;
}
function clearOutput() { byId('output').textContent = ''; clearAlert(); }
function formJson(form) {
  const data = Object.fromEntries(new FormData(form).entries());
  Object.keys(data).forEach(k => {
    if (data[k] === '') delete data[k];
    else if (['id','bookId','memberId','availableCopies','totalCopies'].includes(k)) data[k] = Number(data[k]);
  });
  return data;
}

class AppError extends Error {
  constructor(message, errorCode, status, details) {
    super(message);
    this.errorCode = errorCode || 'UNKNOWN';
    this.status = status;
    this.details = details;
  }
}

function friendlyErrorMessage(error) {
  const fallback = t(`errors.${error.errorCode}`) || t('errors.UNKNOWN');
  if (error.message && error.message !== error.errorCode) {
    return `${fallback} ${error.message}`;
  }
  return fallback;
}

async function request(path, options = {}) {
  let response;
  try {
    response = await fetch(API + path, {
      headers: { 'Content-Type': 'application/json', ...(options.headers || {}) },
      ...options
    });
  } catch (error) {
    throw new AppError('Network error', 'NETWORK_ERROR', 0, error.message);
  }

  const contentType = response.headers.get('content-type') || '';
  let body = null;
  try {
    if (contentType.includes('application/json')) body = await response.json();
    else body = await response.text();
  } catch (_) {
    body = null;
  }

  if (!response.ok) {
    if (body && typeof body === 'object') {
      throw new AppError(body.message || response.statusText, body.errorCode || 'REQUEST_FAILED', response.status, body);
    }
    throw new AppError(typeof body === 'string' && body ? body : response.statusText, 'REQUEST_FAILED', response.status, body);
  }
  return body;
}

async function safe(title, fn) {
  try {
    clearAlert();
    const data = await fn();
    log(title, data || 'OK');
    showAlert('success', t('messages.success'));
    return data;
  } catch (error) {
    const message = error instanceof AppError ? friendlyErrorMessage(error) : t('errors.UNKNOWN');
    showAlert('error', message, error.errorCode);
    log(`${title} ${t('messages.failed')}`, {
      message,
      errorCode: error.errorCode || 'UNKNOWN',
      status: error.status || null,
      timestamp: new Date().toISOString()
    });
    return null;
  }
}
function renderTable(elementId, rows) {
  const el = byId(elementId);
  if (!Array.isArray(rows)) rows = rows ? [rows] : [];
  if (rows.length === 0) { el.innerHTML = `<p>${t('messages.noData')}</p>`; return; }
  const keys = Array.from(rows.reduce((set, row) => {
    Object.keys(row || {}).forEach(k => set.add(k));
    return set;
  }, new Set()));
  el.innerHTML = `<table><thead><tr>${keys.map(k => `<th>${k}</th>`).join('')}</tr></thead><tbody>` +
    rows.map(row => `<tr>${keys.map(k => `<td>${row?.[k] ?? ''}</td>`).join('')}</tr>`).join('') +
    '</tbody></table>';
}

async function refreshAll() { await loadBooks(); await loadMembers(); await loadLoans(); await loadUsers(); }

async function loadBooks() {
  const data = await safe('GET /api/books', () => request('/books'));
  if (data) renderTable('booksTable', data);
}
async function getBookById() {
  const id = byId('bookId').value;
  const data = await safe(`GET /api/books/${id}`, () => request(`/books/${id}`));
  if (data) renderTable('booksTable', data);
}
async function searchBooks() {
  const keyword = encodeURIComponent(byId('bookSearch').value);
  const data = await safe(`GET /api/books/search?keyword=${keyword}`, () => request(`/books/search?keyword=${keyword}`));
  if (data) renderTable('booksTable', data);
}
async function loadAvailableBooks() {
  const data = await safe('GET /api/books/available', () => request('/books/available'));
  if (data) renderTable('booksTable', data);
}
async function createBook(event) {
  event.preventDefault();
  const data = await safe('POST /api/books', () => request('/books', { method: 'POST', body: JSON.stringify(formJson(event.target)) }));
  if (data) { event.target.reset(); await loadBooks(); }
}
async function updateBook(event) {
  event.preventDefault();
  const body = formJson(event.target);
  const id = body.id; delete body.id;
  const data = await safe(`PUT /api/books/${id}`, () => request(`/books/${id}`, { method: 'PUT', body: JSON.stringify(body) }));
  if (data) await loadBooks();
}
async function deleteBook() {
  const id = byId('bookId').value;
  const data = await safe(`DELETE /api/books/${id}`, () => request(`/books/${id}`, { method: 'DELETE' }));
  if (data !== null) await loadBooks();
}

async function loadMembers() {
  const data = await safe('GET /api/members', () => request('/members'));
  if (data) renderTable('membersTable', data);
}
async function getMemberById() {
  const id = byId('memberId').value;
  const data = await safe(`GET /api/members/${id}`, () => request(`/members/${id}`));
  if (data) renderTable('membersTable', data);
}
async function searchMembers() {
  const name = encodeURIComponent(byId('memberSearch').value);
  const data = await safe(`GET /api/members/search?name=${name}`, () => request(`/members/search?name=${name}`));
  if (data) renderTable('membersTable', data);
}
async function createMember(event) {
  event.preventDefault();
  const data = await safe('POST /api/members', () => request('/members', { method: 'POST', body: JSON.stringify(formJson(event.target)) }));
  if (data) { event.target.reset(); await loadMembers(); }
}
async function updateMember(event) {
  event.preventDefault();
  const body = formJson(event.target);
  const id = body.id; delete body.id;
  const data = await safe(`PUT /api/members/${id}`, () => request(`/members/${id}`, { method: 'PUT', body: JSON.stringify(body) }));
  if (data) await loadMembers();
}
async function deleteMember() {
  const id = byId('memberId').value;
  const data = await safe(`DELETE /api/members/${id}`, () => request(`/members/${id}`, { method: 'DELETE' }));
  if (data !== null) await loadMembers();
}

async function loadLoans() {
  const data = await safe('GET /api/loans', () => request('/loans'));
  if (data) renderTable('loansTable', data);
}
async function loadActiveLoans() {
  const data = await safe('GET /api/loans/active', () => request('/loans/active'));
  if (data) renderTable('loansTable', data);
}
async function loadOverdueLoans() {
  const data = await safe('GET /api/loans/overdue', () => request('/loans/overdue'));
  if (data) renderTable('loansTable', data);
}
async function issueLoan(event) {
  event.preventDefault();
  const body = formJson(event.target);
  const qs = new URLSearchParams({ bookId: body.bookId, memberId: body.memberId, dueDate: body.dueDate }).toString();
  const data = await safe(`POST /api/loans?${qs}`, () => request(`/loans?${qs}`, { method: 'POST' }));
  if (data) { event.target.reset(); await loadLoans(); await loadBooks(); }
}
async function returnLoan() {
  const id = byId('loanId').value;
  const data = await safe(`PUT /api/loans/${id}/return`, () => request(`/loans/${id}/return`, { method: 'PUT' }));
  if (data) { await loadLoans(); await loadBooks(); }
}

async function loadUsers() {
  const data = await safe('GET /api/users', () => request('/users'));
  if (data) renderTable('usersTable', data);
}
async function login(event) {
  event.preventDefault();
  await safe('POST /api/auth/login', () => request('/auth/login', { method: 'POST', body: JSON.stringify(formJson(event.target)) }));
}
async function registerUser(event) {
  event.preventDefault();
  const data = await safe('POST /api/auth/register', () => request('/auth/register', { method: 'POST', body: JSON.stringify(formJson(event.target)) }));
  if (data) { event.target.reset(); await loadUsers(); }
}
async function changePassword(event) {
  event.preventDefault();
  const body = formJson(event.target);
  const id = body.id;
  const payload = { newPassword: body.newPassword };
  const data = await safe(`PUT /api/users/${id}/password`, () => request(`/users/${id}/password`, { method: 'PUT', body: JSON.stringify(payload) }));
  if (data !== null) event.target.reset();
}
async function deleteUser() {
  const id = byId('userId').value;
  const data = await safe(`DELETE /api/users/${id}`, () => request(`/users/${id}`, { method: 'DELETE' }));
  if (data !== null) await loadUsers();
}

async function sendEmail(event) {
  event.preventDefault();
  const data = await safe('POST /api/notifications/email', () => request('/notifications/email', { method: 'POST', body: JSON.stringify(formJson(event.target)) }));
  if (data !== null) event.target.reset();
}

function downloadExport() {
  const resource = byId('exportResource').value;
  const format = byId('exportFormat').value;
  window.open(`${API}/exports/${encodeURIComponent(resource)}?format=${encodeURIComponent(format)}`, '_blank');
}

window.addEventListener('load', () => {
  applyTranslations();
  const due = document.querySelector('#loanForm input[name="dueDate"]');
  if (due) {
    const d = new Date();
    d.setDate(d.getDate() + 14);
    due.value = d.toISOString().slice(0, 10);
  }
  refreshAll();
});
