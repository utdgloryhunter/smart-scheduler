import { useState } from "react";
import { Link, useNavigate, useSearchParams } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import api from "../lib/api";

export default function SignupPage() {
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const inviteCode = searchParams.get("invite");
  const { signup } = useAuth();
  const [form, setForm] = useState({
    fullName: "",
    email: "",
    password: "",
    currencyPreference: "USD",
    timezone: Intl.DateTimeFormat().resolvedOptions().timeZone || "Asia/Kolkata",
  });
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (event) => {
    event.preventDefault();
    try {
      setLoading(true);
      setError("");
      await signup(form);
      if (inviteCode) {
        const { data } = await api.post(`/groups/invites/${inviteCode}/accept`);
        navigate(`/app/groups/${data.id}`);
        return;
      }
      navigate("/app");
    } catch (requestError) {
      setError(requestError.response?.data?.message ?? "Unable to create account.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="grid min-h-screen place-items-center px-4 py-8">
      <div className="surface-card w-full max-w-xl p-8 md:p-10">
        <div className="pill-label">Create account</div>
        <h1 className="mt-6 font-display text-4xl">Start a calmer shared-spend workflow</h1>
        {inviteCode ? <div className="mt-4 rounded-2xl bg-moss/10 px-4 py-3 text-sm text-moss">Create your account and you will join the invited group automatically.</div> : null}
        <form className="mt-8 grid gap-4 md:grid-cols-2" onSubmit={handleSubmit}>
          <input className="form-input md:col-span-2" placeholder="Full name" value={form.fullName} onChange={(event) => setForm({ ...form, fullName: event.target.value })} />
          <input className="form-input md:col-span-2" placeholder="Email" value={form.email} onChange={(event) => setForm({ ...form, email: event.target.value })} />
          <input className="form-input" type="password" placeholder="Password" value={form.password} onChange={(event) => setForm({ ...form, password: event.target.value })} />
          <input className="form-input" placeholder="Currency" value={form.currencyPreference} onChange={(event) => setForm({ ...form, currencyPreference: event.target.value })} />
          <input className="form-input md:col-span-2" placeholder="Timezone" value={form.timezone} onChange={(event) => setForm({ ...form, timezone: event.target.value })} />
          {error ? <div className="rounded-2xl bg-coral/10 px-4 py-3 text-sm text-coral md:col-span-2">{error}</div> : null}
          <button className="primary-button md:col-span-2" disabled={loading} type="submit">{loading ? "Creating account..." : "Create account"}</button>
        </form>
        <div className="mt-6 text-sm text-ink/60">
          Already have an account? <Link className="font-semibold text-ink" to={inviteCode ? `/login?invite=${inviteCode}` : "/login"}>Sign in</Link>
        </div>
      </div>
    </div>
  );
}
