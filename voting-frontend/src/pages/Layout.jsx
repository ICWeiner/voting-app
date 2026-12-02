import React, { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import "../css/Home.css";
import jokerLogo from "../assets/joker_logo.png";
import ThemeToggle from "../components/ThemeToggle";

const NAV_ITEMS = [
  { to: "/", label: "Concursos" },
  { to: "/soon/historico", label: "Histórico Apostas" },
  { to: "/soon/comunidade", label: "Apostas Comunidade" },
  { to: "/soon/ranking", label: "Ranking" },
  { to: "/soon/estatisticas", label: "Estatísticas" },
  { divider: true, label: "Perfil", to: "/soon/perfil" },
  { to: "/soon/notificacoes", label: "Notificações" },
  { to: "/soon/definicoes", label: "Definições" },
  { to: "/soon/faq", label: "FAQ" },
];

function SidebarNav() {
  return (
    <ul className="nav flex-column">
      {NAV_ITEMS.map((item) => (
        <React.Fragment key={item.label}>
          {item.divider && <hr className="bg-warning" />}
          <li className="nav-item">
            <Link to={item.to} className="nav-link text-white">{item.label}</Link>
          </li>
        </React.Fragment>
      ))}
    </ul>
  );
}

export default function Layout({ children }) {
  const [showSidebar, setShowSidebar] = useState(false);
  const navigate = useNavigate();

  const handleSearch = (e) => {
    e.preventDefault();
    navigate("/soon/pesquisa");
  };

  return (
    <div className="d-flex flex-column flex-md-row min-vh-100">
      {/* Sidebar for md+ screens */}
      <div className="bg-custom text-white p-3 flex-shrink-0 text-center d-none d-md-block" style={{ minWidth: "200px", maxWidth: "250px" }}>
        <img className="joker-logo" src={jokerLogo} alt="Joker logo"/>
        <SidebarNav />
      </div>

      {/* Main content */}
      <div className="flex-grow-1 d-flex flex-column">
        {/* Top Navbar */}
        <nav className="navbar px-3 m-2 w-100 flex-wrap align-items-center">
          {/* Sidebar toggle button for mobile */}
          <button className="btn btn-outline-warning d-md-none mb-2" onClick={() => setShowSidebar(true)}>
            ☰
          </button>

          {/* Search bar (search itself is under development) */}
          <form className="d-flex flex-grow-1 me-3 bg-custom p-2 rounded mb-2 mb-md-0" onSubmit={handleSearch}>
            <input className="form-control me-2" type="search" placeholder="Pesquisar..." />
            <button className="btn btn-outline-warning" type="submit">🔍</button>
          </form>

          {/* Icons on the right */}
          <div className="ms-auto d-flex gap-3 align-items-center">
            <Link to="/soon/faq" className="text-body" title="FAQ">❓</Link>
            <Link to="/soon/notificacoes" className="text-body" title="Notificações">🔔</Link>
            <Link to="/soon/definicoes" className="text-body" title="Definições">⚙️</Link>
            <Link to="/soon/perfil" className="text-body" title="Perfil">👤</Link>
            <ThemeToggle />
          </div>
        </nav>

        {/* Mobile Offcanvas Sidebar */}
        {showSidebar && (
          <div className="offcanvas-mobile bg-custom text-white p-3 position-fixed top-0 start-0 vh-100" style={{ width: "250px", zIndex: 1050 }}>
            <button className="btn btn-outline-warning mb-3" onClick={() => setShowSidebar(false)}>✕ Fechar</button>
            <img className="joker-logo" src={jokerLogo} alt="Joker logo"/>
            <SidebarNav />
          </div>
        )}

        {/* Page content */}
        <div className="d-flex flex-grow-1 flex-column flex-md-row px-0">
          {children}
        </div>

        {/* Footer */}
        <footer className="bg-custom text-center text-white py-2 mt-auto w-100">
          <small>Copyright © {(new Date().getFullYear())}</small>
        </footer>
      </div>
    </div>
  );
}
