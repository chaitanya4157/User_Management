// Frontend for the User Management API.
// Talks to the Spring Boot backend using fetch() on the same server (no CORS needed).
// Author: Deshaboina Chaitanya

const API_URL = '/api/users';
const FIELDS = ['name', 'email', 'phone', 'department', 'role', 'status'];

const form = document.getElementById('userForm');
const userIdInput = document.getElementById('userId');
const submitBtn = document.getElementById('submitBtn');
const cancelBtn = document.getElementById('cancelBtn');
const formTitle = document.getElementById('formTitle');
const tableBody = document.getElementById('userTable');
const emptyMsg = document.getElementById('emptyMsg');
const countLabel = document.getElementById('count');
const searchInput = document.getElementById('search');
const filterRole = document.getElementById('filterRole');
const filterStatus = document.getElementById('filterStatus');
const toast = document.getElementById('toast');

const field = (name) => document.getElementById(name);

let toastTimer;

function showToast(message, isError = false) {
    toast.textContent = message;
    toast.classList.toggle('fail', isError);
    toast.classList.remove('hidden');
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => toast.classList.add('hidden'), 3500);
}

function clearErrors() {
    FIELDS.forEach(f => { document.getElementById('err-' + f).textContent = ''; });
}

function showFieldErrors(errors) {
    Object.entries(errors).forEach(([name, message]) => {
        const el = document.getElementById('err-' + name);
        if (el) el.textContent = message;
    });
}

// ---------- READ ----------
async function loadUsers() {
    const query = searchInput.value.trim();
    const url = query ? `${API_URL}/search?q=${encodeURIComponent(query)}` : API_URL;
    try {
        const response = await fetch(url);
        if (!response.ok) throw new Error('Could not load users');
        let users = await response.json();
        if (filterRole.value) users = users.filter(u => u.role === filterRole.value);
        if (filterStatus.value) users = users.filter(u => u.status === filterStatus.value);
        renderUsers(users);
    } catch (e) {
        showToast('Cannot reach the server. Is the application running?', true);
    }
}

function makeBadge(value) {
    const span = document.createElement('span');
    span.className = 'badge ' + value;
    span.textContent = value;
    return span;
}

function renderUsers(users) {
    tableBody.replaceChildren();
    countLabel.textContent = `(${users.length})`;
    emptyMsg.classList.toggle('hidden', users.length > 0);

    users.forEach(user => {
        const row = document.createElement('tr');

        [user.id, user.name, user.email, user.phone, user.department].forEach(value => {
            const cell = document.createElement('td');
            cell.textContent = value; // textContent keeps user input safe from HTML injection
            row.appendChild(cell);
        });

        [user.role, user.status].forEach(value => {
            const cell = document.createElement('td');
            cell.appendChild(makeBadge(value));
            row.appendChild(cell);
        });

        const actions = document.createElement('td');
        actions.className = 'actions';

        const editBtn = document.createElement('button');
        editBtn.textContent = 'Edit';
        editBtn.className = 'small';
        editBtn.addEventListener('click', () => startEdit(user));

        const deleteBtn = document.createElement('button');
        deleteBtn.textContent = 'Delete';
        deleteBtn.className = 'small danger';
        deleteBtn.addEventListener('click', () => deleteUser(user));

        actions.append(editBtn, deleteBtn);
        row.appendChild(actions);
        tableBody.appendChild(row);
    });
}

// ---------- CREATE / UPDATE ----------
form.addEventListener('submit', async (event) => {
    event.preventDefault();
    clearErrors();

    const id = userIdInput.value;
    const payload = {};
    FIELDS.forEach(f => { payload[f] = field(f).value; });

    try {
        const response = await fetch(id ? `${API_URL}/${id}` : API_URL, {
            method: id ? 'PUT' : 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });
        const data = await response.json();

        if (!response.ok) {
            if (data.errors) showFieldErrors(data.errors);
            showToast(data.message || 'Something went wrong', true);
            return;
        }

        showToast(id ? 'User updated successfully' : 'User added successfully');
        resetForm();
        loadUsers();
    } catch (e) {
        showToast('Cannot reach the server. Is the application running?', true);
    }
});

function startEdit(user) {
    userIdInput.value = user.id;
    FIELDS.forEach(f => { field(f).value = user[f]; });
    formTitle.textContent = 'Edit User #' + user.id;
    submitBtn.textContent = 'Update User';
    cancelBtn.classList.remove('hidden');
    clearErrors();
    window.scrollTo({ top: 0, behavior: 'smooth' });
}

function resetForm() {
    form.reset();
    userIdInput.value = '';
    formTitle.textContent = 'Add User';
    submitBtn.textContent = 'Add User';
    cancelBtn.classList.add('hidden');
    clearErrors();
}

cancelBtn.addEventListener('click', resetForm);

// ---------- DELETE ----------
async function deleteUser(user) {
    if (!confirm(`Delete ${user.name}?`)) return;
    try {
        const response = await fetch(`${API_URL}/${user.id}`, { method: 'DELETE' });
        const data = await response.json();
        if (!response.ok) {
            showToast(data.message || 'Could not delete user', true);
            return;
        }
        showToast(data.message);
        if (userIdInput.value === String(user.id)) resetForm();
        loadUsers();
    } catch (e) {
        showToast('Cannot reach the server. Is the application running?', true);
    }
}

// ---------- SEARCH AND FILTERS ----------
let searchTimer;
searchInput.addEventListener('input', () => {
    clearTimeout(searchTimer);
    searchTimer = setTimeout(loadUsers, 300);
});
filterRole.addEventListener('change', loadUsers);
filterStatus.addEventListener('change', loadUsers);

loadUsers();
