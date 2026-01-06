const state = {
  accessToken: localStorage.getItem("accessToken"),
  refreshToken: localStorage.getItem("refreshToken"),
  selectedProjectId: null,
  selectedUserId: null
};

const setStatus = (id, message) => {
  const el = document.getElementById(id);
  if (el) {
    el.textContent = message;
  }
};

const decodeJwt = (token) => {
  if (!token) {
    return null;
  }
  try {
    const payload = token.split(".")[1];
    const decoded = atob(payload.replace(/-/g, "+").replace(/_/g, "/"));
    return JSON.parse(decoded);
  } catch (err) {
    return null;
  }
};

const saveTokens = (tokens) => {
  state.accessToken = tokens.accessToken;
  state.refreshToken = tokens.refreshToken;
  localStorage.setItem("accessToken", tokens.accessToken);
  localStorage.setItem("refreshToken", tokens.refreshToken);
};

const clearTokens = () => {
  state.accessToken = null;
  state.refreshToken = null;
  localStorage.removeItem("accessToken");
  localStorage.removeItem("refreshToken");
};

const authHeaders = () => {
  if (!state.accessToken) {
    return {};
  }
  return { Authorization: `Bearer ${state.accessToken}` };
};

const parseErrorMessage = async (res, fallback) => {
  const data = await res.json().catch(() => ({}));
  return data.detail || data.message || fallback;
};

const refreshTokens = async () => {
  if (!state.refreshToken) {
    return false;
  }
  const res = await fetch("/api/auth/refresh", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ refreshToken: state.refreshToken })
  });
  if (!res.ok) {
    clearTokens();
    updateAuthUI();
    return false;
  }
  const data = await res.json();
  saveTokens(data);
  return true;
};

const fetchJson = async (url, options = {}, retry = true) => {
  const res = await fetch(url, options);
  if (res.status === 401 && retry && state.refreshToken) {
    const refreshed = await refreshTokens();
    if (refreshed) {
      const retryOptions = {
        ...options,
        headers: {
          ...(options.headers || {}),
          ...authHeaders()
        }
      };
      return fetchJson(url, retryOptions, false);
    }
  }
  return res;
};

const updateAuthUI = () => {
  const badge = document.getElementById("authBadge");
  const authSection = document.getElementById("authSection");
  const appSection = document.getElementById("appSection");
  const adminSection = document.getElementById("adminSection");
  const userProjectsCard = document.getElementById("userProjectsCard");
  const userTasksCard = document.getElementById("userTasksCard");
  const logoutBtn = document.getElementById("logoutBtn");
  const payload = decodeJwt(state.accessToken);

  if (state.accessToken && payload) {
    badge.textContent = `Authenticated as ${payload.role}`;
    authSection.classList.add("hidden");
    appSection.classList.remove("hidden");
    logoutBtn.classList.remove("hidden");
    if (payload.role === "ADMIN") {
      adminSection.classList.remove("hidden");
      userProjectsCard.classList.add("hidden");
      userTasksCard.classList.add("hidden");
    } else {
      adminSection.classList.add("hidden");
      userProjectsCard.classList.remove("hidden");
      userTasksCard.classList.remove("hidden");
    }
    if (payload.role !== "ADMIN") {
      loadProjects();
    }
  } else {
    badge.textContent = "Not authenticated";
    authSection.classList.remove("hidden");
    appSection.classList.add("hidden");
    adminSection.classList.add("hidden");
    logoutBtn.classList.add("hidden");
  }
};

const showTab = (tab) => {
  const loginTab = document.getElementById("loginTab");
  const registerTab = document.getElementById("registerTab");
  const loginPanel = document.getElementById("loginPanel");
  const registerPanel = document.getElementById("registerPanel");

  if (tab === "login") {
    loginTab.classList.add("active");
    registerTab.classList.remove("active");
    loginPanel.classList.remove("hidden");
    registerPanel.classList.add("hidden");
  } else {
    registerTab.classList.add("active");
    loginTab.classList.remove("active");
    registerPanel.classList.remove("hidden");
    loginPanel.classList.add("hidden");
  }
};

const selectRole = (role) => {
  const roleUser = document.getElementById("roleUser");
  const roleAdmin = document.getElementById("roleAdmin");
  const roleInput = document.getElementById("registerRole");

  if (role === "ADMIN") {
    roleAdmin.classList.add("active");
    roleUser.classList.remove("active");
    roleInput.value = "ADMIN";
  } else {
    roleUser.classList.add("active");
    roleAdmin.classList.remove("active");
    roleInput.value = "USER";
  }
};

const handleAuth = async (endpoint, payload) => {
  const res = await fetch(`/api/auth/${endpoint}`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload)
  });

  if (!res.ok) {
    const message = await parseErrorMessage(res, `${endpoint} failed`);
    setStatus("authStatus", message);
    return;
  }

  const data = await res.json();
  saveTokens(data);
  setStatus("authStatus", "Authenticated successfully");
  updateAuthUI();
};

const loadProjects = async () => {
  const res = await fetchJson("/api/projects", { headers: { ...authHeaders() } });
  if (!res.ok) {
    setStatus("projectStatus", await parseErrorMessage(res, "Failed to load projects"));
    return;
  }
  const projects = await res.json();
  const list = document.getElementById("projectsList");
  const select = document.getElementById("projectSelect");
  list.innerHTML = "";
  select.innerHTML = '<option value="">Select a project</option>';
  projects.forEach((project) => {
    const item = document.createElement("div");
    item.className = "project-item";
    item.textContent = `${project.name} · ${project.progressStatus} · ${project.status}`;
    item.addEventListener("click", () => {
      select.value = project.id;
      state.selectedProjectId = project.id;
      loadTasks(project.id);
    });
    list.appendChild(item);

    const option = document.createElement("option");
    option.value = project.id;
    option.textContent = `${project.name} (${project.progressStatus})`;
    select.appendChild(option);
  });
  if (state.selectedProjectId) {
    select.value = state.selectedProjectId;
    loadTasks(state.selectedProjectId);
  }
};

const loadTasks = async (projectId) => {
  if (!projectId) {
    return;
  }
  const res = await fetchJson(`/api/projects/${projectId}/tasks`, { headers: { ...authHeaders() } });
  if (!res.ok) {
    setStatus("taskStatus", await parseErrorMessage(res, "Failed to load tasks"));
    return;
  }
  const tasks = await res.json();
  const list = document.getElementById("tasksList");
  list.innerHTML = "";
  tasks.forEach((task) => {
    const item = document.createElement("div");
    item.className = "task-item";
    item.textContent = `${task.title} · ${task.completed ? "Done" : "Open"}`;
    item.addEventListener("click", () => {
      document.getElementById("taskId").value = task.id;
      document.getElementById("taskRename").value = task.title;
    });
    list.appendChild(item);
  });
};

const loadUsers = async () => {
  const res = await fetchJson("/api/admin/users", { headers: { ...authHeaders() } });
  if (!res.ok) {
    setStatus("adminStatus", await parseErrorMessage(res, "Failed to load users"));
    return;
  }
  const users = await res.json();
  const cards = document.getElementById("userCards");
  cards.innerHTML = "";
  users.forEach((user) => {
    const card = document.createElement("div");
    card.className = "user-card";
    card.textContent = `${user.username} · ${user.role}`;
    card.addEventListener("click", () => {
      document.querySelectorAll(".user-card").forEach((el) => el.classList.remove("active"));
      card.classList.add("active");
      state.selectedUserId = user.id;
      document.getElementById("userDetailTitle").textContent = user.username;
      document.getElementById("userDetailMeta").textContent = `${user.email} · ${user.role}`;
      loadUserProjects(user.id);
    });
    cards.appendChild(card);
  });
};

const loadUserProjects = async (userId) => {
  if (!userId) {
    return;
  }
  const res = await fetchJson(`/api/admin/users/${userId}/projects`, { headers: { ...authHeaders() } });
  if (!res.ok) {
    setStatus("adminStatus", await parseErrorMessage(res, "Failed to load user projects"));
    return;
  }
  const projects = await res.json();
  const list = document.getElementById("userProjectsList");
  list.innerHTML = "";
  await Promise.all(projects.map(async (project) => {
    const projectItem = document.createElement("div");
    projectItem.className = "project-item";
    projectItem.textContent = `${project.name} · ${project.progressStatus}`;
    list.appendChild(projectItem);

    const tasksRes = await fetchJson(`/api/projects/${project.id}/tasks`, { headers: { ...authHeaders() } });
    if (tasksRes.ok) {
      const tasks = await tasksRes.json();
      tasks.forEach((task) => {
        const taskItem = document.createElement("div");
        taskItem.className = "task-item";
        taskItem.textContent = `${task.title} · ${task.completed ? "Done" : "Open"}`;
        list.appendChild(taskItem);
      });
    }
  }));
};

// Auth events

document.getElementById("loginBtn").addEventListener("click", () => {
  const username = document.getElementById("loginUsername").value.trim();
  const password = document.getElementById("loginPassword").value.trim();
  handleAuth("login", { username, password });
});

document.getElementById("registerBtn").addEventListener("click", () => {
  const username = document.getElementById("registerUsername").value.trim();
  const email = document.getElementById("registerEmail").value.trim();
  const password = document.getElementById("registerPassword").value.trim();
  const role = document.getElementById("registerRole").value;
  handleAuth("register", { username, email, password, role });
});

document.getElementById("logoutBtn").addEventListener("click", async () => {
  if (state.refreshToken) {
    await fetch("/api/auth/logout", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ refreshToken: state.refreshToken })
    }).catch(() => {});
  }
  clearTokens();
  updateAuthUI();
  setStatus("authStatus", "Logged out");
});

// Tabs & role

document.getElementById("loginTab").addEventListener("click", () => showTab("login"));
document.getElementById("registerTab").addEventListener("click", () => showTab("register"));
document.getElementById("roleUser").addEventListener("click", () => selectRole("USER"));
document.getElementById("roleAdmin").addEventListener("click", () => selectRole("ADMIN"));

// Projects

document.getElementById("loadProjectsBtn").addEventListener("click", loadProjects);

document.getElementById("createProjectBtn").addEventListener("click", async () => {
  const name = document.getElementById("projectName").value.trim();
  const res = await fetchJson("/api/projects", {
    method: "POST",
    headers: { "Content-Type": "application/json", ...authHeaders() },
    body: JSON.stringify({ name })
  });
  if (!res.ok) {
    setStatus("projectStatus", await parseErrorMessage(res, "Failed to create project"));
    return;
  }
  document.getElementById("projectName").value = "";
  setStatus("projectStatus", "Project created");
  loadProjects();
});

document.getElementById("projectSelect").addEventListener("change", (event) => {
  state.selectedProjectId = event.target.value;
  loadTasks(event.target.value);
});

document.getElementById("renameProjectBtn").addEventListener("click", async () => {
  const projectId = document.getElementById("projectSelect").value;
  const name = document.getElementById("projectRename").value.trim();
  if (!projectId) {
    setStatus("projectStatus", "Select a project first");
    return;
  }
  const res = await fetchJson(`/api/projects/${projectId}`, {
    method: "PATCH",
    headers: { "Content-Type": "application/json", ...authHeaders() },
    body: JSON.stringify({ name })
  });
  if (!res.ok) {
    setStatus("projectStatus", await parseErrorMessage(res, "Failed to rename project"));
    return;
  }
  document.getElementById("projectRename").value = "";
  setStatus("projectStatus", "Project renamed");
  loadProjects();
});

document.getElementById("activateProjectBtn").addEventListener("click", async () => {
  const projectId = document.getElementById("projectSelect").value;
  if (!projectId) {
    setStatus("projectStatus", "Select a project first");
    return;
  }
  const res = await fetchJson(`/api/projects/${projectId}/activate`, {
    method: "PATCH",
    headers: { ...authHeaders() }
  });
  if (!res.ok) {
    setStatus("projectStatus", await parseErrorMessage(res, "Failed to activate project"));
    return;
  }
  setStatus("projectStatus", "Project activated");
  loadProjects();
});

document.getElementById("deleteProjectBtn").addEventListener("click", async () => {
  const projectId = document.getElementById("projectSelect").value;
  if (!projectId) {
    setStatus("projectStatus", "Select a project first");
    return;
  }
  const res = await fetchJson(`/api/projects/${projectId}`, {
    method: "DELETE",
    headers: { ...authHeaders() }
  });
  if (!res.ok) {
    setStatus("projectStatus", await parseErrorMessage(res, "Failed to delete project"));
    return;
  }
  setStatus("projectStatus", "Project deleted");
  state.selectedProjectId = null;
  loadProjects();
});

// Tasks

document.getElementById("createTaskBtn").addEventListener("click", async () => {
  const projectId = document.getElementById("projectSelect").value;
  const title = document.getElementById("taskTitle").value.trim();
  if (!projectId) {
    setStatus("taskStatus", "Select a project first");
    return;
  }
  const res = await fetchJson(`/api/projects/${projectId}/tasks`, {
    method: "POST",
    headers: { "Content-Type": "application/json", ...authHeaders() },
    body: JSON.stringify({ title })
  });
  if (!res.ok) {
    setStatus("taskStatus", await parseErrorMessage(res, "Failed to create task"));
    return;
  }
  document.getElementById("taskTitle").value = "";
  setStatus("taskStatus", "Task created");
  loadTasks(projectId);
});

document.getElementById("updateTaskBtn").addEventListener("click", async () => {
  const taskId = document.getElementById("taskId").value;
  const title = document.getElementById("taskRename").value.trim();
  if (!taskId) {
    setStatus("taskStatus", "Task ID required");
    return;
  }
  const res = await fetchJson(`/api/tasks/${taskId}`, {
    method: "PATCH",
    headers: { "Content-Type": "application/json", ...authHeaders() },
    body: JSON.stringify({ title })
  });
  if (!res.ok) {
    setStatus("taskStatus", await parseErrorMessage(res, "Failed to update task"));
    return;
  }
  document.getElementById("taskRename").value = "";
  setStatus("taskStatus", "Task updated");
  loadTasks(state.selectedProjectId);
});

document.getElementById("completeTaskBtn").addEventListener("click", async () => {
  const taskId = document.getElementById("taskId").value;
  if (!taskId) {
    setStatus("taskStatus", "Task ID required");
    return;
  }
  const res = await fetchJson(`/api/tasks/${taskId}/complete`, {
    method: "PATCH",
    headers: { ...authHeaders() }
  });
  if (!res.ok) {
    setStatus("taskStatus", await parseErrorMessage(res, "Failed to complete task"));
    return;
  }
  document.getElementById("taskId").value = "";
  setStatus("taskStatus", "Task completed");
  loadTasks(state.selectedProjectId);
});

document.getElementById("deleteTaskBtn").addEventListener("click", async () => {
  const taskId = document.getElementById("taskId").value;
  if (!taskId) {
    setStatus("taskStatus", "Task ID required");
    return;
  }
  const res = await fetchJson(`/api/tasks/${taskId}`, {
    method: "DELETE",
    headers: { ...authHeaders() }
  });
  if (!res.ok) {
    setStatus("taskStatus", await parseErrorMessage(res, "Failed to delete task"));
    return;
  }
  document.getElementById("taskId").value = "";
  setStatus("taskStatus", "Task deleted");
  loadTasks(state.selectedProjectId);
});

// Admin

document.getElementById("loadUsersBtn").addEventListener("click", loadUsers);

document.getElementById("createUserProjectBtn").addEventListener("click", async () => {
  if (!state.selectedUserId) {
    setStatus("adminStatus", "Select a user first");
    return;
  }
  const name = document.getElementById("adminProjectName").value.trim();
  const res = await fetchJson(`/api/admin/users/${state.selectedUserId}/projects`, {
    method: "POST",
    headers: { "Content-Type": "application/json", ...authHeaders() },
    body: JSON.stringify({ name })
  });
  if (!res.ok) {
    setStatus("adminStatus", await parseErrorMessage(res, "Failed to create project"));
    return;
  }
  document.getElementById("adminProjectName").value = "";
  setStatus("adminStatus", "Project created for user");
  loadUserProjects(state.selectedUserId);
});

updateAuthUI();
showTab("login");
selectRole("USER");
