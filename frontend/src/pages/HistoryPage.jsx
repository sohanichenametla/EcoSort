import { useCallback, useEffect, useState } from "react";
import { CalendarDays, Leaf, Recycle, Search, ShieldAlert, Trash2 } from "lucide-react";
import { api } from "../api.js";
import PageHeader from "../components/PageHeader.jsx";
import { EmptyState, ErrorState, LoadingState } from "../components/Feedback.jsx";

const categories = [
  { value: "", label: "All categories" },
  { value: "BIODEGRADABLE", label: "Biodegradable" },
  { value: "RECYCLABLE", label: "Recyclable" },
  { value: "HAZARDOUS", label: "Hazardous" },
];
const categoryIcons = { BIODEGRADABLE: Leaf, RECYCLABLE: Recycle, HAZARDOUS: ShieldAlert };

export default function HistoryPage() {
  const [records, setRecords] = useState([]);
  const [query, setQuery] = useState("");
  const [category, setCategory] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);
  const load = useCallback(async () => {
    setLoading(true);
    setError("");
    try { setRecords(await api.history({ q: query.trim(), category })); }
    catch (requestError) { setError(requestError.message); }
    finally { setLoading(false); }
  }, [query, category]);

  useEffect(() => {
    const timer = window.setTimeout(load, query ? 250 : 0);
    return () => window.clearTimeout(timer);
  }, [load, query]);

  async function removeRecord(record) {
    if (!window.confirm(`Delete "${record.itemName}" from your history? This cannot be undone.`)) return;
    setError("");
    try {
      await api.deleteRecord(record.id);
      setRecords((current) => current.filter((entry) => entry.id !== record.id));
    } catch (requestError) {
      setError(requestError.message);
    }
  }

  return (
    <>
      <PageHeader eyebrow="YOUR SORTING JOURNEY" title="Waste history" description="A record of the everyday choices you’ve made so far." />
      <section className="history-toolbar panel">
        <label className="history-search"><Search size={18} /><span className="sr-only">Search classified items</span><input value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Search items…" /></label>
        <label className="filter-select"><span className="sr-only">Filter by category</span><select value={category} onChange={(event) => setCategory(event.target.value)}>{categories.map((item) => <option value={item.value} key={item.value}>{item.label}</option>)}</select></label>
        <span className="history-total"><CalendarDays size={15} /> {records.length} {records.length === 1 ? "item" : "items"}</span>
      </section>
      {error && <ErrorState message={error} onRetry={load} />}
      <section className="panel history-panel">
        <div className="history-table-heading"><span>ITEM</span><span>CATEGORY</span><span>DISPOSAL GUIDANCE</span><span>DATE ADDED</span><span className="sr-only">Actions</span></div>
        {loading ? <LoadingState label="Loading saved classifications…" /> : records.length === 0 ? <EmptyState title={query || category ? "No matching items" : "No classifications yet"} message={query || category ? "Try a different search or category filter." : "Classify an item and your saved history will appear here."} /> : (
          <div className="history-rows">
            {records.map((record) => {
              const Icon = categoryIcons[record.category];
              return <article className="history-row" key={record.id}>
                <div className="history-item-cell"><span className={`history-item-icon category-${record.category.toLowerCase()}`}><Icon size={17} /></span><strong>{record.itemName}</strong></div>
                <span className={`category-tag history-category-tag category-${record.category.toLowerCase()}`}>{record.category.charAt(0) + record.category.slice(1).toLowerCase()}</span>
                <p className="history-guidance">{record.disposalInstructions}</p>
                <time className="history-date" dateTime={record.createdAt}>{new Date(record.createdAt).toLocaleString(undefined, { month: "short", day: "numeric", year: "numeric", hour: "numeric", minute: "2-digit" })}</time>
                <button className="icon-button delete-button" onClick={() => removeRecord(record)} aria-label={`Delete ${record.itemName}`} title="Delete classification"><Trash2 size={16} /></button>
              </article>;
            })}
          </div>
        )}
      </section>
      <p className="history-note">Your classifications are stored in the connected EcoSort database on this installation.</p>
    </>
  );
}
