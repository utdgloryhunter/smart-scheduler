import { useEffect, useState } from "react";
import { Bell, PlusCircle, TrendingUp } from "lucide-react";
import { useNavigate } from "react-router-dom";
import api from "../lib/api";
import { useAuth } from "../context/AuthContext";
import { formatCurrency } from "../lib/formatters";
import StatCard from "../components/ui/StatCard";
import BalanceRow from "../components/ui/BalanceRow";
import GroupCard from "../components/ui/GroupCard";
import CreateGroupModal from "../components/group/CreateGroupModal";

export default function DashboardPage() {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [dashboard, setDashboard] = useState(null);
  const [loading, setLoading] = useState(true);
  const [openCreateGroup, setOpenCreateGroup] = useState(false);

  const loadDashboard = async () => {
    const { data } = await api.get("/dashboard");
    setDashboard(data);
    setLoading(false);
  };

  useEffect(() => {
    loadDashboard();
    const intervalId = window.setInterval(loadDashboard, 15000);
    return () => window.clearInterval(intervalId);
  }, []);

  if (loading) {
    return <div className="surface-card p-8">Loading dashboard...</div>;
  }

  const currency = user?.currencyPreference ?? "USD";

  return (
    <div className="space-y-4">
      <CreateGroupModal
        open={openCreateGroup}
        onClose={() => setOpenCreateGroup(false)}
        currency={currency}
        onCreated={(group) => {
          loadDashboard();
          navigate(`/app/groups/${group.id}`);
        }}
      />

      <section className="surface-card overflow-hidden p-6 md:p-8">
        <div className="flex flex-col gap-6 lg:flex-row lg:items-end lg:justify-between">
          <div>
            <div className="pill-label">Overview</div>
            <h1 className="mt-5 font-display text-4xl md:text-5xl">Good afternoon, {dashboard.user.fullName.split(" ")[0]}.</h1>
            <p className="mt-4 max-w-2xl text-sm leading-7 text-ink/65">
              Your balances, group momentum, and monthly spending are all in one place so you can settle up faster and follow up less.
            </p>
          </div>
          <div className="soft-panel flex items-center gap-4 px-4 py-4">
            <div className="grid h-12 w-12 place-items-center rounded-2xl bg-moss/10 text-moss">
              <TrendingUp className="h-5 w-5" />
            </div>
            <div>
              <div className="text-sm text-ink/55">Monthly spend</div>
              <div className="text-xl font-bold text-ink">{formatCurrency(dashboard.currentMonthSpend, currency)}</div>
            </div>
          </div>
        </div>
      </section>

      <section className="grid gap-4 md:grid-cols-3">
        <StatCard title="You are owed" value={formatCurrency(dashboard.totalOwedToYou, currency)} note="Incoming across active groups" accent="positive" />
        <StatCard title="You owe" value={formatCurrency(dashboard.totalYouOwe, currency)} note="Outstanding settlement amount" accent="negative" />
        <StatCard title="Notifications" value={`${dashboard.notifications.length}`} note="Fresh updates from your groups" />
      </section>

      <section className="grid gap-4 xl:grid-cols-[1.1fr,0.9fr]">
        <div className="space-y-4">
          <div className="flex items-center justify-between px-1">
            <div>
              <div className="text-sm font-semibold uppercase tracking-[0.18em] text-ink/45">Groups</div>
              <div className="mt-1 text-2xl font-bold text-ink">Your active spaces</div>
            </div>
            <button className="secondary-button gap-2" onClick={() => setOpenCreateGroup(true)}>
              <PlusCircle className="h-4 w-4" />
              Create group
            </button>
          </div>
          <div className="grid gap-4 lg:grid-cols-2">
            {dashboard.groups.map((group) => <GroupCard key={group.id} group={group} currency={currency} />)}
          </div>
        </div>

        <div className="space-y-4">
          <div className="surface-card p-5">
            <div className="flex items-center gap-2 text-sm font-semibold uppercase tracking-[0.18em] text-ink/45">
              <Bell className="h-4 w-4" />
              What needs attention
            </div>
            <div className="mt-5 space-y-3">
              {dashboard.balances.length ? dashboard.balances.slice(0, 5).map((balance) => (
                <BalanceRow key={`${balance.groupName}-${balance.otherUserId}-${balance.direction}`} balance={balance} currency={currency} />
              )) : <div className="rounded-2xl bg-moss/10 px-4 py-5 text-sm text-moss">Everything is settled. Nice work.</div>}
            </div>
          </div>

          <div className="surface-card p-5">
            <div className="text-sm font-semibold uppercase tracking-[0.18em] text-ink/45">Category snapshot</div>
            <div className="mt-5 space-y-4">
              {dashboard.analytics.categoryBreakdown.slice(0, 4).map((category) => (
                <div key={category.category}>
                  <div className="flex items-center justify-between text-sm font-semibold text-ink">
                    <span>{category.category.replaceAll("_", " ")}</span>
                    <span>{formatCurrency(category.amount, currency)}</span>
                  </div>
                  <div className="mt-2 h-2 rounded-full bg-ink/5">
                    <div className="h-2 rounded-full bg-ink" style={{ width: `${Math.min(category.percentage, 100)}%` }} />
                  </div>
                </div>
              ))}
            </div>
          </div>
        </div>
      </section>

      <section className="surface-card p-5">
        <div className="text-sm font-semibold uppercase tracking-[0.18em] text-ink/45">Recent activity</div>
        <div className="mt-5 grid gap-3 md:grid-cols-2 xl:grid-cols-3">
          {dashboard.recentActivity.slice(0, 6).map((item) => (
            <div key={item.id} className="rounded-3xl border border-ink/6 bg-white/80 p-4">
              <div className="font-semibold text-ink">{item.title}</div>
              <div className="mt-2 text-sm leading-7 text-ink/60">{item.description}</div>
              <div className="mt-4 text-xs uppercase tracking-[0.16em] text-ink/40">{item.groupName || "Workspace"}</div>
            </div>
          ))}
        </div>
      </section>
    </div>
  );
}
