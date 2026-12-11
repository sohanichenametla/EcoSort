import { useCallback, useEffect, useState } from "react";
import { Activity, ArrowDownToLine, Leaf, Recycle, ShieldAlert } from "lucide-react";
import { Bar, BarChart, CartesianGrid, Cell, Pie, PieChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from "recharts";
import { api } from "../api.js";
import PageHeader from "../components/PageHeader.jsx";
import { EmptyState, ErrorState, LoadingState } from "../components/Feedback.jsx";

const colors = { biodegradable: "#15966a", recyclable: "#3984db", hazardous: "#e35d5b" };
const labels = { biodegradable: "Biodegradable", recyclable: "Recyclable", hazardous: "Hazardous" };

function TooltipContent({ active, payload, label }) {
  if (!active || !payload?.length) return null;
  return <div className="chart-tooltip"><strong>{label || payload[0].name}</strong>{payload.map((entry) => <span key={entry.dataKey || entry.name} style={{ color: entry.color }}><i />{entry.name}: {entry.value}</span>)}</div>;
}

function csvCell(value) {
  const text = String(value ?? "");
  const safe = /^[=+\-@]/.test(text) ? `'${text}` : text;
  return `"${safe.replaceAll('"', '""')}"`;
}

export default function AnalyticsPage() {
  const [period, setPeriod] = useState("7d");
  const [data, setData] = useState(null);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);
  const load = useCallback(async () => {
    setLoading(true);
    setError("");
    try { setData(await api.analytics(period)); }
    catch (requestError) { setError(requestError.message); }
    finally { setLoading(false); }
  }, [period]);
  useEffect(() => { load(); }, [load]);

  function exportCsv() {
    if (!data) return;
    const rows = [
      ["Section", "Label", "Biodegradable", "Recyclable", "Hazardous", "Count"],
      ...data.trend.map((point) => ["Trend", point.label, point.biodegradable, point.recyclable, point.hazardous, ""]),
      ...data.popularItems.map((item) => ["Popular item", item.itemName, "", "", "", item.count]),
      ...Object.entries(labels).map(([key, label]) => ["Category total", label, "", "", "", data.totals[key]]),
    ];
    const csv = rows.map((row) => row.map(csvCell).join(",")).join("\r\n");
    const url = URL.createObjectURL(new Blob([`\uFEFF${csv}`], { type: "text/csv;charset=utf-8" }));
    const link = document.createElement("a");
    link.href = url;
    link.download = `ecosort-analytics-${period}.csv`;
    link.click();
    URL.revokeObjectURL(url);
  }

  const total = data?.totals.total ?? 0;
  const distribution = data ? Object.entries(labels).map(([key, name]) => ({ name, value: data.totals[key], color: colors[key] })) : [];
  return (
    <>
      <PageHeader eyebrow="SEE YOUR PROGRESS" title="Your impact, in numbers." description="Explore how your sorting habits are taking shape over time." action={<button className="button button-outline" onClick={exportCsv} disabled={!data || !total}><ArrowDownToLine size={16} /> Export CSV</button>} />
      <div className="analytics-controls panel"><div><strong>Reporting period</strong><span>All chart data follows UTC dates</span></div><div className="period-tabs" role="group" aria-label="Analytics reporting period">{[["7d", "7 days"], ["30d", "30 days"], ["12m", "12 months"]].map(([value, name]) => <button key={value} className={period === value ? "period-active" : ""} onClick={() => setPeriod(value)} aria-pressed={period === value}>{name}</button>)}</div></div>
      {error && <ErrorState message={error} onRetry={load} />}
      {loading && !data ? <LoadingState label="Loading analytics…" /> : data && (
        <>
          <section className="analytics-stat-grid">
            <article className="analytics-total-card"><span className="analytics-metric-icon"><Activity size={18} /></span><span className="analytics-metric-label">TOTAL CLASSIFIED</span><strong>{total}</strong><small>Across the selected period</small></article>
            {Object.entries(labels).map(([key, name]) => {
              const Icon = key === "biodegradable" ? Leaf : key === "recyclable" ? Recycle : ShieldAlert;
              return <article className="analytics-metric-card" key={key}><span className={`analytics-metric-icon category-${key}`}><Icon size={17} /></span><span className="analytics-metric-label">{name.toUpperCase()}</span><strong>{data.totals[key]}</strong><small>{total ? Math.round((data.totals[key] / total) * 100) : 0}% of selected activity</small></article>;
            })}
          </section>
          <section className="analytics-chart-grid">
            <article className="panel analytics-trend-panel"><div className="panel-header"><div><h3>Waste activity</h3><p>Category trends for {period === "7d" ? "the last 7 days" : period === "30d" ? "the last 30 days" : "the last 12 months"}</p></div><span className="chart-tag">BY CATEGORY</span></div>
              {!total ? <EmptyState title="No data for this period" message="Once an item is classified, it will appear here." /> : <ResponsiveContainer width="100%" height={300}><BarChart data={data.trend} barGap={3} barCategoryGap="24%"><CartesianGrid vertical={false} stroke="#edf0eb" strokeDasharray="3 4" /><XAxis dataKey="label" axisLine={false} tickLine={false} tick={{ fill: "#919b91", fontSize: 11 }} dy={9} /><YAxis allowDecimals={false} axisLine={false} tickLine={false} tick={{ fill: "#919b91", fontSize: 11 }} width={28} /><Tooltip content={<TooltipContent />} cursor={{ fill: "#f5f7f3" }} /><Bar dataKey="biodegradable" name="Biodegradable" stackId="a" fill={colors.biodegradable} /><Bar dataKey="recyclable" name="Recyclable" stackId="a" fill={colors.recyclable} /><Bar dataKey="hazardous" name="Hazardous" stackId="a" fill={colors.hazardous} radius={[4, 4, 0, 0]} /></BarChart></ResponsiveContainer>}
            </article>
            <article className="panel analytics-distribution-panel"><div className="panel-header"><div><h3>Category distribution</h3><p>Share of sorted items</p></div></div>
              {!total ? <EmptyState title="No categories yet" message="Your category breakdown will appear after your first classification." /> : <><div className="analytics-donut"><ResponsiveContainer width="100%" height={220}><PieChart><Pie data={distribution} dataKey="value" nameKey="name" innerRadius={70} outerRadius={98} paddingAngle={3} stroke="none">{distribution.map((entry) => <Cell key={entry.name} fill={entry.color} />)}</Pie><Tooltip content={<TooltipContent />} /></PieChart></ResponsiveContainer><div className="analytics-donut-center"><strong>{total}</strong><span>total items</span></div></div><div className="analytics-legend">{distribution.map((entry) => <div key={entry.name}><span><i style={{ backgroundColor: entry.color }} />{entry.name}</span><strong>{entry.value}</strong></div>)}</div></>}
            </article>
          </section>
          <section className="panel popular-panel"><div className="panel-header"><div><h3>Most sorted items</h3><p>Your top classifications for this reporting period</p></div></div>
            {!data.popularItems.length ? <EmptyState title="Nothing to rank yet" message="Classify a few items to discover your most common waste." /> : <div className="popular-list">{data.popularItems.map((item, index) => <div className="popular-row" key={item.itemName}><span className="popular-rank">{String(index + 1).padStart(2, "0")}</span><strong>{item.itemName}</strong><div className="popular-bar"><span style={{ width: `${(item.count / data.popularItems[0].count) * 100}%` }} /></div><span className="popular-count">{item.count} {item.count === 1 ? "time" : "times"}</span></div>)}</div>}
          </section>
        </>
      )}
      <p className="analytics-footnote">Analytics are calculated from the classifications stored in this EcoSort database.</p>
    </>
  );
}
