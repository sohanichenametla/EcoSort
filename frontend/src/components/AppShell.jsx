import { useState } from "react";
import { NavLink, Outlet, useLocation } from "react-router-dom";
import {
  Activity, ChevronRight, CircleHelp, Clock3, Compass, Leaf, LayoutDashboard,
  Menu, Recycle, ShieldAlert, Sparkles, X,
} from "lucide-react";

const navigation = [
  { to: "/", label: "Overview", icon: LayoutDashboard, end: true },
  { to: "/classify", label: "Classify waste", icon: Sparkles },
  { to: "/categories", label: "Categories", icon: Compass },
  { to: "/history", label: "Waste history", icon: Clock3 },
  { to: "/analytics", label: "Analytics", icon: Activity },
  { to: "/guide", label: "Disposal guide", icon: CircleHelp },
];

const pageNames = {
  "/": "Overview",
  "/classify": "Classify waste",
  "/categories": "Category explorer",
  "/history": "Waste history",
  "/analytics": "Analytics",
  "/guide": "Disposal guide",
};

export default function AppShell() {
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const location = useLocation();

  return (
    <div className="app-shell">
      {sidebarOpen && <button className="sidebar-backdrop" onClick={() => setSidebarOpen(false)} aria-label="Close navigation" />}
      <aside className={`sidebar ${sidebarOpen ? "sidebar-open" : ""}`}>
        <div className="brand">
          <div className="brand-mark"><Recycle size={21} strokeWidth={2.2} /></div>
          <span>eco<span className="brand-light">sort</span></span>
          <button className="icon-button sidebar-close" onClick={() => setSidebarOpen(false)} aria-label="Close menu"><X size={19} /></button>
        </div>
        <div className="workspace-label">WORKSPACE</div>
        <nav className="nav-list" aria-label="Main navigation">
          {navigation.map(({ to, label, icon: Icon, end }) => (
            <NavLink key={to} to={to} end={end} onClick={() => setSidebarOpen(false)} className={({ isActive }) => `nav-link ${isActive ? "nav-link-active" : ""}`}>
              <Icon size={18} strokeWidth={1.9} />
              <span>{label}</span>
              {label === "Classify waste" && <span className="nav-new"><Sparkles size={11} /> NEW</span>}
            </NavLink>
          ))}
        </nav>
        <div className="sidebar-spacer" />
        <div className="sidebar-card">
          <div className="sidebar-card-icon"><Leaf size={17} /></div>
          <p>Small choices. A lighter footprint.</p>
          <span>Every item sorted makes a difference.</span>
          <NavLink to="/guide" onClick={() => setSidebarOpen(false)}>Explore the guide <ChevronRight size={14} /></NavLink>
          <div className="sidebar-leaf-art" aria-hidden="true"><Leaf size={66} /></div>
        </div>
        <div className="sidebar-footer">
          <span className="online-dot" /> Connected to your local EcoSort service
        </div>
      </aside>

      <main className="main-area">
        <header className="topbar">
          <button className="icon-button mobile-menu" onClick={() => setSidebarOpen(true)} aria-label="Open menu"><Menu size={21} /></button>
          <div className="breadcrumbs"><span>EcoSort</span><ChevronRight size={14} /><strong>{pageNames[location.pathname] || "Overview"}</strong></div>
          <div className="topbar-right">
            <span className="topbar-date">{new Intl.DateTimeFormat("en", { weekday: "short", month: "short", day: "numeric" }).format(new Date())}</span>
            <div className="avatar" aria-label="EcoSort workspace">E</div>
          </div>
        </header>
        <div className="page-content"><Outlet /></div>
      </main>
    </div>
  );
}
