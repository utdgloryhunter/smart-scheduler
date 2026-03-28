import clsx from "clsx";
import { ArrowRight } from "lucide-react";
import { Link } from "react-router-dom";
import { formatCurrency } from "../../lib/formatters";

export default function GroupCard({ group, currency = "USD" }) {
  const positive = Number(group.yourBalance) >= 0;

  return (
    <Link to={`/app/groups/${group.id}`} className="surface-card block p-5 transition hover:-translate-y-1">
      <div className="flex items-start justify-between gap-4">
        <div>
          <div className="text-xs font-semibold uppercase tracking-[0.2em] text-ink/45">Group</div>
          <div className="mt-2 text-2xl font-bold text-ink">{group.name}</div>
          <div className="mt-2 text-sm leading-7 text-ink/60">{group.description}</div>
        </div>
        <ArrowRight className="mt-1 h-5 w-5 text-ink/35" />
      </div>
      <div className="mt-6 flex items-end justify-between">
        <div>
          <div className="text-sm text-ink/50">Members</div>
          <div className="mt-1 text-xl font-semibold">{group.memberCount}</div>
        </div>
        <div className="text-right">
          <div className="text-sm text-ink/50">Your balance</div>
          <div className={clsx("mt-1 text-xl font-bold", positive ? "text-moss" : "text-coral")}>
            {formatCurrency(group.yourBalance, currency)}
          </div>
        </div>
      </div>
    </Link>
  );
}
