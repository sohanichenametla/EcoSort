import { Leaf, Recycle, ShieldAlert, ArrowUpRight } from "lucide-react";
import { useCallback, useEffect, useState } from "react";
import { api } from "../api.js";
import PageHeader from "../components/PageHeader.jsx";
import { EmptyState, ErrorState, LoadingState } from "../components/Feedback.jsx";

const icons = { BIODEGRADABLE: Leaf, RECYCLABLE: Recycle, HAZARDOUS: ShieldAlert };

export default function CategoriesPage() {
  const [categories, setCategories] = useState([]);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);
  const load = useCallback(async () => {
    setLoading(true);
    setError("");
    try { setCategories(await api.categories()); }
    catch (requestError) { setError(requestError.message); }
    finally { setLoading(false); }
  }, []);
  useEffect(() => { load(); }, [load]);

  return (
    <>
      <PageHeader eyebrow="KNOW WHAT GOES WHERE" title="Three ways to sort." description="Explore the essentials behind each waste stream—and make your next choice with confidence." />
      {error && <ErrorState message={error} onRetry={load} />}
      {loading ? <LoadingState label="Loading category guidance…" /> : categories.length === 0 ? <EmptyState title="Categories unavailable" message="Try refreshing the category data." /> : (
        <div className="category-explorer">
          {categories.map((category, index) => {
            const Icon = icons[category.id];
            const key = category.id.toLowerCase().replace("_", "-");
            return (
              <article className={`explorer-card explorer-${key}`} key={category.id} style={{ animationDelay: `${index * 80}ms` }}>
                <div className="explorer-card-top"><span className="explorer-icon"><Icon size={22} /></span><span className="explorer-count">{category.count} <small>sorted</small></span></div>
                <div className="explorer-illustration" aria-hidden="true"><span className="illustration-ring" /><Icon size={78} strokeWidth={1.2} /></div>
                <h2>{category.name}</h2><p className="explorer-description">{category.description}</p>
                <div className="explorer-section"><span>COMMON EXAMPLES</span><div className="example-tags">{category.examples.map((example) => <span key={example}>{example}</span>)}</div></div>
                <div className="explorer-section"><span>HOW TO DISPOSE</span><p>{category.disposal}</p></div>
                <div className="benefit-note"><Leaf size={16} /><p>{category.environmentalBenefit}</p></div>
                {category.id === "HAZARDOUS" && <div className="safety-notice"><ShieldAlert size={16} /><span>Never place hazardous items in household recycling or general waste unless local guidance says otherwise.</span></div>}
                <div className="explorer-decoration"><ArrowUpRight size={17} /></div>
              </article>
            );
          })}
        </div>
      )}
      <div className="local-rules-banner"><div><strong>Not sure about your local rules?</strong><p>Collection programs vary by area. Always check with your municipal waste service for accepted materials.</p></div><span>LOCAL FIRST <ArrowUpRight size={14} /></span></div>
    </>
  );
}
