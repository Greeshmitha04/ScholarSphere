
// Opened from disk or Live Server: call the gateway directly. When deployed: same origin via nginx.
const API = location.protocol === "file:" || ["5500", "3000"].includes(location.port)
    ? "http://localhost:8085"
    : "";

let token = sessionStorage.getItem("ss_token") || "";
let currentUser = null;
let books = [];
let requests = [];
let users = [];
let editingBookId = null;

const $ = id => document.getElementById(id);

// Safely display text returned from the backend.
function esc(value) {
    return String(value ?? "").replace(/[&<>"']/g, ch => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#39;"
    })[ch]);
}

function escAttr(value) {
    return esc(value);
}

function userId() {
    return currentUser?.userId ?? currentUser?.id;
}

function isManager() {
    return ["ADMIN", "MANAGER"].includes(currentUser?.role);
}

// API helper
async function api(path, options = {}) {
    const headers = {
        ...(options.headers || {}),
        "Content-Type": "application/json"
    };

    if (token) {
        headers.Authorization = "Bearer " + token;
    }

    const response = await fetch(API + path, {
        ...options,
        headers
    });

    const raw = await response.text();
    let data = {};

    try {
        data = raw ? JSON.parse(raw) : {};
    } catch {
        data = { message: raw };
    }

    if (!response.ok) {
        throw new Error(
            data.message || data.error || `Request failed (${response.status})`
        );
    }

    return data;
}

// Switch between signup and signin panels.
function showSignup() {
    $("signinPanel").hidden = true;
    $("signupPanel").hidden = false;
}

function showSignin() {
    $("signupPanel").hidden = true;
    $("signinPanel").hidden = false;
}

// Switch dashboard sections.
function show(pageId) {
    const pageIds = [
        "dashboard", "catalog", "requests",
        "manage", "managers", "users"
    ];

    pageIds.forEach(id => {
        if ($(id)) $(id).hidden = id !== pageId;
    });

    if (pageId === "catalog") renderBooks();
    if (pageId === "requests") loadRequests();
    if (pageId === "manage") renderManage();
    if (pageId === "users") loadUsers();
}

// Login
async function login() {
    $("loginMessage").textContent = "";

    try {
        const data = await api("/api/auth/login", {
            method: "POST",
            body: JSON.stringify({
                email: $("email").value.trim(),
                password: $("password").value
            })
        });

        if (!data.token) {
            throw new Error(
                "The server did not return a token. Check the login response."
            );
        }

        token = data.token;
        currentUser = data;

        sessionStorage.setItem("ss_token", token);
        sessionStorage.setItem("ss_user", JSON.stringify(data));

        openDashboard();
        await refreshAll();
        show("dashboard");
    } catch (error) {
        $("loginMessage").textContent = "Login failed: " + error.message;
    }
}

// Show dashboard after successful login.
function openDashboard() {
    $("login").hidden = true;
    $("app").hidden = false;

    $("hello").textContent =
        "Welcome, " + (currentUser.name || currentUser.email || "User");

    $("roleBadge").textContent = currentUser.role || "USER";

    $("manageBtn").hidden = !isManager();
    $("adminBtn").hidden = currentUser.role !== "ADMIN";
    $("usersBtn").hidden = currentUser.role !== "ADMIN";
}

// Signup
async function registerUser() {
    $("signupMessage").textContent = "";

    const name = $("newName").value.trim();
    const email = $("newEmail").value.trim();
    const password = $("newPassword").value;

    if (!name || !email || password.length < 8) {
        $("signupMessage").textContent =
            "Enter your name, valid email, and password of at least 8 characters.";
        return;
    }

    try {
        await api("/api/auth/register", {
            method: "POST",
            body: JSON.stringify({ name, email, password })
        });

        $("email").value = email;
        $("password").value = "";
        $("newName").value = "";
        $("newEmail").value = "";
        $("newPassword").value = "";

        showSignin();
        $("loginMessage").textContent =
            "Account created successfully. Please sign in.";
    } catch (error) {
        $("signupMessage").textContent =
            "Signup failed: " + error.message;
    }
}

// Logout
function logout() {
    token = "";
    currentUser = null;
    books = [];
    requests = [];
    users = [];

    sessionStorage.removeItem("ss_token");
    sessionStorage.removeItem("ss_user");

    $("app").hidden = true;
    $("login").hidden = false;
    $("password").value = "";
    $("loginMessage").textContent = "";
    showSignin();
}

// Load dashboard data.
async function refreshAll() {
    await Promise.allSettled([
        loadBooks(),
        loadRequests()
    ]);
}

// Load resources from backend.
async function loadBooks() {
    try {
        const data = await api("/api/content");
        books = Array.isArray(data) ? data : (data.content || data.data || []);

        $("resourceCount").textContent = books.length;
        renderBooks();
        renderManage();
    } catch (error) {
        $("booksMessage").textContent =
            "Could not load resources: " + error.message;
    }
}

// Render resource catalog.
function renderBooks() {
    const target = $("books");
    if (!target) return;

    const query = ($("search")?.value || "").toLowerCase();

    const filtered = books.filter(book => {
        const title = book.title || "";
        const type = book.type || book.resource_type || "";
        return (title + " " + type).toLowerCase().includes(query);
    });

    target.innerHTML = "";

    if (!filtered.length) {
        target.innerHTML = "<p>No resources found.</p>";
        return;
    }

    filtered.forEach(book => {
        const article = document.createElement("article");
        article.className = "book";

        const title = esc(book.title);
        const type = esc(book.type || book.resource_type || "Resource");
        const description = esc(
            book.description || "Academic digital resource"
        );

        const link = book.link || book.resource_url || "#";

        article.innerHTML = `
            <span class="type">${type}</span>
            <h3>${title}</h3>
            <p>${description}</p>
            <div class="bookActions">
                <button type="button" class="open-resource">
                    Open Resource
                </button>
                <button type="button" class="request-resource">
                    Request Similar
                </button>
            </div>
        `;

        article.querySelector(".open-resource").addEventListener("click", () => {
            openBook(link, book.id);
        });

        article.querySelector(".request-resource").addEventListener("click", () => {
            $("requestTitle").value = book.title || "";
            show("requests");
        });

        target.appendChild(article);
    });
}

// Open resource and log usage.
async function openBook(link, id) {
    if (link && link !== "#") {
        window.open(link, "_blank", "noopener,noreferrer");
    } else {
        alert("No resource URL is available.");
    }

    try {
        await api("/api/usage", {
            method: "POST",
            body: JSON.stringify({
                userId: String(userId()),
                contentId: String(id),
                action: "OPEN"
            })
        });
    } catch (error) {
        console.warn("Usage logging failed:", error.message);
    }
}

// Add an access request.
async function sendRequest() {
    const title = $("requestTitle").value.trim();
    const reason = $("requestReason").value.trim();

    if (!title) {
        alert("Enter the resource title.");
        return;
    }

    try {
        await api("/api/access/requests", {
            method: "POST",
            body: JSON.stringify({
                userId: String(userId()),
                title,
                reason
            })
        });

        $("requestTitle").value = "";
        $("requestReason").value = "";

        await loadRequests();
        alert("Request submitted successfully.");
    } catch (error) {
        alert("Could not submit request: " + error.message);
    }
}

// Load access requests.
async function loadRequests() {
    if (!currentUser) return;

    try {
        const path = currentUser.role === "USER"
            ? "/api/access/requests/mine"
            : "/api/access/requests";

        const data = await api(path);
        requests = Array.isArray(data)
            ? data
            : (data.content || data.data || []);

        $("requestCount").textContent = requests.length;
        renderRequests();
    } catch (error) {
        $("requestList").innerHTML =
            `<p>Could not load requests: ${esc(error.message)}</p>`;
    }
}

// Display access requests.
function renderRequests() {
    const target = $("requestList");
    if (!target) return;

    target.innerHTML = "";

    if (!requests.length) {
        target.innerHTML = "<p>No requests yet.</p>";
        return;
    }

    requests.forEach(request => {
        const row = document.createElement("article");
        row.className = "request";

        row.innerHTML = `
            <strong>
                ${esc(request.title)}
                <span class="badge">${esc(request.status || "PENDING")}</span>
            </strong>
            <p>${esc(request.reason || "No reason provided")}</p>
        `;

        if (isManager()) {
            const approve = document.createElement("button");
            approve.textContent = "Approve";
            approve.addEventListener("click", () => {
                setStatus(request.id, "APPROVED");
            });

            const reject = document.createElement("button");
            reject.textContent = "Reject";
            reject.addEventListener("click", () => {
                setStatus(request.id, "REJECTED");
            });

            row.append(approve, reject);
        }

        target.appendChild(row);
    });
}

// Approve or reject an access request.
async function setStatus(id, status) {
    try {
        await api("/api/access/requests/" + id, {
            method: "PATCH",
            body: JSON.stringify({ status })
        });

        await loadRequests();
    } catch (error) {
        alert("Could not update request: " + error.message);
    }
}

// Add or update a resource.
async function saveBook(event) {
    event.preventDefault();

    if (!isManager()) {
        alert("Manager access required.");
        return;
    }

    const title = $("bookTitle").value.trim();
    const type = $("bookType").value.trim();
    const link = $("bookLink").value.trim();

    if (!title || !type || !/^https?:\/\//i.test(link)) {
        alert("Enter a title, type, and valid HTTP/HTTPS URL.");
        return;
    }

    const payload = {
        title,
        type,
        link,
        description: "Academic digital resource"
    };

    try {
        if (editingBookId !== null) {
            await api("/api/content/" + editingBookId, {
                method: "PUT",
                body: JSON.stringify(payload)
            });
            $("manageMessage").textContent = "Resource updated successfully.";
        } else {
            await api("/api/content", {
                method: "POST",
                body: JSON.stringify(payload)
            });
            $("manageMessage").textContent = "Resource added successfully.";
        }

        resetBookForm();
        await loadBooks();
    } catch (error) {
        $("manageMessage").textContent =
            "Save failed: " + error.message +
            ". Ensure the backend supports POST/PUT /api/content.";
    }
}

// Fill form to edit a resource.
function editBook(id) {
    const book = books.find(item => Number(item.id) === Number(id));
    if (!book) return;

    editingBookId = id;
    $("bookTitle").value = book.title || "";
    $("bookType").value = book.type || book.resource_type || "";
    $("bookLink").value = book.link || book.resource_url || "";
    $("saveBookBtn").textContent = "Save Changes";
    $("cancelEditBtn").hidden = false;
    $("manageMessage").textContent = "Editing: " + book.title;

    window.scrollTo({ top: 0, behavior: "smooth" });
}

// Reset resource form.
function resetBookForm() {
    editingBookId = null;
    $("bookForm").reset();
    $("saveBookBtn").textContent = "Add Resource";
    $("cancelEditBtn").hidden = true;
}

// Delete resource.
async function deleteBook(id) {
    if (!isManager()) return alert("Manager access required.");
    if (!confirm("Delete this resource?")) return;

    try {
        await api("/api/content/" + id, {
            method: "DELETE"
        });

        $("manageMessage").textContent = "Resource deleted.";
        await loadBooks();
    } catch (error) {
        alert("Delete failed: " + error.message);
    }
}

// Render resource management list.
function renderManage() {
    const target = $("manageList");
    if (!target) return;

    target.innerHTML = "";

    if (!books.length) {
        target.innerHTML = "<p>No resources available.</p>";
        return;
    }

    books.forEach(book => {
        const row = document.createElement("article");
        row.className = "request";

        const heading = document.createElement("strong");
        heading.textContent = book.title || "Untitled resource";

        const type = document.createElement("p");
        type.textContent = book.type || book.resource_type || "Resource";

        const edit = document.createElement("button");
        edit.textContent = "Edit";
        edit.addEventListener("click", () => editBook(book.id));

        const remove = document.createElement("button");
        remove.textContent = "Delete";
        remove.addEventListener("click", () => deleteBook(book.id));

        row.append(heading, type, edit, remove);
        target.appendChild(row);
    });
}

// Create manager (Admin only).
async function registerManager() {
    if (currentUser?.role !== "ADMIN") {
        alert("Only Admin can register managers.");
        return;
    }

    const name = $("managerName").value.trim();
    const email = $("managerEmail").value.trim();
    const password = $("managerPass").value;

    if (!name || !email || password.length < 8) {
        $("managerMessage").textContent =
            "Enter name, email and password of at least 8 characters.";
        return;
    }

    try {
        const data = await api("/api/auth/managers", {
            method: "POST",
            body: JSON.stringify({ name, email, password })
        });

        $("managerMessage").textContent =
            "Manager created: " + (data.email || email);

        $("managerForm").reset();
    } catch (error) {
        $("managerMessage").textContent =
            "Could not create manager: " + error.message;
    }
}

// Load registered users (Admin only).
async function loadUsers() {
    if (currentUser?.role !== "ADMIN") return;

    try {
        const data = await api("/api/auth/users");
        users = Array.isArray(data)
            ? data
            : (data.content || data.data || []);

        const target = $("usersList");
        target.innerHTML = "";

        users.forEach(user => {
            const row = document.createElement("article");
            row.className = "request";

            const info = document.createElement("p");
            info.textContent =
                `${user.name} | ${user.email} | ${user.role} | ` +
                (user.active ? "Active" : "Disabled");

            row.appendChild(info);

            if (String(user.id) !== String(userId())) {
                const button = document.createElement("button");
                button.textContent = user.active ? "Disable" : "Enable";
                button.addEventListener("click", () => {
                    toggleUser(user.id, !user.active);
                });
                row.appendChild(button);
            }

            target.appendChild(row);
        });
    } catch (error) {
        $("usersList").textContent =
            "Could not load users: " + error.message;
    }
}

// Enable or disable a user.
async function toggleUser(id, active) {
    try {
        await api("/api/auth/users/" + id + "/active", {
            method: "PATCH",
            body: JSON.stringify({ active })
        });

        await loadUsers();
    } catch (error) {
        alert("Could not update user: " + error.message);
    }
}

// Restore a saved session when the page is refreshed.
async function restoreSession() {
    const savedToken = sessionStorage.getItem("ss_token");
    const savedUser = sessionStorage.getItem("ss_user");

    if (!savedToken || !savedUser) return;

    try {
        token = savedToken;
        currentUser = JSON.parse(savedUser);

        openDashboard();
        await refreshAll();
        show("dashboard");
    } catch (error) {
        logout();
    }
}

// Connect form and navigation events.
document.addEventListener("DOMContentLoaded", () => {
    $("openSignup").addEventListener("click", event => {
        event.preventDefault();
        showSignup();
    });

    $("openSignin").addEventListener("click", event => {
        event.preventDefault();
        showSignin();
    });

    $("signinForm").addEventListener("submit", event => {
        event.preventDefault();
        login();
    });

    $("signupForm").addEventListener("submit", event => {
        event.preventDefault();
        registerUser();
    });

    $("requestForm").addEventListener("submit", event => {
        event.preventDefault();
        sendRequest();
    });

    $("bookForm").addEventListener("submit", saveBook);

    $("cancelEditBtn").addEventListener("click", resetBookForm);

    $("managerForm").addEventListener("submit", event => {
        event.preventDefault();
        registerManager();
    });

    $("logoutBtn").addEventListener("click", logout);

    document.querySelectorAll("[data-page]").forEach(button => {
        button.addEventListener("click", () => show(button.dataset.page));
    });

    $("search").addEventListener("input", renderBooks);

    restoreSession();
});
