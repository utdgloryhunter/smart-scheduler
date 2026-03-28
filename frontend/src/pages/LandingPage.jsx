import { ArrowRight, BarChart3, ReceiptText, ShieldCheck, Users } from "lucide-react";
import { Link } from "react-router-dom";

const features = [
  {
    icon: Users,
    title: "Groups that stay readable",
    body: "Keep trips, homes, and recurring shared spend in separate spaces with clearer balance context.",
  },
  {
    icon: ReceiptText,
    title: "Flexible split logic",
    body: "Equal, exact, and percentage splits are first-class, not bolted-on edge cases.",
  },
  {
    icon: BarChart3,
    title: "Monthly clarity",
    body: "Spot categories, trends, and unsettled balances before they turn into awkward follow-ups.",
  },
  {
    icon: ShieldCheck,
    title: "Production-ready stack",
    body: "JWT auth, layered Spring architecture, documented APIs, and Dockerized local setup.",
  },
];

export default function LandingPage() {
  return (
    <div className="min-h-screen px-4 py-4 md:px-6 lg:px-8">
      <div className="mx-auto flex max-w-7xl flex-col gap-6">
        <header className="surface-card flex items-center justify-between px-5 py-4">
          <div>
            <div className="font-display text-3xl">SplitSmart</div>
            <div className="text-sm text-ink/60">Shared expenses, designed with more calm.</div>
          </div>
          <div className="flex items-center gap-3">
            <Link className="secondary-button" to="/login">Log in</Link>
            <Link className="primary-button" to="/signup">Start free</Link>
          </div>
        </header>

        <section className="grid gap-4 lg:grid-cols-[1.15fr,0.85fr]">
          <div className="surface-card relative overflow-hidden px-6 py-10 md:px-10 md:py-12">
            <div className="pill-label">Modern expense splitting</div>
            <h1 className="mt-6 max-w-3xl font-display text-5xl leading-tight text-ink md:text-6xl">
              Split bills without the social overhead.
            </h1>
            <p className="mt-6 max-w-2xl text-lg leading-8 text-ink/70">
              SplitSmart helps groups track shared expenses, simplify debts, and settle up with less noise and far better visibility than the usual spreadsheet spiral.
            </p>
            <div className="mt-8 flex flex-wrap gap-3">
              <Link className="primary-button gap-2" to="/signup">
                Launch demo workspace
                <ArrowRight className="h-4 w-4" />
              </Link>
              <Link className="secondary-button" to="/login">Use seeded demo accounts</Link>
            </div>
            <div className="mt-10 grid gap-4 md:grid-cols-3">
              <div className="soft-panel p-4">
                <div className="text-sm text-ink/55">Active groups</div>
                <div className="mt-3 text-3xl font-bold">12</div>
              </div>
              <div className="soft-panel p-4">
                <div className="text-sm text-ink/55">Transactions reduced</div>
                <div className="mt-3 text-3xl font-bold">41%</div>
              </div>
              <div className="soft-panel p-4">
                <div className="text-sm text-ink/55">Average settle-up time</div>
                <div className="mt-3 text-3xl font-bold">2.3 min</div>
              </div>
            </div>
          </div>

          <div className="surface-card flex flex-col justify-between overflow-hidden p-6 md:p-8">
            <div>
              <div className="text-sm font-semibold uppercase tracking-[0.2em] text-ink/45">Fintech-grade UX</div>
              <div className="mt-4 font-display text-3xl">A dashboard that shows what matters.</div>
              <p className="mt-4 text-sm leading-7 text-ink/65">
                Positive balances are clearly green, what you owe is clearly red, and the activity feed answers “why?” without making users dig.
              </p>
            </div>
            <div className="mt-8 space-y-3">
              <div className="soft-panel flex items-center justify-between p-4">
                <div>
                  <div className="font-semibold">You are owed</div>
                  <div className="text-sm text-ink/55">Across three active groups</div>
                </div>
                <div className="text-2xl font-bold text-moss">$482.00</div>
              </div>
              <div className="soft-panel flex items-center justify-between p-4">
                <div>
                  <div className="font-semibold">You owe</div>
                  <div className="text-sm text-ink/55">One settlement still open</div>
                </div>
                <div className="text-2xl font-bold text-coral">$74.00</div>
              </div>
              <div className="rounded-[24px] bg-ink p-5 text-white">
                <div className="text-sm uppercase tracking-[0.2em] text-white/50">Debt simplifier</div>
                <div className="mt-3 text-xl font-semibold">Jordan pays Alex $120, Maya pays Alex $54</div>
                <div className="mt-2 text-sm text-white/65">Minimal transactions, less group friction.</div>
              </div>
            </div>
          </div>
        </section>

        <section className="grid gap-4 md:grid-cols-2 xl:grid-cols-4">
          {features.map(({ icon: Icon, title, body }, index) => (
            <div key={title} className="surface-card p-6" style={{ animationDelay: `${index * 90}ms` }}>
              <div className="grid h-12 w-12 place-items-center rounded-2xl bg-ink text-white">
                <Icon className="h-5 w-5" />
              </div>
              <div className="mt-5 text-xl font-semibold">{title}</div>
              <p className="mt-3 text-sm leading-7 text-ink/65">{body}</p>
            </div>
          ))}
        </section>
      </div>
    </div>
  );
}
