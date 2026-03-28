import { CalendarDays, Repeat, UserRound } from "lucide-react";
import { formatCurrency, formatDate } from "../../lib/formatters";

export default function ExpenseCard({ expense, currency = "USD" }) {
  return (
    <div className="surface-card p-5">
      <div className="flex flex-col gap-4 md:flex-row md:items-start md:justify-between">
        <div>
          <div className="pill-label">{expense.category.replaceAll("_", " ")}</div>
          <div className="mt-4 text-2xl font-bold text-ink">{expense.title}</div>
          <div className="mt-2 text-sm leading-7 text-ink/60">{expense.notes || "No notes added."}</div>
          <div className="mt-4 flex flex-wrap gap-3 text-sm text-ink/55">
            <span className="inline-flex items-center gap-2"><UserRound className="h-4 w-4" />Paid by {expense.paidByName}</span>
            <span className="inline-flex items-center gap-2"><CalendarDays className="h-4 w-4" />{formatDate(expense.expenseDate)}</span>
            {expense.recurring && <span className="inline-flex items-center gap-2"><Repeat className="h-4 w-4" />{expense.recurringFrequency}</span>}
          </div>
        </div>
        <div className="text-right">
          <div className="text-sm text-ink/55">Total</div>
          <div className="mt-2 text-2xl font-bold text-ink">{formatCurrency(expense.totalAmount, currency)}</div>
        </div>
      </div>
      <div className="mt-5 grid gap-3 md:grid-cols-2 xl:grid-cols-3">
        {expense.splits.map((split) => (
          <div key={split.userId} className="rounded-2xl border border-ink/6 bg-white/80 px-4 py-3">
            <div className="font-semibold text-ink">{split.userName}</div>
            <div className="mt-1 text-sm text-ink/55">
              {formatCurrency(split.amountOwed, currency)}
              {split.percentage ? ` • ${split.percentage}%` : ""}
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
