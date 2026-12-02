import { Link, useNavigate } from "react-router-dom";
import { getAuthUser, logout } from "../helpers/axios_helper";

export default function Navbar() {
  const navigate = useNavigate();
  const user = getAuthUser();

  const handleLogout = () => {
    logout();
    navigate("/");
  };

  return (
    <nav style={{ padding: "0.75rem 1rem", borderBottom: "1px solid #ccc", display: "flex", alignItems: "center", gap: "1rem" }}>
      <Link to="/">Concursos</Link>
      <span style={{ marginLeft: "auto", display: "flex", alignItems: "center", gap: "0.75rem" }}>
        {user ? (
          <>
            <span>Olá, {user.username}</span>
            <button className="btn btn-sm btn-outline-secondary" onClick={handleLogout}>Sair</button>
          </>
        ) : (
          <Link to="/auth">Login / Register</Link>
        )}
      </span>
    </nav>
  );
}
