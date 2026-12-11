import { useEffect, useState } from "react";
import { ArrowRight, LoaderCircle, Search, Sparkles } from "lucide-react";
import { api } from "../api.js";
import { ResultCard } from "./ResultCard.jsx";

const suggestions = ["Banana peel", "Plastic bottle", "AA battery", "Cardboard"];

export default function ClassificationForm({ compact = false, onClassified, initialItem = "" }) {
  const [itemName, setItemName] = useState("");
  const [result, setResult] = useState(null);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (initialItem) setItemName(initialItem);
  }, [initialItem]);

  async function submit(event) {
    event.preventDefault();
    const value = itemName.trim();
    if (!value) {
      setError("Enter a waste item to get started.");
      return;
    }
    setError("");
    setResult(null);
    setLoading(true);
    try {
      const classified = await api.classify(value);
      setResult(classified);
      onClassified?.(classified);
    } catch (requestError) {
      setError(requestError.message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className={`classifier ${compact ? "classifier-compact" : ""}`}>
      <form className="classify-form" onSubmit={submit}>
        <label className="sr-only" htmlFor={compact ? "dashboard-item" : "classify-item"}>Waste item name or description</label>
        <Search className="input-search-icon" size={19} />
        <input
          id={compact ? "dashboard-item" : "classify-item"}
          value={itemName}
          onChange={(event) => { setItemName(event.target.value); setError(""); }}
          maxLength={120}
          placeholder="Enter a waste item, e.g. plastic bottle…"
          autoComplete="off"
        />
        <button type="submit" className="button button-primary classify-submit" disabled={loading}>
          {loading ? <><LoaderCircle className="spinner" size={17} /> Sorting…</> : <><Sparkles size={16} /> Identify waste <ArrowRight size={15} /></>}
        </button>
      </form>
      <div className="suggestions">
        <span>Try</span>
        {suggestions.map((suggestion) => (
          <button key={suggestion} type="button" className="suggestion-chip" onClick={() => { setItemName(suggestion); setError(""); }}>
            {suggestion}
          </button>
        ))}
      </div>
      {error && <div className="inline-error" role="alert">{error}</div>}
      {result && <ResultCard result={result} />}
    </div>
  );
}
