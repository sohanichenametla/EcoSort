import { useCallback, useEffect, useMemo, useState } from "react";
import { ArrowRight, ArrowUpRight, Leaf, Recycle, ShieldAlert, Sparkles } from "lucide-react";
import { Link } from "react-router-dom";
import { Cell, Pie, PieChart, ResponsiveContainer, Tooltip, XAxis, YAxis, CartesianGrid, BarChart, Bar } from "recharts";
import { api } from "../api.js";
import ClassificationForm from "../components/ClassificationForm.jsx";
import PageHeader from "../components/PageHeader.jsx";
import { EmptyState, ErrorState, LoadingState } from "../components/Feedback.jsx";

const categoryConfig = [
  { key: "biodegradable", label: "Biodegradable", Icon: Leaf, color: "#15966a", className: "stat-green" },
  { key: "recyclable", label: "Recyclable", Icon: Recycle, color: "#3984db", className: "stat-blue" },
  { key: "hazardous", label: "Hazardous", Icon: ShieldAlert, color: "#e35d5b", className: "stat-red" },
];

function ChartTooltip({ active, payload, label }) {
  if (!active || !payload?.length) return null;
  return <div className="chart-tooltip"><strong>{label || payload[0].name}</strong>{payload.map((item) => <span key={item.dataKey || item.name} style={{ color: item.color }}><i />{item.name}: {item.value}</span>)}</div>;
}

export default function DashboardPage() {
  const [stats, setStats] = useState(null);
  const [history, setHistory] = useState([]);
  const [analytics, setAnalytics] = useState(null);
  const [tip, setTip] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);

  const loadDashboard = useCallback(async () => {
    setLoading(true);
    setError("");
    try {
      const [nextStats, nextHistory, nextAnalytics, nextTip] = await Promise.all([
        api.stats(), api.history(), api.analytics("7d"), api.tip(),
      ]);
      setStats(nextStats);
      setHistory(nextHistory.slice(0, 5));
      setAnalytics(nextAnalytics);
      setTip(nextTip.tip);
    } catch (requestError) {
      setError(requestError.message);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { loadDashboard(); }, [loadDashboard]);

  const pieData = useMemo(() => categoryConfig.map((category) => ({
    name: category.label,
    value: stats?.[category.key] ?? 0,
    color: category.color,
  })), [stats]);
  const total = stats?.total ?? 0;
  const maximum = Math.max(...categoryConfig.map((category) => stats?.[category.key] ?? 0), 1);
  return (
    <>
      <PageHeader eyebrow="YOUR IMPACT, IN ONE PLACE" title="A little greener, every day." description="Make confident choices about what goes where." />
      {error && <ErrorState message={error} onRetry={loadDashboard} />}

      <section className="dashboard-hero">
        <div className="hero-copy">
          <div className="hero-pill"><Sparkles size={13} /> YOUR EVERYDAY SORTING SIDEKICK</div>
          <h2>Sort smart.<br /><span>Live green.</span></h2>
          <p>Not sure where something goes? Get clear, practical guidance in seconds.</p>
        </div>
        <div className="hero-form-wrap">
          <ClassificationForm compact onClassified={loadDashboard} />
          <div className="hero-trust"><span className="trust-dot" /> Clear guidance. Better everyday habits.</div>
        </div>
        <div className="hero-art" aria-hidden="true">
          <div className="hero-orbit orbit-one" /><div className="hero-orbit orbit-two" />
          <div className="hero-leaf leaf-one"><Leaf size={72} /></div>
          <div className="hero-leaf leaf-two"><Leaf size={47} /></div>
          <div className="hero-sparkle sparkle-one">✳</div><div className="hero-sparkle sparkle-two">✦</div>
        </div>
      </section>

      <div className="section-heading">
        <div><h2>Your sorting snapshot</h2><p>Real-time totals from your saved classifications</p></div>
        <span className="live-status"><span /> LIVE</span>
      </div>

      {loading && !stats ? <LoadingState label="Loading your impact…" /> : (
        <section className="stats-grid" aria-label="Waste classification totals">
          <article className="stat-card stat-total">
            <div className="stat-card-top"><span className="stat-icon"><Recycle size={19} /></span><span className="stat-trend"><ArrowUpRight size={13} /> ALL TIME</span></div>
            <span className="stat-value">{stats?.total ?? "—"}</span><span className="stat-name">Items sorted</span>
            <div className="stat-progress"><span style={{ width: `${total ? 100 : 8}%` }} /></div>
            <small>Every thoughtful choice counts</small>
          </article>
          {categoryConfig.map(({ key, label, Icon, className }) => {
            const value = stats?.[key] ?? 0;
            return (
              <article className={`stat-card ${className}`} key={key}>
                <div className="stat-card-top"><span className="stat-icon"><Icon size={19} /></span><span className="stat-share">{total ? Math.round((value / total) * 100) : 0}% of total</span></div>
                <span className="stat-value">{value}</span><span className="stat-name">{label}</span>
                <div className="stat-progress"><span style={{ width: `${Math.max((value / maximum) * 100, value ? 4 : 0)}%` }} /></div>
                <small>{value ? "Nice work keeping things sorted" : "Ready for your first item"}</small>
              </article>
            );
          })}
        </section>
      )}

      <section className="dashboard-panels">
        <article className="panel distribution-panel">
          <div className="panel-header"><div><h3>Category mix</h3><p>How your items are sorted</p></div><Link to="/analytics" className="panel-link">Details <ArrowRight size={14} /></Link></div>
          {total === 0 ? <EmptyState title="Your chart starts here" message="Classify your first item to see your waste breakdown." /> : (
            <div className="distribution-content">
              <div className="donut-wrap">
                <ResponsiveContainer width="100%" height={194}>
                  <PieChart><Pie data={pieData} dataKey="value" nameKey="name" innerRadius={62} outerRadius={86} paddingAngle={total > 2 ? 3 : 0} stroke="none">{pieData.map((entry) => <Cell key={entry.name} fill={entry.color} />)}</Pie><Tooltip content={<ChartTooltip />} /></PieChart>
                </ResponsiveContainer>
                <div className="donut-center"><strong>{total}</strong><span>items</span></div>
              </div>
              <div className="legend-list">{pieData.map((entry) => <div className="legend-row" key={entry.name}><span className="legend-dot" style={{ backgroundColor: entry.color }} /><span>{entry.name}</span><strong>{entry.value}</strong></div>)}</div>
            </div>
          )}
        </article>
        <article className="panel trend-panel">
          <div className="panel-header"><div><h3>Sorting activity</h3><p>Items classified over the last 7 days</p></div><span className="chart-tag">7 DAYS</span></div>
          {!analytics?.trend?.some((point) => point.biodegradable + point.recyclable + point.hazardous > 0) ? <EmptyState title="No activity just yet" message="Your daily sorting activity will appear here." /> : (
            <div className="activity-chart">
              <ResponsiveContainer width="100%" height={220}>
                <BarChart data={analytics.trend} barGap={3} barCategoryGap="25%">
                  <CartesianGrid vertical={false} stroke="#edf0eb" strokeDasharray="3 4" />
                  <XAxis dataKey="label" axisLine={false} tickLine={false} tick={{ fill: "#919b91", fontSize: 11 }} dy={8} />
                  <YAxis allowDecimals={false} axisLine={false} tickLine={false} tick={{ fill: "#919b91", fontSize: 11 }} width={27} />
                  <Tooltip content={<ChartTooltip />} cursor={{ fill: "#f5f7f3" }} />
                  <Bar dataKey="biodegradable" name="Biodegradable" stackId="a" fill="#15966a" radius={[0, 0, 0, 0]} />
                  <Bar dataKey="recyclable" name="Recyclable" stackId="a" fill="#3984db" />
                  <Bar dataKey="hazardous" name="Hazardous" stackId="a" fill="#e35d5b" radius={[4, 4, 0, 0]} />
                </BarChart>
              </ResponsiveContainer>
            </div>
          )}
        </article>
      </section>

      <section className="dashboard-bottom">
        <article className="panel recent-panel">
          <div className="panel-header"><div><h3>Recently sorted</h3><p>Your latest classifications</p></div><Link to="/history" className="panel-link">View history <ArrowRight size={14} /></Link></div>
          {history.length === 0 ? <EmptyState title="Your history is waiting" message="Your saved classifications will show up here." /> : (
            <div className="recent-list">
              {history.map((item) => {
                const config = categoryConfig.find((category) => category.label.toUpperCase() === item.category) || categoryConfig[0];
                const Icon = config.Icon;
                return <div className="recent-item" key={item.id}><span className={`recent-icon ${config.className}`}><Icon size={16} /></span><span className="recent-name">{item.itemName}<small>{new Date(item.createdAt).toLocaleString(undefined, { month: "short", day: "numeric", hour: "numeric", minute: "2-digit" })}</small></span><span className={`category-tag ${config.className}`}>{config.label}</span></div>;
              })}
            </div>
          )}
        </article>
        <article className="tip-card">
          <div className="tip-icon"><Leaf size={20} /></div><div className="tip-eyebrow">A DAILY ECO TIP</div>
          <h3>A small change, a real difference.</h3>
          <p>{tip || "Simple sorting habits can help keep useful materials in circulation."}</p>
          <Link to="/guide">Explore the disposal guide <ArrowRight size={15} /></Link>
          <div className="tip-art" aria-hidden="true"><Leaf size={108} /></div>
        </article>
      </section>
    </>
  );
}
