import { useState } from "react";
import { Link, useNavigate, useSearchParams } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import api from "../lib/api";

export default function LoginPage() {
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const inviteCode = searchParams.get("invite");
  const { login } = useAuth();
  const [form, setForm] = useState({ email: "alex@splitsmart.dev", password: "Password123!" });
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (event) => {
    event.preventDefault();
    try {
      setLoading(true);
      setError("");
      await login(form);
      if (inviteCode) {
        const { data } = await api.post(`/groups/invites/${inviteCode}/accept`);
        navigate(`/app/groups/${data.id}`);
        return;
      }
      navigate("/app");
    } catch (requestError) {
      setError(requestError.response?.data?.message ?? "Unable to sign in.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="grid min-h-screen place-items-center px-4 py-8">
      <div className="surface-card w-full max-w-md p-8 md:p-10">
        <div className="pill-label">Welcome back</div>
        <h1 className="mt-6 font-display text-4xl">Sign in to SplitSmart</h1>
        <p className="mt-3 text-sm leading-7 text-ink/65">Use the seeded demo account or your own JWT-backed workspace.</p>
        {inviteCode ? <div className="mt-4 rounded-2xl bg-moss/10 px-4 py-3 text-sm text-moss">You will join the invited group after signing in.</div> : null}
        <form className="mt-8 space-y-4" onSubmit={handleSubmit}>
          <input className="form-input" placeholder="Email" value={form.email} onChange={(event) => setForm({ ...form, email: event.target.value })} />
          <input className="form-input" type="password" placeholder="Password" value={form.password} onChange={(event) => setForm({ ...form, password: event.target.value })} />
          {error ? <div className="rounded-2xl bg-coral/10 px-4 py-3 text-sm text-coral">{error}</div> : null}
          <button className="primary-button w-full" disabled={loading} type="submit">{loading ? "Signing in..." : "Sign in"}</button>
        </form>
        <div className="mt-6 text-sm text-ink/60">
          Need an account? <Link className="font-semibold text-ink" to={inviteCode ? `/signup?invite=${inviteCode}` : "/signup"}>Create one</Link>
        </div>
      </div>
    </div>
  );
}
