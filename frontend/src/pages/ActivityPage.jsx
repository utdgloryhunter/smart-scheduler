import { useEffect, useState } from "react";
import api from "../lib/api";

export default function ActivityPage() {
  const [items, setItems] = useState([]);

  useEffect(() => {
    async function load() {
      const { data } = await api.get("/activity");
      setItems(data);
    }

    load();
    const intervalId = window.setInterval(load, 15000);
    return () => window.clearInterval(intervalId);
  }, []);

  return (
    <div className="surface-card p-6 md:p-8">
      <div className="pill-label">Activity feed</div>
      <h1 className="mt-5 font-display text-4xl">Everything that moved recently</h1>
      <div className="mt-8 space-y-4">
        {items.map((item) => (
          <div key={item.id} className="rounded-[24px] border border-ink/6 bg-white/80 p-5">
            <div className="flex flex-col gap-3 md:flex-row md:items-start md:justify-between">
              <div>
                <div className="text-xl font-semibold text-ink">{item.title}</div>
                <div className="mt-2 text-sm leading-7 text-ink/60">{item.description}</div>
              </div>
              <div className="text-sm font-semibold uppercase tracking-[0.18em] text-ink/35">{item.groupName || item.eventType}</div>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
