import { useEffect, useState } from "react";
import api from "../lib/api";
import { useAuth } from "../context/AuthContext";

export default function SettingsPage() {
  const { refreshUser } = useAuth();
  const [profile, setProfile] = useState(null);
  const [saved, setSaved] = useState(false);

  useEffect(() => {
    async function load() {
      const { data } = await api.get("/users/me");
      setProfile(data);
    }
    load();
  }, []);

  const handleSubmit = async (event) => {
    event.preventDefault();
    await api.put("/users/me", {
      fullName: profile.fullName,
      currencyPreference: profile.currencyPreference,
      timezone: profile.timezone,
    });
    await refreshUser();
    setSaved(true);
    window.setTimeout(() => setSaved(false), 1800);
  };

  if (!profile) {
    return <div className="surface-card p-8">Loading profile...</div>;
  }

  return (
    <div className="surface-card p-6 md:p-8">
      <div className="pill-label">Profile and settings</div>
      <h1 className="mt-5 font-display text-4xl">Your account defaults</h1>
      <p className="mt-4 max-w-2xl text-sm leading-7 text-ink/60">Keep your identity, preferred currency, and timezone aligned with how your groups operate.</p>
      <form className="mt-8 grid gap-4 md:grid-cols-2" onSubmit={handleSubmit}>
        <input className="form-input md:col-span-2" value={profile.fullName} onChange={(event) => setProfile({ ...profile, fullName: event.target.value })} />
        <input className="form-input md:col-span-2" value={profile.email} disabled />
        <input className="form-input" value={profile.currencyPreference} onChange={(event) => setProfile({ ...profile, currencyPreference: event.target.value })} />
        <input className="form-input" value={profile.timezone} onChange={(event) => setProfile({ ...profile, timezone: event.target.value })} />
        <div className="rounded-2xl bg-white/80 px-4 py-4 text-sm text-ink/60">Unread notifications: <span className="font-semibold text-ink">{profile.unreadNotifications}</span></div>
        <div className="rounded-2xl bg-white/80 px-4 py-4 text-sm text-ink/60">Avatar color: <span className="inline-block h-4 w-4 rounded-full align-middle" style={{ backgroundColor: profile.avatarColor }} /></div>
        <button className="primary-button md:col-span-2" type="submit">Save changes</button>
        {saved ? <div className="rounded-2xl bg-moss/10 px-4 py-3 text-sm text-moss md:col-span-2">Profile updated.</div> : null}
      </form>
    </div>
  );
}
