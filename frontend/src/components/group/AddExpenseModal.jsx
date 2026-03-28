import { useEffect, useMemo, useState } from "react";
import api from "../../lib/api";

const categories = ["FOOD", "TRAVEL", "HOUSING", "ENTERTAINMENT", "GROCERIES", "UTILITIES", "WORK", "HEALTH", "OTHER"];
const splitTypes = ["EQUAL", "EXACT", "PERCENTAGE"];

export default function AddExpenseModal({ open, onClose, group, onCreated }) {
  const initialSplits = useMemo(() => group?.members?.map((member) => ({ userId: member.id, amount: "", percentage: "" })) ?? [], [group]);
  const [form, setForm] = useState({
    title: "",
    notes: "",
    category: "FOOD",
    amount: "",
    expenseDate: new Date().toISOString().slice(0, 10),
    paidByUserId: group?.members?.[0]?.id ?? null,
    splitType: "EQUAL",
    recurring: false,
    recurringFrequency: "MONTHLY",
  });
  const [splits, setSplits] = useState(initialSplits);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (open && group) {
      setForm({
        title: "",
        notes: "",
        category: "FOOD",
        amount: "",
        expenseDate: new Date().toISOString().slice(0, 10),
        paidByUserId: group.members[0]?.id ?? null,
        splitType: "EQUAL",
        recurring: false,
        recurringFrequency: "MONTHLY",
      });
      setSplits(group.members.map((member) => ({ userId: member.id, amount: "", percentage: "" })));
      setError("");
    }
  }, [open, group]);

  if (!open || !group) return null;

  const updateSplit = (userId, key, value) => {
    setSplits((current) => current.map((split) => split.userId === userId ? { ...split, [key]: value } : split));
  };

  const handleSubmit = async (event) => {
    event.preventDefault();
    try {
      setLoading(true);
      setError("");
      await api.post("/expenses", {
        groupId: group.id,
        title: form.title,
        notes: form.notes,
        category: form.category,
        amount: Number(form.amount),
        expenseDate: form.expenseDate,
        paidByUserId: Number(form.paidByUserId),
        splitType: form.splitType,
        recurring: form.recurring,
        recurringFrequency: form.recurring ? form.recurringFrequency : "NONE",
        splits: splits.map((split) => ({
          userId: split.userId,
          amount: split.amount === "" ? null : Number(split.amount),
          percentage: split.percentage === "" ? null : Number(split.percentage),
        })),
      });
      await onCreated();
      onClose();
    } catch (requestError) {
      setError(requestError.response?.data?.message ?? "Unable to add expense.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 grid place-items-center bg-ink/35 px-4 py-6 backdrop-blur-sm">
      <div className="surface-card max-h-[90vh] w-full max-w-3xl overflow-y-auto p-6 md:p-8">
        <div className="flex items-center justify-between">
          <div>
            <div className="pill-label">Add expense</div>
            <div className="mt-3 font-display text-3xl">Record shared spend</div>
          </div>
          <button className="secondary-button" type="button" onClick={onClose}>Close</button>
        </div>

        <form className="mt-8 grid gap-4 md:grid-cols-2" onSubmit={handleSubmit}>
          <input className="form-input md:col-span-2" placeholder="Expense title" value={form.title} onChange={(event) => setForm({ ...form, title: event.target.value })} />
          <input className="form-input" type="number" step="0.01" min="0" placeholder="Amount" value={form.amount} onChange={(event) => setForm({ ...form, amount: event.target.value })} />
          <input className="form-input" type="date" value={form.expenseDate} onChange={(event) => setForm({ ...form, expenseDate: event.target.value })} />
          <select className="form-input" value={form.category} onChange={(event) => setForm({ ...form, category: event.target.value })}>
            {categories.map((category) => <option key={category}>{category}</option>)}
          </select>
          <select className="form-input" value={form.paidByUserId ?? ""} onChange={(event) => setForm({ ...form, paidByUserId: event.target.value })}>
            {group.members.map((member) => <option key={member.id} value={member.id}>{member.fullName}</option>)}
          </select>
          <select className="form-input" value={form.splitType} onChange={(event) => setForm({ ...form, splitType: event.target.value })}>
            {splitTypes.map((type) => <option key={type}>{type}</option>)}
          </select>
          <label className="flex items-center gap-3 rounded-2xl border border-ink/10 bg-white px-4 py-3 text-sm font-semibold text-ink">
            <input type="checkbox" checked={form.recurring} onChange={(event) => setForm({ ...form, recurring: event.target.checked })} />
            Recurring expense
          </label>
          {form.recurring ? (
            <select className="form-input md:col-span-2" value={form.recurringFrequency} onChange={(event) => setForm({ ...form, recurringFrequency: event.target.value })}>
              <option value="WEEKLY">WEEKLY</option>
              <option value="MONTHLY">MONTHLY</option>
            </select>
          ) : null}
          <textarea className="form-input min-h-28 md:col-span-2" placeholder="Notes" value={form.notes} onChange={(event) => setForm({ ...form, notes: event.target.value })} />

          <div className="md:col-span-2">
            <div className="mb-3 text-sm font-semibold uppercase tracking-[0.18em] text-ink/45">Split details</div>
            <div className="space-y-3">
              {group.members.map((member) => {
                const split = splits.find((entry) => entry.userId === member.id);
                return (
                  <div key={member.id} className="grid gap-3 rounded-2xl border border-ink/8 bg-white/85 p-4 md:grid-cols-[1fr,180px]">
                    <div>
                      <div className="font-semibold text-ink">{member.fullName}</div>
                      <div className="text-sm text-ink/55">{member.email}</div>
                    </div>
                    {form.splitType === "EXACT" ? (
                      <input className="form-input" type="number" step="0.01" min="0" placeholder="Amount" value={split?.amount ?? ""} onChange={(event) => updateSplit(member.id, "amount", event.target.value)} />
                    ) : form.splitType === "PERCENTAGE" ? (
                      <input className="form-input" type="number" step="0.01" min="0" max="100" placeholder="Percentage" value={split?.percentage ?? ""} onChange={(event) => updateSplit(member.id, "percentage", event.target.value)} />
                    ) : (
                      <div className="grid place-items-center rounded-2xl bg-sand px-4 py-3 text-sm font-semibold text-ink/65">Equal split</div>
                    )}
                  </div>
                );
              })}
            </div>
          </div>

          {error ? <div className="rounded-2xl bg-coral/10 px-4 py-3 text-sm text-coral md:col-span-2">{error}</div> : null}
          <div className="flex gap-3 md:col-span-2">
            <button className="secondary-button flex-1" type="button" onClick={onClose}>Cancel</button>
            <button className="primary-button flex-1" disabled={loading} type="submit">{loading ? "Saving expense..." : "Save expense"}</button>
          </div>
        </form>
      </div>
    </div>
  );
}
