import { useState } from "react";
import api from "../../lib/api";

export default function CreateGroupModal({ open, onClose, onCreated, currency = "USD" }) {
  const [form, setForm] = useState({
    name: "",
    description: "",
    defaultCurrency: currency,
    memberEmails: "",
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  if (!open) return null;

  const handleClose = () => {
    setForm({ name: "", description: "", defaultCurrency: currency, memberEmails: "" });
    setError("");
    onClose();
  };

  const handleSubmit = async (event) => {
    event.preventDefault();
    try {
      setLoading(true);
      setError("");
      const payload = {
        name: form.name,
        description: form.description,
        defaultCurrency: form.defaultCurrency,
        memberEmails: form.memberEmails
          .split(",")
          .map((item) => item.trim())
          .filter(Boolean),
      };
      const { data } = await api.post("/groups", payload);
      await onCreated(data);
      handleClose();
    } catch (requestError) {
      setError(requestError.response?.data?.message ?? "Unable to create group.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 grid place-items-center bg-ink/35 px-4 py-6 backdrop-blur-sm">
      <div className="surface-card w-full max-w-2xl p-6 md:p-8">
        <div className="flex items-center justify-between">
          <div>
            <div className="pill-label">Create group</div>
            <div className="mt-3 font-display text-3xl">Start a shared space</div>
          </div>
          <button className="secondary-button" type="button" onClick={handleClose}>Close</button>
        </div>

        <form className="mt-8 grid gap-4" onSubmit={handleSubmit}>
          <input className="form-input" placeholder="Group name" value={form.name} onChange={(event) => setForm({ ...form, name: event.target.value })} />
          <textarea className="form-input min-h-28" placeholder="What is this group for?" value={form.description} onChange={(event) => setForm({ ...form, description: event.target.value })} />
          <input className="form-input" placeholder="Currency" value={form.defaultCurrency} onChange={(event) => setForm({ ...form, defaultCurrency: event.target.value.toUpperCase() })} />
          <textarea className="form-input min-h-24" placeholder="Optional: add existing users by email, separated by commas" value={form.memberEmails} onChange={(event) => setForm({ ...form, memberEmails: event.target.value })} />
          {error ? <div className="rounded-2xl bg-coral/10 px-4 py-3 text-sm text-coral">{error}</div> : null}
          <div className="flex gap-3">
            <button className="secondary-button flex-1" type="button" onClick={handleClose}>Cancel</button>
            <button className="primary-button flex-1" disabled={loading} type="submit">{loading ? "Creating..." : "Create group"}</button>
          </div>
        </form>
      </div>
    </div>
  );
}
