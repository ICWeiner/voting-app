import { useState } from "react";
import { useNavigate } from "react-router-dom";
import AuthForm from "../components/AuthForm";
import jokerLogo from "../assets/joker_logo.png";
import { setAuthHeader, setAuthUser } from "../helpers/axios_helper";

export default function LoginRegisterPage() {
  const [mode, setMode] = useState("login"); // "login" | "register"
  const navigate = useNavigate();

  const handleSuccess = (data) => {
    if (data && data.token) {
      // Save the token and who is logged in, then go home
      setAuthHeader(data.token);
      setAuthUser(data);
      navigate("/");
    }
  };

  return (
    <div className="d-flex justify-content-center my-5 px-3">
      <div className="card shadow-sm border-warning" style={{ width: "100%", maxWidth: "420px" }}>
        <div className="card-body p-4 p-md-5">
          <div className="text-center mb-4">
            <img src={jokerLogo} alt="Joker logo" style={{ width: "5em" }} />
          </div>

          <ul className="nav nav-tabs mb-4" role="tablist">
            <li className="nav-item flex-fill text-center">
              <button
                type="button"
                role="tab"
                aria-selected={mode === "login"}
                className={`nav-link ${mode === "login" ? "active" : ""}`}
                onClick={() => setMode("login")}
              >
                Entrar
              </button>
            </li>
            <li className="nav-item flex-fill text-center">
              <button
                type="button"
                role="tab"
                aria-selected={mode === "register"}
                className={`nav-link ${mode === "register" ? "active" : ""}`}
                onClick={() => setMode("register")}
              >
                Registar
              </button>
            </li>
          </ul>

          <h4 className="text-center mb-4 text-custom">
            {mode === "login" ? "Bem-vindo de volta" : "Criar uma conta"}
          </h4>

          <AuthForm key={mode} type={mode} onSuccess={handleSuccess} />
        </div>
      </div>
    </div>
  );
}
