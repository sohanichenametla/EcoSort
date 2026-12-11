import { ArrowUpRight, BatteryWarning, BookOpen, Leaf, Recycle, ShieldAlert } from "lucide-react";
import { useCallback, useEffect, useState } from "react";
import { api } from "../api.js";
import PageHeader from "../components/PageHeader.jsx";
import { EmptyState, ErrorState, LoadingState } from "../components/Feedback.jsx";

const categoryStyle = {
  Biodegradable: { Icon: Leaf, key: "biodegradable" },
  Recyclable: { Icon: Recycle, key: "recyclable" },
  Hazardous: { Icon: ShieldAlert, key: "hazardous" },
};

export default function GuidePage() {
  const [entries, setEntries] = useState([]);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);
  const load = useCallback(async () => {
    setLoading(true);
    setError("");
    try { setEntries((await api.guide()).entries); }
    catch (requestError) { setError(requestError.message); }
    finally { setLoading(false); }
  }, []);
  useEffect(() => { load(); }, [load]);

  return (
    <>
      <PageHeader eyebrow="A PRACTICAL REFERENCE" title="A better way to let go." description="Simple steps for everyday materials, with extra care for items that need special handling." />
      <section className="guide-intro"><div className="guide-intro-icon"><BookOpen size={22} /></div><div><strong>When in doubt, check locally.</strong><p>Accepted materials and drop-off options vary by municipality. Use this guide as a starting point, then confirm with your local waste service.</p></div><div className="guide-intro-art" aria-hidden="true"><Leaf size={65} /></div></section>
      {error && <ErrorState message={error} onRetry={load} />}
      {loading ? <LoadingState label="Loading disposal guidance…" /> : entries.length === 0 ? <EmptyState title="Guide unavailable" message="Try refreshing the disposal guide." /> : (
        <>
          <div className="guide-grid">
            {entries.map((entry, index) => {
              const style = categoryStyle[entry.category] || categoryStyle.Recyclable;
              const Icon = style.Icon;
              return <article className={`guide-card guide-${style.key}`} key={entry.title} style={{ animationDelay: `${index * 45}ms` }}>
                <div className="guide-card-top"><span className="guide-card-icon"><Icon size={19} /></span><span className={`category-tag category-${style.key}`}>{entry.category}</span></div>
                <h2>{entry.title}</h2><p className="guide-description">{entry.description}</p>
                <div className="guide-steps-title">GOOD TO KNOW</div>
                <ol className="guide-steps">{entry.steps.map((step, stepIndex) => <li key={step}><span>{String(stepIndex + 1).padStart(2, "0")}</span>{step}</li>)}</ol>
                {entry.safetyWarning && <div className="safety-notice"><BatteryWarning size={17} /><span>Never place this in household trash or recycling unless your local authority explicitly directs you to do so.</span></div>}
                <div className="guide-card-decoration" aria-hidden="true"><Icon size={55} /></div>
              </article>;
            })}
          </div>
          <section className="guide-reminder"><div className="reminder-icon"><ShieldAlert size={19} /></div><div><strong>Handling hazardous items?</strong><p>Keep them in original containers when possible. Never mix chemicals, burn waste, or put batteries and medicines down drains. For leaks or damage, contact your local hazardous-waste service for safe next steps.</p></div><ArrowUpRight size={17} /></section>
        </>
      )}
    </>
  );
}
