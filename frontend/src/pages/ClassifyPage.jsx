import { useState } from "react";
import { ArrowDownRight, Leaf, Recycle, ShieldAlert, Sparkles } from "lucide-react";
import { Link } from "react-router-dom";
import ClassificationForm from "../components/ClassificationForm.jsx";
import PageHeader from "../components/PageHeader.jsx";

const examples = [
  { title: "Organic", item: "Banana peel", category: "BIODEGRADABLE", Icon: Leaf },
  { title: "Packaging", item: "Cardboard box", category: "RECYCLABLE", Icon: Recycle },
  { title: "Special disposal", item: "AA battery", category: "HAZARDOUS", Icon: ShieldAlert },
];

export default function ClassifyPage() {
  const [latest, setLatest] = useState(null);
  const [selectedItem, setSelectedItem] = useState("");
  return (
    <>
      <PageHeader eyebrow="SMARTER SORTING STARTS HERE" title="Where does it go?" description="Describe an item and get practical guidance for sorting it responsibly." />
      <section className="classify-feature">
        <div className="classify-feature-top"><span className="hero-pill"><Sparkles size={13} /> WASTE SORTING ASSISTANT</span><span className="feature-step"><span>01</span> / 03</span></div>
        <h2>One item at a time.<br /><span>Better choices add up.</span></h2>
        <p>Enter an item below. If we need more details to sort it safely, we’ll ask instead of guessing.</p>
        <ClassificationForm onClassified={setLatest} initialItem={selectedItem} />
        <div className="classify-feature-leaf" aria-hidden="true"><Leaf size={95} /></div>
      </section>
      {latest && <div className="classification-followup"><span>Saved to your waste history</span><Link to="/history">View history <ArrowDownRight size={14} /></Link></div>}
      <div className="section-heading examples-heading"><div><h2>Need a place to start?</h2><p>Try classifying one of these everyday items</p></div></div>
      <div className="example-grid">
        {examples.map(({ title, item, category, Icon }) => <button key={item} className="example-card" onClick={() => { setSelectedItem(item); document.getElementById("classify-item")?.focus(); }}>
          <span className={`example-icon category-${category.toLowerCase()}`}><Icon size={19} /></span><span><small>{title}</small><strong>{item}</strong></span><span className="example-arrow">↗</span>
        </button>)}
      </div>
      <p className="form-footnote">EcoSort provides general guidance. Local waste acceptance rules can differ.</p>
    </>
  );
}
