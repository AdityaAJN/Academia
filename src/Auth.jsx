import { useEffect, useState } from "react";
import { MailCheck } from "lucide-react";
import { authApi } from "./authApi";

export default function Auth({ onLogin, initialError = "" }) {
  const [mode, setMode] = useState("login");
  const [role, setRole] = useState("STUDENT");
  const [name, setName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [otp, setOtp] = useState("");
  const [error, setError] = useState(initialError);
  const [message, setMessage] = useState("");
  const [busy, setBusy] = useState(false);
  const [cooldown, setCooldown] = useState(0);

  useEffect(() => {
    if (cooldown === 0) return;
    const timer = setTimeout(() => setCooldown(value => Math.max(0, value - 1)), 1000);
    return () => clearTimeout(timer);
  }, [cooldown]);

  function switchMode(nextMode) {
    setMode(nextMode);
    setError("");
    setMessage("");
    setOtp("");
    setPassword("");
    setShowPassword(false);
  }

  async function submit(event) {
    event.preventDefault();
    if (busy) return;
    setBusy(true);
    setError("");
    setMessage("");
    const credentials = { email: email.trim().toLowerCase(), password };
    try {
      if (mode === "register") {
        const result = await authApi.register({ ...credentials, name: name.trim(), role });
        setEmail(result.email);
        setMode("verify");
        setCooldown(60);
        setMessage(result.message);
      } else if (mode === "verify") {
        const result = await authApi.verifyEmail({ ...credentials, otp });
        switchMode("login");
        setMessage(result.message);
      } else {
        const account = await authApi.login(credentials);
        onLogin(account);
      }
    } catch (err) {
      if (mode === "login" && err.code === "EMAIL_NOT_VERIFIED") {
        setMode("verify");
        setOtp("");
        setMessage("Your account is not verified. Enter your code, or request a new one below.");
      } else {
        setError(err.message);
      }
    } finally {
      setBusy(false);
    }
  }

  async function resend() {
    if (busy || cooldown > 0) return;
    setBusy(true);
    setError("");
    setMessage("");
    try {
      const result = await authApi.resendOtp({ email: email.trim().toLowerCase(), password });
      setOtp("");
      setCooldown(60);
      setMessage(result.message);
    } catch (err) {
      if (err.code === "RESEND_COOLDOWN") setCooldown(60);
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  const isRegister = mode === "register";
  const isVerify = mode === "verify";
  return (
    <div className="login-page">
      <div className="login-card">
        <div className="login-brand">
          <div className="brand-icon">A</div>
          <h2>Academia<span>Connect</span></h2>
        </div>
        <div className="login-heading">
          {isVerify && <div className="auth-mail-icon"><MailCheck size={30} aria-hidden="true" /></div>}
          <h1>{isRegister ? "Create your account" : isVerify ? "Verify your email" : "Welcome Back!"}</h1>
          {isVerify ? (
            <p>Enter the 6-digit code sent to <strong className="auth-email">{email}</strong>. It expires in 5 minutes.</p>
          ) : <p>{isRegister ? "Join the academia–industry collaboration portal." : "Sign in to access your collaboration portal."}</p>}
        </div>
        {error && <p className="auth-alert auth-error" role="alert">{error}</p>}
        {message && <p className="auth-alert auth-success" role="status">{message}</p>}
        <form onSubmit={submit}>
          {isRegister && <>
            <label>Register as</label>
            <div className="role-pills auth-registration-roles" aria-label="Select your account role">
              {["STUDENT", "RECRUITER"].map(value => (
                <button type="button" key={value} className={`role-pill ${role === value ? "active" : ""}`}
                  aria-pressed={role === value} onClick={() => setRole(value)} disabled={busy}>
                  {value === "STUDENT" ? "Student" : "Recruiter"}
                </button>
              ))}
            </div>
            <label htmlFor="auth-name">Full name</label>
            <input id="auth-name" name="name" autoComplete="name" placeholder="Enter your full name"
              value={name} onChange={e => setName(e.target.value)} maxLength={100} required disabled={busy} />
          </>}
          {isVerify ? <>
            <label htmlFor="auth-otp">Verification code</label>
            <input id="auth-otp" name="otp" className="auth-otp" type="text"
              inputMode="numeric" autoComplete="one-time-code" pattern="[0-9]{6}" maxLength={6}
              placeholder="000000" value={otp} onChange={e => setOtp(e.target.value.replace(/\D/g, "").slice(0, 6))}
              required disabled={busy} />
          </> : <>
            <label htmlFor="auth-email">Email address</label>
            <input id="auth-email" type="email" autoComplete="email" placeholder="you@example.com"
              value={email} onChange={e => setEmail(e.target.value)} maxLength={254} required disabled={busy} />
            <label htmlFor="auth-password">Password</label>
            <div className="password-box">
              <input id="auth-password" type={showPassword ? "text" : "password"}
                autoComplete={isRegister ? "new-password" : "current-password"}
                placeholder={isRegister ? "At least 8 characters" : "Enter your password"}
                value={password} onChange={e => setPassword(e.target.value)}
                minLength={isRegister ? 8 : undefined} maxLength={72} required disabled={busy} />
              <button type="button" onClick={() => setShowPassword(value => !value)} disabled={busy}>
                {showPassword ? "Hide" : "Show"}
              </button>
            </div>
          </>}
          <button className="login-btn auth-submit" type="submit"
            disabled={busy || (isVerify && otp.length !== 6)}>
            {busy ? "Please wait…" : isRegister ? "Create account & send OTP" : isVerify ? "Verify email" : "Sign in →"}
          </button>
        </form>
        {isVerify ? <div className="auth-switch">
          <p>Didn't receive the code?</p>
          <button type="button" className="auth-link" disabled={busy || cooldown > 0} onClick={resend}>
            {cooldown > 0 ? `Resend in ${cooldown}s` : "Resend OTP"}
          </button>
          <button className="auth-link auth-back" type="button" onClick={() => switchMode("login")} disabled={busy}>Back to sign in</button>
        </div> : <div className="auth-switch">
          <span>{isRegister ? "Already have an account?" : "New to the portal?"}</span>{" "}
          <button className="auth-link" type="button" onClick={() => switchMode(isRegister ? "login" : "register")} disabled={busy}>
            {isRegister ? "Sign in" : "Create an account"}
          </button>
        </div>}
        {isRegister && <p className="auth-note">TPO accounts are managed by the institution.</p>}
        <p className="login-footer">Academia–Industry Collaboration Portal</p>
      </div>
    </div>
  );
}
