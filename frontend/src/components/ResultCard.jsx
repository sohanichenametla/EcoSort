import { Check, Leaf, Recycle, ShieldAlert } from "lucide-react";

const categoryDetails = {
  BIODEGRADABLE: { label: "Biodegradable", Icon: Leaf, className: "category-biodegradable" },
  RECYCLABLE: { label: "Recyclable", Icon: Recycle, className: "category-recyclable" },
  HAZARDOUS: { label: "Hazardous", Icon: ShieldAlert, className: "category-hazardous" },
};

export function ResultCard({ result }) {
  const details = categoryDetails[result.category] || categoryDetails.BIODEGRADABLE;
  const { Icon } = details;
  return (
    <section className={`result-card ${details.className}`} aria-live="polite">
      <div className="result-topline">
        <div className="result-category"><span className="result-icon"><Icon size={21} /></span><div><span className="result-label">SORTED AS</span><h3>{details.label}</h3></div></div>
        <span className="source-label"><Check size={13} /> {result.classificationSource === "AI_AGENT" ? "Agent result" : "Rules-based guidance"}</span>
      </div>
      <h2 className="result-item">{result.itemName}</h2>
      {result.confidence != null && <div className="confidence-line">Confidence <strong>{Math.round(result.confidence * 100)}%</strong></div>}
      <p className="result-reason">{result.reason}</p>
      <div className="result-guidance-grid">
        <div><span className="guidance-kicker">DISPOSAL</span><p>{result.disposalInstructions}</p></div>
        <div><span className="guidance-kicker">PREPARATION</span><p>{result.preparationInstructions}</p></div>
      </div>
      <div className="impact-note"><Leaf size={16} /><p>{result.environmentalImpact}</p></div>
      <p className="local-note">Disposal rules vary by location. Confirm requirements with your local waste service.</p>
    </section>
  );
}
