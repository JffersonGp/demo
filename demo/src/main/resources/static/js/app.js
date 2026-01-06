// ===== GLOBAL STATE & CONFIG =====
let currentUser = null;
let authToken = null;
let projects = [];
let isLoading = false;
let refreshTimer = null;
const REFRESH_INTERVAL = 3000; // 3 seconds

// ... rest of the file ...

// ===== POLLING LOGIC =====
function startPolling() {
    if (refreshTimer) clearInterval(refreshTimer);
    refreshTimer = setInterval(async () => {
        if (authToken) {
            await loadDashboard(true); // true = silent
        }
    }, REFRESH_INTERVAL);
}

function stopPolling() {
    if (refreshTimer) {
        clearInterval(refreshTimer);
        refreshTimer = null;
    }
}

// API Configuration
const API_BASE = '/api';

// Theme management
const THEME_KEY = 'pm-theme';
const DEFAULT_THEME = 'light';

// ===== INITIALIZATION =====
document.addEventListener('DOMContentLoaded', function () {
    initializeApp();
});

async function initializeApp() {
    showLoadingScreen();
    initializeTheme();
    initializeDropdown();
    await checkAuthStatus();
    hideLoadingScreen();
}

function showLoadingScreen() {
    document.getElementById('loading-screen').style.display = 'flex';
}

function hideLoadingScreen() {
    setTimeout(() => {
        document.getElementById('loading-screen').style.display = 'none';
    }, 1000); // Smooth transition
}

async function checkAuthStatus() {
    const token = localStorage.getItem('authToken');
    const username = localStorage.getItem('username');

    if (token && username) {
        authToken = token;
        currentUser = username;
        await showMainApp();
    } else {
        showAuthSection();
    }
}

// ===== THEME MANAGEMENT =====
function initializeTheme() {
    const savedTheme = localStorage.getItem(THEME_KEY) || DEFAULT_THEME;
    setTheme(savedTheme);

    // Theme toggle event listener
    document.getElementById('theme-toggle').addEventListener('change', function () {
        const newTheme = this.checked ? 'dark' : 'light';
        setTheme(newTheme);
    });
}

function setTheme(theme) {
    document.documentElement.setAttribute('data-theme', theme);
    localStorage.setItem(THEME_KEY, theme);

    const themeToggle = document.getElementById('theme-toggle');
    if (themeToggle) {
        themeToggle.checked = theme === 'dark';
    }
}

function initializeDropdown() {
    const userMenuBtn = document.getElementById('user-menu-button');
    const userDropdown = document.getElementById('user-dropdown');

    if (userMenuBtn && userDropdown) {
        // Toggle dropdown
        userMenuBtn.addEventListener('click', function (e) {
            e.stopPropagation();
            userDropdown.classList.toggle('hidden');
        });

        // Close on click outside
        document.addEventListener('click', function (e) {
            if (!userMenuBtn.contains(e.target) && !userDropdown.contains(e.target)) {
                userDropdown.classList.add('hidden');
            }
        });
    }
}

// ===== NAVIGATION & UI SECTIONS =====
function showAuthSection() {
    stopPolling();
    document.getElementById('auth-section').style.display = 'flex';
    document.getElementById('main-app').style.display = 'none';
    document.getElementById('navbar').style.display = 'none';
}

async function showMainApp() {
    document.getElementById('auth-section').style.display = 'none';
    document.getElementById('main-app').style.display = 'block';
    document.getElementById('navbar').style.display = 'block';

    // Update user info
    document.getElementById('user-name').textContent = currentUser;
    document.getElementById('welcome-message').textContent = `Aquí está tu resumen de proyectos, ${currentUser}`;

    // Load dashboard data
    await loadDashboard();
    startPolling();
}

function showLogin() {
    document.getElementById('login-form').style.display = 'block';
    document.getElementById('register-form').style.display = 'none';
    clearAuthForms();

    // Check for remembered username
    const rememberedUsername = localStorage.getItem('rememberedUsername');
    if (rememberedUsername) {
        document.getElementById('login-username').value = rememberedUsername;
        document.getElementById('remember-me').checked = true;
    }
}

function showRegister() {
    document.getElementById('register-form').style.display = 'block';
    document.getElementById('login-form').style.display = 'none';
    clearAuthForms();
}

function clearAuthForms() {
    document.querySelectorAll('.auth-form input').forEach(input => {
        input.value = '';
    });
}

// ===== AUTHENTICATION =====
async function register(event) {
    event.preventDefault();

    const username = document.getElementById('register-username').value;
    const email = document.getElementById('register-email').value;
    const password = document.getElementById('register-password').value;

    if (isLoading) return;
    setLoading(true);

    try {
        const response = await fetch(`${API_BASE}/auth/register`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({ username, email, password }),
        });

        if (response.ok) {
            showToast('Registro exitoso', 'Por favor, inicia sesión con tus credenciales', 'success');
            showLogin();
        } else {
            const error = await response.text();
            showToast('Error de registro', error, 'error');
        }
    } catch (error) {
        showToast('Error de conexión', 'No se pudo completar el registro', 'error');
    } finally {
        setLoading(false);
    }
}

async function login(event) {
    event.preventDefault();

    const username = document.getElementById('login-username').value;
    const password = document.getElementById('login-password').value;

    if (isLoading) return;
    setLoading(true);

    try {
        const response = await fetch(`${API_BASE}/auth/login`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({ username, password }),
        });

        if (response.ok) {
            const data = await response.json();
            authToken = data.token;
            currentUser = data.username;

            localStorage.setItem('authToken', authToken);
            localStorage.setItem('username', currentUser);

            // Handle Remember Me
            const rememberMe = document.getElementById('remember-me').checked;
            if (rememberMe) {
                localStorage.setItem('rememberedUsername', username);
            } else {
                localStorage.removeItem('rememberedUsername');
            }

            showToast('Login exitoso', `¡Bienvenido, ${currentUser}!`, 'success');
            await showMainApp();
        } else {
            const errorData = await response.json();
            showToast('Error de login', errorData.message || 'Credenciales incorrectas', 'error');
        }
    } catch (error) {
        showToast('Error de conexión', 'No se pudo completar el login', 'error');
    } finally {
        setLoading(false);
    }
}

function logout() {
    authToken = null;
    currentUser = null;
    projects = [];

    localStorage.removeItem('authToken');
    localStorage.removeItem('username');

    showToast('Sesión cerrada', 'Has cerrado sesión exitosamente', 'success');
    showAuthSection();
    showLogin();
}

// ===== DASHBOARD & STATS =====
async function loadDashboard(silent = false) {
    try {
        await loadProjects(silent);
        updateStats();
    } catch (error) {
        if (!silent) showToast('Error', 'No se pudo cargar el dashboard', 'error');
    }
}

const animationTimers = {};

function updateStats() {
    if (!Array.isArray(projects)) return;

    const totalProjects = projects.length;
    const activeProjects = projects.filter(p => p && p.status === 'ACTIVE').length;
    const totalTasks = projects.reduce((sum, p) => sum + (p ? (p.tasksCount || 0) : 0), 0);
    const completedTasks = projects.reduce((sum, p) => sum + (p ? (p.completedTasksCount || 0) : 0), 0);

    // Animate numbers
    animateNumber('total-projects', totalProjects);
    animateNumber('active-projects', activeProjects);
    animateNumber('total-tasks', totalTasks);
    animateNumber('completed-tasks', completedTasks);
}

function animateNumber(elementId, targetValue) {
    const element = document.getElementById(elementId);
    if (!element) return;

    // Clear existing timer for this element
    if (animationTimers[elementId]) {
        clearInterval(animationTimers[elementId]);
    }

    const startValue = parseInt(element.textContent) || 0;
    const duration = 1000;
    const increment = (targetValue - startValue) / (duration / 16);

    let currentValue = startValue;

    animationTimers[elementId] = setInterval(() => {
        currentValue += increment;
        if ((increment > 0 && currentValue >= targetValue) ||
            (increment < 0 && currentValue <= targetValue) ||
            increment === 0) {
            clearInterval(animationTimers[elementId]);
            delete animationTimers[elementId];
            currentValue = targetValue;
        }
        element.textContent = Math.floor(currentValue);
    }, 16);
}

// ===== PROJECT MANAGEMENT =====
async function loadProjects(silent = false) {
    if (isLoading && !silent) return;
    if (!silent) setLoading(true);

    try {
        const response = await fetch(`${API_BASE}/projects`, {
            headers: {
                'Authorization': `Bearer ${authToken}`,
            },
        });

        if (response.ok) {
            const data = await response.json();
            if (Array.isArray(data)) {
                // Only update if data has changed
                if (JSON.stringify(data) !== JSON.stringify(projects)) {
                    projects = data;
                    displayProjects();
                }
            } else {
                throw new Error('Formato de datos inválido');
            }
        } else if (response.status === 401) {
            logout();
        } else {
            throw new Error('Error al cargar proyectos');
        }
    } catch (error) {
        if (!silent) {
            console.error(error);
            showToast('Error', 'No se pudieron cargar los proyectos', 'error');
        }
        // Keep existing projects on error if silent
        if (!silent) {
            projects = [];
            displayProjects();
        }
    } finally {
        if (!silent) setLoading(false);
    }
}

function displayProjects() {
    const container = document.getElementById('projects-container');
    const emptyState = document.getElementById('empty-state');

    if (projects.length === 0) {
        container.style.display = 'none';
        emptyState.style.display = 'block';
        return;
    }

    container.style.display = 'grid';
    emptyState.style.display = 'none';

    container.innerHTML = projects.map(project => createProjectCard(project)).join('');

    // Add entrance animation
    container.querySelectorAll('.project-card').forEach((card, index) => {
        card.style.opacity = '0';
        card.style.transform = 'translateY(20px)';
        setTimeout(() => {
            card.style.transition = 'opacity 0.3s ease, transform 0.3s ease';
            card.style.opacity = '1';
            card.style.transform = 'translateY(0)';
        }, index * 100);
    });
}

function createProjectCard(project) {
    const progress = project.tasksCount > 0 ?
        Math.round((project.completedTasksCount / project.tasksCount) * 100) : 0;

    const statusClass = project.status.toLowerCase();
    const canActivate = project.status === 'DRAFT' && project.tasksCount > 0;

    return `
        <div class="project-card" data-project-id="${project.id}">
            <div class="project-header">
                <div>
                    <h3 class="project-title">${escapeHtml(project.name)}</h3>
                </div>
                <span class="project-status status-${statusClass}">${project.status}</span>
            </div>

            <div class="project-stats">
                <div class="project-stat">
                    <div class="project-stat-number">${project.tasksCount}</div>
                    <div class="project-stat-label">Tareas</div>
                </div>
                <div class="project-stat">
                    <div class="project-stat-number">${project.completedTasksCount}</div>
                    <div class="project-stat-label">Completadas</div>
                </div>
            </div>

            <div class="project-progress">
                <div class="progress-label">
                    <span>Progreso</span>
                    <span>${progress}%</span>
                </div>
                <div class="progress-bar">
                    <div class="progress-fill" style="width: ${progress}%"></div>
                </div>
            </div>

            <div class="project-actions">
                <button class="btn btn-sm btn-primary" onclick="showTaskModal('${project.id}')">
                    <i class="fas fa-plus"></i>
                    Agregar Tarea
                </button>
                ${canActivate ? `
                    <button class="btn btn-sm btn-success" onclick="activateProject('${project.id}')">
                        <i class="fas fa-play"></i>
                        Activar
                    </button>
                ` : ''}
                <button class="btn btn-sm btn-secondary" onclick="toggleTasks('${project.id}')">
                    <i class="fas fa-list"></i>
                    Ver Tareas
                </button>
                <button class="btn btn-sm btn-danger" onclick="deleteProject('${project.id}')">
                    <i class="fas fa-trash"></i>
                </button>
            </div>

            <div id="tasks-${project.id}" class="task-list" style="display: none;">
                <!-- Tasks will be loaded here -->
            </div>
        </div>
    `;
}

async function deleteProject(projectId) {
    if (!confirm('¿Estás seguro de que deseas eliminar este proyecto? Esta acción no se puede deshacer.')) {
        return;
    }

    if (isLoading) return;
    setLoading(true);

    try {
        const response = await fetch(`${API_BASE}/projects/${projectId}`, {
            method: 'DELETE',
            headers: {
                'Authorization': `Bearer ${authToken}`,
            },
        });

        if (response.ok) {
            showToast('Proyecto eliminado', 'El proyecto ha sido eliminado exitosamente', 'success');
            await loadDashboard(true);
        } else {
            const error = await response.text();
            showToast('Error', 'No se pudo eliminar el proyecto', 'error');
        }
    } catch (error) {
        showToast('Error de conexión', 'No se pudo eliminar el proyecto', 'error');
    } finally {
        setLoading(false);
    }
}

// ... rest of the file ...

function showCreateProjectModal() {
    document.getElementById('create-project-modal').classList.add('show');
}

function closeCreateProjectModal() {
    document.getElementById('create-project-modal').classList.remove('show');
    document.getElementById('project-name').value = '';
}

async function createProject(event) {
    event.preventDefault();

    const name = document.getElementById('project-name').value;

    if (isLoading) return;
    setLoading(true);

    try {
        const response = await fetch(`${API_BASE}/projects`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${authToken}`,
            },
            body: JSON.stringify({ name }),
        });

        if (response.ok) {
            showToast('Proyecto creado', `El proyecto "${name}" fue creado exitosamente`, 'success');
            closeCreateProjectModal();
            await loadDashboard();
        } else {
            const errorData = await response.json();
            showToast('Error', errorData.message || 'No se pudo crear el proyecto', 'error');
        }
    } catch (error) {
        showToast('Error de conexión', 'No se pudo crear el proyecto', 'error');
    } finally {
        setLoading(false);
    }
}

async function activateProject(projectId) {
    if (isLoading) return;
    setLoading(true);

    try {
        const response = await fetch(`${API_BASE}/projects/${projectId}/activate`, {
            method: 'PATCH',
            headers: {
                'Authorization': `Bearer ${authToken}`,
            },
        });

        if (response.ok) {
            showToast('Proyecto activado', 'El proyecto ha sido activado exitosamente', 'success');
            await loadDashboard();
        } else {
            const errorData = await response.json();
            showToast('Error', errorData.message || 'No se pudo activar el proyecto', 'error');
        }
    } catch (error) {
        showToast('Error de conexión', 'No se pudo activar el proyecto', 'error');
    } finally {
        setLoading(false);
    }
}

// ===== TASK MANAGEMENT =====
function showTaskModal(projectId) {
    document.getElementById('task-project-id').value = projectId;
    document.getElementById('task-modal').classList.add('show');
}

function closeTaskModal() {
    document.getElementById('task-modal').classList.remove('show');
    document.getElementById('task-title').value = '';
}

async function createTask(event) {
    event.preventDefault();

    const projectId = document.getElementById('task-project-id').value;
    const title = document.getElementById('task-title').value;

    if (isLoading) return;
    setLoading(true);

    try {
        const response = await fetch(`${API_BASE}/projects/${projectId}/tasks`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${authToken}`,
            },
            body: JSON.stringify({ title }),
        });

        if (response.ok) {
            showToast('Tarea creada', `La tarea "${title}" fue creada exitosamente`, 'success');
            closeTaskModal();
            await loadDashboard();
        } else {
            const errorData = await response.json();
            showToast('Error', errorData.message || 'No se pudo crear la tarea', 'error');
        }
    } catch (error) {
        showToast('Error de conexión', 'No se pudo crear la tarea', 'error');
    } finally {
        setLoading(false);
    }
}

async function completeTask(taskId) {
    if (isLoading) return;
    setLoading(true);

    try {
        const response = await fetch(`${API_BASE}/tasks/${taskId}/complete`, {
            method: 'PATCH',
            headers: {
                'Authorization': `Bearer ${authToken}`,
            },
        });

        if (response.ok) {
            showToast('Tarea completada', 'La tarea ha sido marcada como completada', 'success');
            await loadDashboard();
        } else {
            const errorData = await response.json();
            showToast('Error', errorData.message || 'No se pudo completar la tarea', 'error');
        }
    } catch (error) {
        showToast('Error de conexión', 'No se pudo completar la tarea', 'error');
    } finally {
        setLoading(false);
    }
}

async function deleteTask(taskId) {
    if (!confirm('¿Estás seguro de que deseas eliminar esta tarea?')) return;

    if (isLoading) return;
    setLoading(true);

    try {
        const response = await fetch(`${API_BASE}/tasks/${taskId}`, {
            method: 'DELETE',
            headers: {
                'Authorization': `Bearer ${authToken}`,
            },
        });

        if (response.ok || response.status === 204) {
            showToast('Tarea eliminada', 'La tarea ha sido eliminada exitosamente', 'success');
            await loadDashboard();
            // Force reload of open task lists
            projects.forEach(p => {
                const container = document.getElementById(`tasks-${p.id}`);
                if (container && container.style.display !== 'none') {
                    loadProjectTasks(p.id);
                }
            });
        } else {
            const errorData = await response.json().catch(() => ({}));
            showToast('Error', errorData.message || 'No se pudo eliminar la tarea', 'error');
        }
    } catch (error) {
        showToast('Error de conexión', 'No se pudo eliminar la tarea', 'error');
    } finally {
        setLoading(false);
    }
}

async function toggleTasks(projectId) {
    const taskContainer = document.getElementById(`tasks-${projectId}`);

    if (taskContainer.style.display === 'none') {
        await loadProjectTasks(projectId);
        taskContainer.style.display = 'block';
    } else {
        taskContainer.style.display = 'none';
    }
}

async function loadProjectTasks(projectId) {
    const taskContainer = document.getElementById(`tasks-${projectId}`);

    try {
        const response = await fetch(`${API_BASE}/projects/${projectId}/tasks`, {
            headers: {
                'Authorization': `Bearer ${authToken}`,
            },
        });

        if (response.ok) {
            const tasks = await response.json();

            if (tasks.length > 0) {
                taskContainer.innerHTML = tasks.map(task => `
                    <div class="task-item ${task.completed ? 'completed' : ''}">
                        <div class="task-content">
                            <div class="task-checkbox ${task.completed ? 'completed' : ''}"
                                 onclick="${task.completed ? '' : `completeTask('${task.id}')`}">
                                ${task.completed ? '<i class="fas fa-check"></i>' : ''}
                            </div>
                            <span class="task-text">${escapeHtml(task.title)}</span>
                        </div>
                        <div class="task-actions">
                            ${!task.completed ? `
                                <button class="btn btn-sm btn-success" onclick="completeTask('${task.id}')" title="Completar">
                                    <i class="fas fa-check"></i>
                                </button>
                            ` : ''}
                            <button class="btn btn-sm btn-danger text-red-500 hover:text-red-700 ml-2" onclick="deleteTask('${task.id}')" title="Eliminar">
                                <i class="fas fa-trash"></i>
                            </button>
                        </div>
                    </div>
                `).join('');
            } else {
                taskContainer.innerHTML = `
                    <div style="text-align: center; padding: 2rem; color: var(--gray-600);">
                        <i class="fas fa-inbox" style="font-size: 2rem; margin-bottom: 1rem; display: block;"></i>
                        <p>No hay tareas en este proyecto</p>
                        <button class="btn btn-sm btn-primary" onclick="showTaskModal('${projectId}')">
                            <i class="fas fa-plus"></i>
                            Crear primera tarea
                        </button>
                    </div>
                `;
            }
        } else {
            taskContainer.innerHTML = '<p class="text-red-500 p-4">Error al cargar tareas</p>';
        }
    } catch (error) {
        console.error('Error loading tasks:', error);
        taskContainer.innerHTML = '<p class="text-red-500 p-4">Error de conexión</p>';
    }
}

// ===== TOAST NOTIFICATIONS =====
function showToast(title, message, type = 'info') {
    const toastContainer = document.getElementById('toast-container');
    const toastId = `toast-${Date.now()}`;

    const toast = document.createElement('div');
    toast.id = toastId;
    toast.className = `toast ${type}`;

    toast.innerHTML = `
        <div class="toast-header">
            <span class="toast-title">${escapeHtml(title)}</span>
            <button class="toast-close" onclick="removeToast('${toastId}')">
                <i class="fas fa-times"></i>
            </button>
        </div>
        <div class="toast-message">${escapeHtml(message)}</div>
    `;

    toastContainer.appendChild(toast);

    // Auto remove after 5 seconds
    setTimeout(() => removeToast(toastId), 5000);
}

function removeToast(toastId) {
    const toast = document.getElementById(toastId);
    if (toast) {
        toast.style.animation = 'toastSlideIn 0.3s ease-out reverse';
        setTimeout(() => toast.remove(), 300);
    }
}

// ===== VIEW TOGGLE =====
document.addEventListener('DOMContentLoaded', function () {
    document.querySelectorAll('.view-btn').forEach(btn => {
        btn.addEventListener('click', function () {
            document.querySelectorAll('.view-btn').forEach(b => b.classList.remove('active'));
            this.classList.add('active');

            const view = this.getAttribute('data-view');
            const container = document.getElementById('projects-container');

            if (view === 'list') {
                container.className = 'projects-list';
            } else {
                container.className = 'projects-grid';
            }
        });
    });
});

// ===== UTILITY FUNCTIONS =====
function setLoading(loading) {
    isLoading = loading;
    const app = document.getElementById('app');

    if (loading) {
        app.classList.add('loading');
    } else {
        app.classList.remove('loading');
    }
}

function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

// ===== EVENT LISTENERS =====
// Close modals when clicking outside
document.addEventListener('click', function (event) {
    if (event.target.classList.contains('modal-backdrop')) {
        const modal = event.target.closest('.modal');
        if (modal) {
            modal.classList.remove('show');
        }
    }
});

// Keyboard shortcuts
document.addEventListener('keydown', function (event) {
    // Escape key closes modals
    if (event.key === 'Escape') {
        document.querySelectorAll('.modal.show').forEach(modal => {
            modal.classList.remove('show');
        });
    }

    // Ctrl/Cmd + N creates new project
    if ((event.ctrlKey || event.metaKey) && event.key === 'n') {
        event.preventDefault();
        if (currentUser) {
            showCreateProjectModal();
        }
    }
});

// Handle form submissions with Enter key
document.addEventListener('keypress', function (event) {
    if (event.key === 'Enter' && event.target.tagName === 'INPUT') {
        const form = event.target.closest('form');
        if (form) {
            event.preventDefault();
            form.dispatchEvent(new Event('submit', { bubbles: true }));
        }
    }
});

// Show profile placeholder
function showProfile() {
    showToast('Próximamente', 'La función de perfil estará disponible pronto', 'info');
}

// Show settings placeholder
function showSettings() {
    showToast('Próximamente', 'La configuración estará disponible pronto', 'info');
}

console.log('ProjectManager Pro initialized successfully! 🚀');
