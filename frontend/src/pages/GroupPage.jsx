import { useEffect, useMemo, useState } from "react";
import { useParams } from "react-router-dom";
import { ArrowRightLeft, Copy, Plus, Users } from "lucide-react";
import api from "../lib/api";
import { useAuth } from "../context/AuthContext";
import { formatCurrency, initials } from "../lib/formatters";
import AddExpenseModal from "../components/group/AddExpenseModal";
import ExpenseCard from "../components/group/ExpenseCard";
import BalanceRow from "../components/ui/BalanceRow";

export default function GroupPage() {
  const { groupId } = useParams();
  const { user } = useAuth();
  const [group, setGroup] = useState(null);
  const [loading, setLoading] = useState(true);
  const [openModal, setOpenModal] = useState(false);
  const [busySettlement, setBusySettlement] = useState(null);
  const [copied, setCopied] = useState(false);

  const loadGroup = async () => {
    const { data } = await api.get(`/groups/${groupId}`);
    setGroup(data);
    setLoading(false);
  };

  useEffect(() => {
    loadGroup();
    const intervalId = window.setInterval(loadGroup, 10000);
    return () => window.clearInterval(intervalId);
  }, [groupId]);

  const inviteLink = useMemo(() => group ? `${window.location.origin}/invite/${group.inviteCode}` : "", [group]);

  const settleSuggestion = async (suggestion) => {
    try {
      setBusySettlement(`${suggestion.fromUserId}-${suggestion.toUserId}`);
      await api.post("/expenses/settlements", {
        groupId: Number(groupId),
        fromUserId: suggestion.fromUserId,
        toUserId: suggestion.toUserId,
        amount: Number(suggestion.amount),
        note: "Settled from suggested transaction",
      });
      await loadGroup();
    } finally {
      setBusySettlement(null);
    }
  };

  const copyInviteLink = async () => {
    await navigator.clipboard.writeText(inviteLink);
    setCopied(true);
    window.setTimeout(() => setCopied(false), 1800);
  };

  if (loading) {
    return <div className="surface-card p-8">Loading group...</div>;
  }

  const currency = user?.currencyPreference ?? group.defaultCurrency ?? "USD";
  const canShareInvite = group.currentUserRole === "OWNER";

  return (
    <div className="space-y-4">
      <AddExpenseModal open={openModal} onClose={() => setOpenModal(false)} group={group} onCreated={loadGroup} />

      <section className="surface-card p-6 md:p-8">
        <div className="flex flex-col gap-6 xl:flex-row xl:items-end xl:justify-between">
          <div>
            <div className="pill-label">Group workspace</div>
            <h1 className="mt-5 font-display text-4xl md:text-5xl">{group.name}</h1>
            <p className="mt-4 max-w-3xl text-sm leading-7 text-ink/65">{group.description}</p>
          </div>
          <div className="flex flex-wrap gap-3">
            <button className="secondary-button gap-2"><Users className="h-4 w-4" />{group.members.length} members</button>
            {canShareInvite ? (
              <button className="secondary-button gap-2" onClick={copyInviteLink}>
                <Copy className="h-4 w-4" />
                {copied ? "Invite copied" : "Copy invite"}
              </button>
            ) : null}
            <button className="primary-button gap-2" onClick={() => setOpenModal(true)}><Plus className="h-4 w-4" />Add expense</button>
          </div>
        </div>
        {canShareInvite ? (
          <div className="mt-6 rounded-2xl border border-ink/6 bg-white/75 px-4 py-4 text-sm text-ink/65">
            Share this with friends to join: <span className="font-semibold text-ink">{inviteLink}</span>
          </div>
        ) : null}
      </section>

      <section className="grid gap-4 xl:grid-cols-[0.95fr,1.05fr]">
        <div className="space-y-4">
          <div className="surface-card p-5">
            <div className="text-sm font-semibold uppercase tracking-[0.18em] text-ink/45">Your balances</div>
            <div className="mt-5 space-y-3">
              {group.balances.length ? group.balances.map((balance) => (
                <BalanceRow key={`${balance.groupName}-${balance.otherUserId}-${balance.direction}`} balance={balance} currency={currency} />
              )) : <div className="rounded-2xl bg-moss/10 px-4 py-5 text-sm text-moss">You are fully settled in this group.</div>}
            </div>
          </div>

          <div className="surface-card p-5">
            <div className="flex items-center gap-2 text-sm font-semibold uppercase tracking-[0.18em] text-ink/45">
              <ArrowRightLeft className="h-4 w-4" />
              Simplified settlements
            </div>
            <div className="mt-5 space-y-3">
              {group.settlementSuggestions.length ? group.settlementSuggestions.map((suggestion) => (
                <div key={`${suggestion.fromUserId}-${suggestion.toUserId}`} className="rounded-2xl border border-ink/6 bg-white/80 p-4">
                  <div className="font-semibold text-ink">{suggestion.fromUserName} pays {suggestion.toUserName}</div>
                  <div className="mt-2 text-sm text-ink/60">{formatCurrency(suggestion.amount, currency)} in one minimized transaction.</div>
                  <button className="secondary-button mt-4" onClick={() => settleSuggestion(suggestion)}>
                    {busySettlement === `${suggestion.fromUserId}-${suggestion.toUserId}` ? "Recording..." : "Mark settled"}
                  </button>
                </div>
              )) : <div className="rounded-2xl bg-moss/10 px-4 py-5 text-sm text-moss">No suggested settlements right now.</div>}
            </div>
          </div>

          <div className="surface-card p-5">
            <div className="text-sm font-semibold uppercase tracking-[0.18em] text-ink/45">Members</div>
            <div className="mt-5 grid gap-3 md:grid-cols-2">
              {group.members.map((member) => (
                <div key={member.id} className="rounded-2xl border border-ink/6 bg-white/80 px-4 py-3">
                  <div className="flex items-center gap-3">
                    <div className="grid h-12 w-12 place-items-center rounded-2xl text-sm font-bold text-white" style={{ backgroundColor: member.avatarColor }}>
                      {initials(member.fullName)}
                    </div>
                    <div>
                      <div className="font-semibold text-ink">{member.fullName}</div>
                      <div className="text-sm text-ink/55">{member.role}</div>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          </div>
        </div>

        <div className="space-y-4">
          <div className="surface-card p-5">
            <div className="text-sm font-semibold uppercase tracking-[0.18em] text-ink/45">Expense timeline</div>
            <div className="mt-5 space-y-4">
              {group.expenses.map((expense) => <ExpenseCard key={expense.id} expense={expense} currency={currency} />)}
            </div>
          </div>

          <div className="surface-card p-5">
            <div className="text-sm font-semibold uppercase tracking-[0.18em] text-ink/45">Group activity</div>
            <div className="mt-5 space-y-3">
              {group.activity.map((item) => (
                <div key={item.id} className="rounded-2xl border border-ink/6 bg-white/80 px-4 py-4">
                  <div className="font-semibold text-ink">{item.title}</div>
                  <div className="mt-2 text-sm leading-7 text-ink/60">{item.description}</div>
                </div>
              ))}
            </div>
          </div>
        </div>
      </section>
    </div>
  );
}
