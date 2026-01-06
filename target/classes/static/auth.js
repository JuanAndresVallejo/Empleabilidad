const authState = {
  accessToken: localStorage.getItem("accessToken"),
  refreshToken: localStorage.getItem("refreshToken")
};

const setStatus = (id, message) => {
  const el = document.getElementById(id);
  if (el) {
    el.textContent = message;
  }
};

const saveTokens = (data) => {
  authState.accessToken = data.accessToken;
  authState.refreshToken = data.refreshToken;
  localStorage.setItem("accessToken", data.accessToken);
  localStorage.setItem("refreshToken", data.refreshToken);
};

const handleAuth = async (endpoint, payload, statusId) => {
  const res = await fetch(`/api/auth/${endpoint}`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload)
  });

  if (!res.ok) {
    let message = `${endpoint} failed`;
    try {
      const data = await res.json();
      if (data && data.message) {
        message = data.message;
      }
    } catch (err) {
      // ignore parsing errors
    }
    setStatus(statusId, message);
    return;
  }

  const data = await res.json();
  saveTokens(data);
  window.location.href = "/index.html";
};

if (authState.accessToken) {
  window.location.href = "/index.html";
}

const loginBtn = document.getElementById("loginBtn");
if (loginBtn) {
  loginBtn.addEventListener("click", () => {
    const username = document.getElementById("username").value;
    const password = document.getElementById("password").value;
    handleAuth("login", { username, password }, "authStatus");
  });
}

const registerBtn = document.getElementById("registerBtn");
if (registerBtn) {
  registerBtn.addEventListener("click", () => {
    const username = document.getElementById("username").value;
    const email = document.getElementById("email").value;
    const password = document.getElementById("password").value;
    const role = document.getElementById("role").value;
    handleAuth("register", { username, email, password, role }, "authStatus");
  });
}
