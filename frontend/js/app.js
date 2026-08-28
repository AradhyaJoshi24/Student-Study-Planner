const API_BASE = 'http://localhost:8080/api';
const authView = document.querySelector('#auth-view');
const appView = document.querySelector('#app-view');
const authForm = document.querySelector('#auth-form');
const authError = document.querySelector('#auth-error');
let authMode = 'login';

const formatDate = (value) => new Intl.DateTimeFormat(undefined, {
    weekday: 'long', month: 'long', day: 'numeric', year: 'numeric'
}).format(new Date(`${value}T00:00:00`));

const setMessage = (message = '') => {
    document.querySelector('#app-message').textContent = message;
};

async function apiRequest(path, options = {}) {
    const response = await fetch(`${API_BASE}${path}`, {
        credentials: 'include',
        headers: { 'Content-Type': 'application/json', ...options.headers },
        ...options
    });
    if (!response.ok) {
        let message = `Request failed (${response.status})`;
        try {
            const body = await response.json();
            message = body.message || body.error || message;
        } catch (error) {
            // Keep the HTTP status when the server has no JSON error body.
        }
        throw new Error(message);
    }
    return response.status === 204 ? null : response.json();
}

function showAuthMode(mode) {
    authMode = mode;
    document.querySelectorAll('.tab-button').forEach((button) => {
        button.classList.toggle('active', button.dataset.authMode === mode);
    });
    document.querySelectorAll('.register-only').forEach((element) => {
        element.classList.toggle('hidden', mode !== 'register');
    });
    document.querySelector('#auth-title').textContent = mode === 'login' ? 'Welcome back' : 'Start your plan';
    document.querySelector('#auth-subtitle').textContent = mode === 'login'
        ? 'Pick up where you left off.' : 'Set up a quieter way to study.';
    document.querySelector('#auth-submit').textContent = mode === 'login' ? 'Log in' : 'Create account';
    document.querySelector('#password').autocomplete = mode === 'login' ? 'current-password' : 'new-password';
    authError.textContent = '';
}

async function handleAuth(event) {
    event.preventDefault();
    authError.textContent = '';
    const formData = new FormData(authForm);
    const payload = {
        email: formData.get('email'),
        password: formData.get('password')
    };
    if (authMode === 'register') payload.name = formData.get('name');
    try {
        const endpoint = authMode === 'login' ? 'login' : 'register';
        await apiRequest(`/auth/${endpoint}`, {
            method: 'POST', body: JSON.stringify(payload)
        });
        if (authMode === 'register') {
            await apiRequest('/auth/login', {
                method: 'POST', body: JSON.stringify({
                    email: payload.email,
                    password: payload.password
                })
            });
        }
        await showApplication();
    } catch (error) {
        authError.textContent = error.message;
    }
}

async function showApplication() {
    authView.classList.add('hidden');
    appView.classList.remove('hidden');
    await loadDashboard();
}

function renderList(target, items, kind) {
    const element = document.querySelector(target);
    if (!items.length) {
        element.innerHTML = `<p class="empty-state">No upcoming ${kind}.</p>`;
        return;
    }
    element.innerHTML = items.map((item) => `
        <div class="list-item">
            <div><strong>${escapeHtml(item.title || item.examName)}</strong><small>${escapeHtml(item.subjectName)}</small></div>
            <time>${item.daysRemaining === 0 ? 'Today' : item.daysRemaining === 1 ? 'Tomorrow' : `In ${item.daysRemaining} days`}</time>
        </div>`).join('');
}

function escapeHtml(value = '') {
    return String(value).replace(/[&<>'"]/g, (character) => ({
        '&': '&amp;', '<': '&lt;', '>': '&gt;', "'": '&#39;', '"': '&quot;'
    }[character]));
}

async function loadDashboard() {
    try {
        const data = await apiRequest('/dashboard');
        document.querySelector('#page-title').textContent = `Good morning, ${data.welcomeName}`;
        document.querySelector('#today-label').textContent = formatDate(data.date);
        document.querySelector('#metric-subjects').textContent = data.totalSubjects;
        document.querySelector('#metric-tasks').textContent = data.todayTaskCount;
        document.querySelector('#metric-task-detail').textContent = `${data.todayCompletedTasks} completed`;
        document.querySelector('#metric-hours').textContent = Number(data.weeklyStudyHours).toFixed(2);
        document.querySelector('#metric-completion').textContent = `${Number(data.taskCompletionPercentage).toFixed(0)}%`;
        document.querySelector('#overall-progress').textContent = `${Number(data.overallStudyProgress).toFixed(0)}%`;
        document.querySelector('#progress-bar').style.width = `${Math.min(data.overallStudyProgress, 100)}%`;
        document.querySelector('#planned-hours').textContent = Number(data.totalPlannedStudyHours).toFixed(2);
        document.querySelector('#completed-hours').textContent = Number(data.totalCompletedStudyHours).toFixed(2);
        document.querySelector('#overdue-tasks').textContent = data.overdueTaskCount;
        renderList('#assignment-list', data.upcomingAssignments, 'assignments');
        renderList('#exam-list', data.upcomingExams, 'exams');
        setMessage('');
    } catch (error) {
        setMessage(`Could not load dashboard: ${error.message}`);
    }
}

async function loadSubjects() {
    try {
        const subjects = await apiRequest('/subjects');
        const element = document.querySelector('#subjects-list');
        if (!subjects.length) {
            element.innerHTML = '<p class="empty-state">No subjects yet. Add your first subject above.</p>';
            return;
        }
        element.innerHTML = subjects.map((subject) => `
            <article class="subject-card">
                <h3>${escapeHtml(subject.name)}</h3>
                <small>${escapeHtml(subject.code || 'No code')} · ${escapeHtml(subject.teacherName || 'No teacher')}</small>
                <div class="subject-progress"><span style="width: ${Math.min(subject.progressPercentage, 100)}%"></span></div>
                <div class="subject-meta"><span>${Number(subject.completedHours).toFixed(2)} / ${Number(subject.plannedHours).toFixed(2)} hours</span><strong>${Number(subject.progressPercentage).toFixed(0)}%</strong></div>
            </article>`).join('');
    } catch (error) {
        setMessage(`Could not load subjects: ${error.message}`);
    }
}

async function loadPlanner() {
    const date = document.querySelector('#planner-date').value;
    try {
        const planner = await apiRequest(`/planner/daily?date=${date}`);
        const element = document.querySelector('#planner-list');
        if (!planner.tasks.length) {
            element.innerHTML = '<p class="empty-state">No study tasks for this day.</p>';
            return;
        }
        element.innerHTML = planner.tasks.map((task) => `
            <article class="schedule-item">
                <div class="schedule-time">${task.startTime.slice(0, 5)} - ${task.endTime.slice(0, 5)}</div>
                <div><h3>${escapeHtml(task.title)}</h3><small>${escapeHtml(task.subjectName)} · ${task.durationHours} hours · ${task.priority}</small></div>
                <div class="schedule-status">${task.status.replace('_', ' ')}</div>
            </article>`).join('');
    } catch (error) {
        setMessage(`Could not load planner: ${error.message}`);
    }
}

async function loadSubjectsInto(selectId) {
    const subjects = await apiRequest('/subjects');
    document.querySelector(selectId).innerHTML = subjects.map((subject) =>
        `<option value="${subject.id}">${escapeHtml(subject.name)}</option>`).join('');
}

async function loadSimpleList(path, target, titleField, detailField, dateField) {
    const items = await apiRequest(path);
    document.querySelector(target).innerHTML = items.length ? items.map((item) =>
        `<div class="list-item"><div><strong>${escapeHtml(item[titleField])}</strong><small>${escapeHtml(item[detailField] || '')}</small></div><time>${item[dateField]}</time></div>`).join('') : '<p class="empty-state">Nothing here yet.</p>';
}

async function loadCalendar() {
    const month = document.querySelector('#calendar-date').value;
    const [year, monthNumber] = month.split('-').map(Number);
    const events = await apiRequest(`/calendar?startDate=${month}-01&endDate=${new Date(year, monthNumber, 0).toISOString().slice(0, 10)}`);
    document.querySelector('#calendar-list').innerHTML = events.length ? events.map((item) =>
        `<div class="list-item"><div><strong>${escapeHtml(item.title)}</strong><small>${item.type} · ${escapeHtml(item.subjectName)}</small></div><time>${item.date}</time></div>`).join('') : '<p class="empty-state">No calendar events.</p>';
}

async function loadProgress() {
    const data = await apiRequest('/progress');
    document.querySelector('#progress-planned').textContent = Number(data.totalPlannedHours).toFixed(2);
    document.querySelector('#progress-completed').textContent = Number(data.totalCompletedHours).toFixed(2);
    document.querySelector('#progress-percent').textContent = `${Number(data.overallProgressPercentage).toFixed(0)}%`;
    document.querySelector('#progress-list').innerHTML = data.subjectProgress.map((item) => `<article class="subject-card"><h3>${escapeHtml(item.subjectName)}</h3><div class="subject-progress"><span style="width:${item.progressPercentage}%"></span></div><div class="subject-meta"><span>${item.completedHours} / ${item.plannedHours} hours</span><strong>${item.progressPercentage}%</strong></div></article>`).join('');
}

document.querySelectorAll('[data-auth-mode]').forEach((button) => {
    button.addEventListener('click', () => showAuthMode(button.dataset.authMode));
});
authForm.addEventListener('submit', handleAuth);
document.querySelector('#logout-button').addEventListener('click', async () => {
    try { await apiRequest('/auth/logout', { method: 'POST' }); } finally {
        appView.classList.add('hidden');
        authView.classList.remove('hidden');
        authForm.reset();
    }
});
document.querySelector('#show-subject-form').addEventListener('click', () => {
    document.querySelector('#subject-form').classList.toggle('hidden');
});
document.querySelector('#subject-form').addEventListener('submit', async (event) => {
    event.preventDefault();
    const form = event.currentTarget;
    const formData = new FormData(form);
    try {
        await apiRequest('/subjects', {
            method: 'POST',
            body: JSON.stringify({
                name: formData.get('name'),
                code: formData.get('code'),
                teacherName: formData.get('teacherName'),
                plannedHours: formData.get('plannedHours') ? Number(formData.get('plannedHours')) : 0,
                completedHours: 0
            })
        });
        form.reset();
        form.classList.add('hidden');
        setMessage('Subject added.');
        await loadSubjects();
    } catch (error) {
        setMessage(`Could not add subject: ${error.message}`);
    }
});
document.querySelectorAll('#show-task-form, #show-assignment-form, #show-exam-form').forEach((button) => button.addEventListener('click', () => {
    document.querySelector(`#${button.id.replace('show-', '')}`).classList.toggle('hidden');
}));
async function submitModuleForm(event, path, transform, reload) {
    event.preventDefault(); const form = event.currentTarget; const values = Object.fromEntries(new FormData(form));
    try { await apiRequest(path, { method: 'POST', body: JSON.stringify(transform(values)) }); form.reset(); form.classList.add('hidden'); await reload(); setMessage('Saved successfully.'); } catch (error) { setMessage(`Could not save: ${error.message}`); }
}
document.querySelector('#task-form').addEventListener('submit', (event) => submitModuleForm(event, '/tasks', (values) => ({ ...values, subjectId: Number(values.subjectId), durationHours: Number(values.durationHours), priority: 'MEDIUM', status: 'PENDING' }), () => loadSimpleList('/tasks', '#tasks-list', 'title', 'subjectName', 'taskDate')));
document.querySelector('#assignment-form').addEventListener('submit', (event) => submitModuleForm(event, '/assignments', (values) => ({ ...values, subjectId: Number(values.subjectId), priority: 'MEDIUM', status: 'PENDING' }), () => loadSimpleList('/assignments', '#assignments-list', 'title', 'subjectName', 'dueDate')));
document.querySelector('#exam-form').addEventListener('submit', (event) => submitModuleForm(event, '/exams', (values) => ({ ...values, subjectId: Number(values.subjectId), preparationPercentage: 0 }), () => loadSimpleList('/exams', '#exams-list', 'examName', 'subjectName', 'examDate')));
const calendarDate = document.querySelector('#calendar-date');
calendarDate.value = new Date().toISOString().slice(0, 7);
calendarDate.addEventListener('change', loadCalendar);
const plannerDate = document.querySelector('#planner-date');
plannerDate.value = new Date().toISOString().slice(0, 10);
plannerDate.addEventListener('change', loadPlanner);
document.querySelectorAll('[data-section]').forEach((button) => button.addEventListener('click', () => {
    document.querySelectorAll('.nav-item').forEach((item) => item.classList.toggle('active', item === button));
    const section = button.dataset.section;
    document.querySelector('#dashboard-section').classList.toggle('hidden', section !== 'dashboard');
    document.querySelector('#subjects-section').classList.toggle('hidden', section !== 'subjects');
    document.querySelector('#planner-section').classList.toggle('hidden', section !== 'planner');
    ['tasks', 'assignments', 'exams', 'calendar', 'progress'].forEach((name) => document.querySelector(`#${name}-section`).classList.toggle('hidden', section !== name));
    document.querySelector('#placeholder-section').classList.add('hidden');
    document.querySelector('#placeholder-eyebrow').textContent = section.toUpperCase();
    document.querySelector('#placeholder-title').textContent = button.textContent.trim();
    if (section === 'dashboard') loadDashboard();
    if (section === 'subjects') loadSubjects();
    if (section === 'planner') loadPlanner();
    if (section === 'tasks') loadSubjectsInto('#task-subject').then(() => loadSimpleList('/tasks', '#tasks-list', 'title', 'subjectName', 'taskDate'));
    if (section === 'assignments') loadSubjectsInto('#assignment-subject').then(() => loadSimpleList('/assignments', '#assignments-list', 'title', 'subjectName', 'dueDate'));
    if (section === 'exams') loadSubjectsInto('#exam-subject').then(() => loadSimpleList('/exams', '#exams-list', 'examName', 'subjectName', 'examDate'));
    if (section === 'calendar') loadCalendar();
    if (section === 'progress') loadProgress();
}));
document.querySelector('#auth-date').textContent = new Intl.DateTimeFormat(undefined, {
    weekday: 'long', month: 'long', day: 'numeric', year: 'numeric'
}).format(new Date());
