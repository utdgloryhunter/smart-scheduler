import clsx from "clsx";
import { ArrowUpRight, ArrowDownLeft } from "lucide-react";
import { formatCurrency, initials } from "../../lib/formatters";

export default function BalanceRow({ balance, currency = "USD" }) {
  const owedToYou = balance.direction === "THEY_OWE_YOU";

  return (
    <div className="flex items-center justify-between rounded-2xl border border-ink/6 bg-white/80 px-4 py-3">
      <div className="flex items-center gap-3">
        <div className="grid h-11 w-11 place-items-center rounded-2xl text-sm font-bold text-white" style={{ backgroundColor: balance.otherUserAvatarColor }}>
          {initials(balance.otherUserName)}
        </div>
        <div>
          <div className="font-semibold text-ink">{balance.otherUserName}</div>
          <div className="text-sm text-ink/55">{balance.groupName}</div>
        </div>
      </div>
      <div className="text-right">
        <div className={clsx("inline-flex items-center gap-1 rounded-full px-3 py-1 text-xs font-semibold", owedToYou ? "bg-moss/10 text-moss" : "bg-coral/10 text-coral")}>
          {owedToYou ? <ArrowDownLeft className="h-3.5 w-3.5" /> : <ArrowUpRight className="h-3.5 w-3.5" />}
          {owedToYou ? "owes you" : "you owe"}
        </div>
        <div className="mt-2 font-semibold text-ink">{formatCurrency(balance.amount, currency)}</div>
      </div>
    </div>
  );
}
