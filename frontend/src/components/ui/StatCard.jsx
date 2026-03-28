import clsx from "clsx";

export default function StatCard({ title, value, note, accent = "default" }) {
  return (
    <div className="surface-card p-5 animate-rise">
      <div className="text-sm font-semibold text-ink/55">{title}</div>
      <div className={clsx("mt-3 text-3xl font-extrabold tracking-tight", {
        "text-moss": accent === "positive",
        "text-coral": accent === "negative",
        "text-ink": accent === "default",
      })}>
        {value}
      </div>
      <div className="mt-2 text-sm text-ink/60">{note}</div>
    </div>
  );
}
