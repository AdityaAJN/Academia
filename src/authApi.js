// Same-origin requests use the Vite proxy in development and a reverse proxy in production.
class AuthError extends Error {
  constructor(message, status, code) {
    super(message);
    this.name = "AuthError";
    this.status = status;
    this.code = code;
  }
}

async function request(path, options = {}) {
  let response;
  try {
    response = await fetch(`/api/auth/${path}`, {
      credentials: "same-origin",
      cache: "no-store",
      ...options,
    });
  } catch {
    throw new AuthError("Cannot reach the server. Make sure the Spring Boot backend is running.");
  }
  const data = response.headers.get("content-type")?.includes("application/json")
    ? await response.json()
    : null;
  if (!response.ok) {
    const fallback = response.status === 401 ? "Please sign in."
      : response.status === 403 ? "Request not authorized. Please try again."
      : "Server error. Please try again.";
    throw new AuthError(data?.message || fallback, response.status, data?.code);
  }
  return data;
}

async function post(path, body = {}) {
  const csrf = await request("csrf");
  if (!csrf?.token || !csrf?.headerName) {
    throw new AuthError("Authentication server is not available.");
  }
  return request(path, {
    method: "POST",
    headers: { "Content-Type": "application/json", [csrf.headerName]: csrf.token },
    body: JSON.stringify(body),
  });
}

export const authApi = {
  register: (body) => post("register", body),
  login: (body) => post("login", body),
  verifyEmail: (body) => post("verify-email", body),
  resendOtp: (body) => post("resend-otp", body),
  me: () => request("me"),
  logout: () => post("logout"),
};
