import { test } from "node:test";
import assert from "node:assert/strict";
import { authApi } from "./authApi.js";

test("registration sends JSON and includes the server-issued CSRF header", async (t) => {
  const calls = [];
  t.mock.method(globalThis, "fetch", async (path, options) => {
    calls.push({ path, options });
    return Response.json(path.endsWith("/csrf")
      ? { token: "test-token", headerName: "X-CSRF-TOKEN" }
      : { email: "test@example.com", message: "OTP sent" });
  });
  const result = await authApi.register({ name: "Test", email: "test@example.com", password: "testPassword", role: "STUDENT" });
  assert.equal(result.email, "test@example.com");
  assert.deepEqual(calls.map(call => call.path), ["/api/auth/csrf", "/api/auth/register"]);
  assert.equal(calls[1].options.headers["X-CSRF-TOKEN"], "test-token");
  assert.equal(calls[1].options.credentials, "same-origin");
  assert.equal(JSON.parse(calls[1].options.body).role, "STUDENT");
});

test("login propagates the backend verification-required code", async (t) => {
  t.mock.method(globalThis, "fetch", async (path) => path.endsWith("/csrf")
    ? Response.json({ token: "token", headerName: "X-CSRF-TOKEN" })
    : Response.json({ code: "EMAIL_NOT_VERIFIED", message: "Verify email" }, { status: 403 }));
  await assert.rejects(authApi.login({ email: "test@example.com", password: "testPassword" }),
    error => error.status === 403 && error.code === "EMAIL_NOT_VERIFIED");
});

test("missing backend produces a readable error", async (t) => {
  t.mock.method(globalThis, "fetch", async () => { throw new Error("offline"); });
  await assert.rejects(authApi.me(), /Cannot reach the server/);
});
