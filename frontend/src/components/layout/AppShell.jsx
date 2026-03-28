import { Bell, CreditCard, LayoutDashboard, LogOut, Settings, Sparkles } from "lucide-react";
import { NavLink, Outlet, useNavigate } from "react-router-dom";
import { useAuth } from "../../context/AuthContext";
import { initials } from "../../lib/formatters";

const links = [
  { to: "/app", label: "Dashboard", icon: LayoutDashboard, end: true },
  { to: "/app/activity", label: "Activity", icon: Bell },
  { to: "/app/settings", label: "Settings", icon: Settings },
];

export default function AppShell() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  return (
    <div className="min-h-screen px-4 py-4 md:px-6 lg:px-8">
      <div className="mx-auto grid min-h-[calc(100vh-2rem)] max-w-7xl gap-4 lg:grid-cols-[280px,1fr]">
        <aside className="surface-card hidden p-6 lg:flex lg:flex-col lg:justify-between">
          <div className="space-y-8">
            <div className="space-y-4">
              <div className="inline-flex h-12 w-12 items-center justify-center rounded-2xl bg-ink text-white">
                <Sparkles className="h-5 w-5" />
              </div>
              <div>
                <div className="font-display text-3xl">SplitSmart</div>
                <p className="mt-2 text-sm text-ink/60">Calmer shared expenses, clearer settlements, better visibility.</p>
              </div>
            </div>
            <nav className="space-y-2">
              {links.map(({ to, label, icon: Icon, end }) => (
                <NavLink
                  key={to}
                  to={to}
                  end={end}
                  className={({ isActive }) => `nav-link ${isActive ? "nav-link-active" : ""}`}
                >
                  <Icon className="h-4 w-4" />
                  <span>{label}</span>
                </NavLink>
              ))}
            </nav>
          </div>

          <div className="soft-panel p-4">
            <div className="flex items-center gap-3">
              <div className="grid h-12 w-12 place-items-center rounded-2xl text-sm font-bold text-white" style={{ backgroundColor: user?.avatarColor }}>
                {initials(user?.fullName)}
              </div>
              <div>
                <div className="font-semibold">{user?.fullName}</div>
                <div className="text-sm text-ink/60">{user?.email}</div>
              </div>
            </div>
            <button
              type="button"
              className="secondary-button mt-4 w-full gap-2"
              onClick={() => {
                logout();
                navigate("/");
              }}
            >
              <LogOut className="h-4 w-4" />
              Sign out
            </button>
          </div>
        </aside>

        <div className="space-y-4">
          <header className="surface-card flex items-center justify-between px-5 py-4 lg:hidden">
            <div>
              <div className="font-display text-2xl">SplitSmart</div>
              <div className="text-sm text-ink/60">Expense intelligence for real life.</div>
            </div>
            <button className="grid h-12 w-12 place-items-center rounded-2xl bg-ink text-white" onClick={() => navigate("/app/settings")}>
              <CreditCard className="h-5 w-5" />
            </button>
          </header>
          <Outlet />
        </div>
      </div>
    </div>
  );
}
