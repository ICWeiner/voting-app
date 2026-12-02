import { useState } from "react";
import { request, setAuthHeader } from "../helpers/axios_helper";

export default function AuthForm({ type, onSuccess }) {
  const [identifier, setIdentifier] = useState(""); // can be username OR email
  const [email, setEmail] = useState(""); // used only for register
  const [username, setUsername] = useState(""); // used only for register
  const [password, setPassword] = useState("");
  const [message, setMessage] = useState("");
  const [isError, setIsError] = useState(false);
  const [submitting, setSubmitting] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    setMessage("");

    const body = type === "register"
        ? { email, username, password }
        : { identifier, password };

    try {
      const res = await request("post", `/auth/${type}`, body);
      const data = res.data;

      if (type === "login" && data.token) {
        setAuthHeader(data.token);
      }

      setIsError(false);
      setMessage(type === "register" ? "Conta criada com sucesso!" : "Sessão iniciada!");
      onSuccess && onSuccess(data);
    } catch (err) {
      setIsError(true);
      setMessage(err.response?.data?.message || "Sem ligação ao servidor.");
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <form onSubmit={handleSubmit} noValidate={false}>
      {type === "register" ? (
        <>
          <div className="mb-3">
            <label htmlFor={`username-${type}`} className="form-label">Nome de utilizador</label>
            <input
              id={`username-${type}`}
              type="text"
              className="form-control"
              placeholder="ex.: diogo"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              minLength={3}
              maxLength={32}
              required
            />
            <small className="text-muted">3-32 caracteres: letras, números, . _ -</small>
          </div>
          <div className="mb-3">
            <label htmlFor={`email-${type}`} className="form-label">Email</label>
            <input
              id={`email-${type}`}
              type="email"
              className="form-control"
              placeholder="ex.: diogo@example.com"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              required
            />
          </div>
        </>
      ) : (
        <div className="mb-3">
          <label htmlFor={`identifier-${type}`} className="form-label">Utilizador ou Email</label>
          <input
            id={`identifier-${type}`}
            type="text"
            className="form-control"
            placeholder="ex.: diogo"
            value={identifier}
            onChange={(e) => setIdentifier(e.target.value)}
            required
          />
        </div>
      )}

      <div className="mb-4">
        <label htmlFor={`password-${type}`} className="form-label">Password</label>
        <input
          id={`password-${type}`}
          type="password"
          className="form-control"
          placeholder={type === "register" ? "mínimo 8 caracteres" : "a sua password"}
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          minLength={type === "register" ? 8 : undefined}
          required
        />
      </div>

      <button type="submit" className="btn btn-custom w-100" disabled={submitting}>
        {submitting ? "A enviar..." : type === "register" ? "Criar conta" : "Entrar"}
      </button>

      {message && (
        <div className={`alert ${isError ? "alert-danger" : "alert-success"} mt-3 py-2 mb-0`} role="alert">
          {message}
        </div>
      )}
    </form>
  );
}
