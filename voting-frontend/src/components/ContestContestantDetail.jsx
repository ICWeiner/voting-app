import React, { useEffect, useState } from "react";
import { Link, useParams, useNavigate } from "react-router-dom";
import Layout from "../pages/Layout";
import { request, getAuthUser } from "../helpers/axios_helper";

const PRIZE_OPTIONS = [0, 200, 500, 1000, 3000, 10000, 50000];

const formatPrize = (v) => `${Number(v).toLocaleString("pt-PT")} €`;

export default function ContestContestantDetail() {
  const { id } = useParams(); // contest id
  const navigate = useNavigate();
  const [contest, setContest] = useState(null);
  const [loading, setLoading] = useState(true);
  const [myBet, setMyBet] = useState(null); // prize value the current user bet on
  const [selectedPrize, setSelectedPrize] = useState(null);
  const [submitting, setSubmitting] = useState(false);
  const [adminPrize, setAdminPrize] = useState("");

  const authUser = getAuthUser();
  const isAdmin = authUser?.role === "ADMIN";

  const fetchContest = async () => {
    try {
      const res = await request("get", `/contests/${id}`);
      setContest(res.data);
    } catch (err) {
      console.error(err);
      alert("Falha ao carregar concurso: " + (err.response?.data?.message || err.message));
    } finally {
      setLoading(false);
    }
  };

  const fetchMyBet = async () => {
    if (!authUser) {
      setMyBet(null);
      return;
    }
    try {
      const res = await request("get", `/vote/my?contestId=${id}`);
      // 204 No Content means the user has not bet yet
      setMyBet(res.status === 204 ? null : res.data?.prize ?? null);
    } catch {
      setMyBet(null);
    }
  };

  useEffect(() => {
    fetchContest();
    fetchMyBet();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [id]);

  const handleVote = async () => {
    if (selectedPrize == null || submitting) return;
    setSubmitting(true);
    try {
      await request("post", "/vote", { contestId: Number(id), prize: selectedPrize });
      setMyBet(selectedPrize);
    } catch (err) {
      console.error(err);
      alert(err.response?.data?.message || "Falha ao registar a aposta.");
    } finally {
      setSubmitting(false);
    }
  };

  const handleSetResult = async () => {
    if (adminPrize === "") return;
    if (!window.confirm(`Publicar ${formatPrize(adminPrize)} como resultado final?`)) return;
    try {
      await request("put", `/contests/result/${id}`, { prize: Number(adminPrize) });
      await fetchContest();
    } catch (err) {
      console.error(err);
      alert(err.response?.data?.message || "Falha ao publicar o resultado.");
    }
  };

  const handleDelete = async () => {
    if (!window.confirm("Tem certeza que quer eliminar este concurso e os concorrentes relacionados?")) return;
    try {
      await request("delete", `/contests/delete/${id}`);
      alert("Concurso eliminado com sucesso!");
      navigate("/");
    } catch (err) {
      console.error(err);
      alert("Falha ao eliminar concurso: " + (err.response?.data?.message || err.message));
    }
  };

  if (loading) {
    return (
      <Layout>
        <div className="container my-4 text-center text-custom">
          <p>A carregar...</p>
        </div>
      </Layout>
    );
  }

  if (!contest) {
    return (
      <Layout>
        <div className="container my-4 text-center text-danger">
          <p>Concurso não encontrado</p>
        </div>
      </Layout>
    );
  }

  const { title, description, startDateTime, endDateTime, prize, contestContestants } = contest;

  const formatDateTime = (date) => {
    const d = new Date(date);
    return d.toLocaleString("pt-PT", { dateStyle: "short", timeStyle: "short" });
  };

  const main = contestContestants?.find(c => !c.isSuperJoker);
  const superJoker = contestContestants?.find(c => c.isSuperJoker);
  const resultPublished = prize != null;

  const renderContestantCard = (cc, headerLabel) => {
    if (!cc) return null;
    return (
      <div className="col-md-6 mb-4">
        <div className="card shadow-sm border-warning">
          <div className="card-header bg-custom text-white fw-bold">{headerLabel}</div>
          <div className="card-body bg-body-tertiary text-custom">
            <p><strong>Nome:</strong> {cc.contestant?.name}</p>
            <p><strong>Profissão:</strong> {cc.contestant?.profession || "---"}</p>
            <p><strong>Idade:</strong> {cc.contestant?.age || "---"}</p>
            <p><strong>Estudos:</strong> {cc.contestant?.studies || "---"}</p>
            <p><strong>Notas:</strong> {cc.contestant?.notes || "---"}</p>
          </div>
        </div>
      </div>
    );
  };

  const renderBetSection = () => {
    if (resultPublished) {
      return (
        <div>
          <p className="mb-2"><strong>Resultado final:</strong> {formatPrize(prize)}</p>
          {myBet != null && (
            <p className="mb-2"><strong>A sua aposta:</strong> {formatPrize(myBet)}</p>
          )}
          {myBet != null && (
            <span className={`badge ${myBet === prize ? "bg-success" : "bg-danger"}`}>
              {myBet === prize ? "Acertaste! ✔" : "Erraste ✘"}
            </span>
          )}
          {!authUser && (
            <p className="mb-0"><Link to="/auth">Entre</Link> para ver como correu a sua aposta.</p>
          )}
        </div>
      );
    }

    if (myBet != null) {
      return <p className="mb-0"><strong>A sua aposta:</strong> {formatPrize(myBet)}</p>;
    }

    if (!authUser) {
      return <p className="mb-0"><Link to="/auth">Entre ou registe-se</Link> para apostar neste concurso.</p>;
    }

    return (
      <div>
        <p className="text-muted mb-2">Qual vai ser o valor final do prémio?</p>
        <div className="d-flex flex-wrap gap-2 mb-3">
          {PRIZE_OPTIONS.map((value) => (
            <button
              key={value}
              type="button"
              className={`btn btn-sm ${selectedPrize === value ? "btn-custom" : "btn-outline-secondary"}`}
              onClick={() => setSelectedPrize(value)}
            >
              {formatPrize(value)}
            </button>
          ))}
        </div>
        <button className="btn btn-warning text-custom" disabled={selectedPrize == null || submitting} onClick={handleVote}>
          {submitting ? "A registar..." : "Apostar"}
        </button>
      </div>
    );
  };

  return (
    <Layout>
      <div className="container my-4">
          <h2 className="text-center mb-4 text-custom">Detalhes do Concurso</h2>

        {/* Contest info */}
        <div className="card shadow-sm border-warning mb-4">
          <div className="card-header bg-custom text-white fw-bold">Informação do Concurso</div>
          <div className="card-body bg-body-tertiary text-custom">
            <p><strong>Título:</strong> {title}</p>
            <p><strong>Descrição:</strong> {description}</p>
            <p><strong>Início:</strong> {startDateTime ? formatDateTime(startDateTime) : "---"}</p>
            <p><strong>Fim:</strong> {endDateTime ? formatDateTime(endDateTime) : "---"}</p>
            <p>
              <strong>Resultado:</strong>{" "}
              {resultPublished
                ? <span className="text-success">{formatPrize(prize)}</span>
                : <span className="text-muted">aguarda emissão</span>}
            </p>
          </div>
        </div>

        {/* Team */}
        <div className="row">
          {renderContestantCard(main, "Concorrente Principal")}
          {renderContestantCard(superJoker, "Concorrente Super Joker")}
        </div>

        {/* Betting */}
        <div className="card shadow-sm border-warning mb-4">
          <div className="card-header bg-custom text-white fw-bold">Aposta no Resultado</div>
          <div className="card-body bg-body-tertiary text-custom">
            {renderBetSection()}
          </div>
        </div>

        {/* Admin: publish the final result */}
        {isAdmin && !resultPublished && (
          <div className="card shadow-sm border-success mb-4">
            <div className="card-header bg-custom text-white fw-bold">Publicar Resultado (admin)</div>
            <div className="card-body bg-body-tertiary text-custom d-flex flex-wrap gap-2 align-items-center">
              <label className="form-label mb-0 me-1" htmlFor="admin-prize-select">Valor final do prémio:</label>
              <select
                id="admin-prize-select"
                className="form-select w-auto"
                value={adminPrize}
                onChange={(e) => setAdminPrize(e.target.value)}
              >
                <option value="">Selecione o valor</option>
                {PRIZE_OPTIONS.map((value) => (
                  <option key={value} value={value}>{formatPrize(value)}</option>
                ))}
              </select>
              <button className="btn btn-sm btn-outline-success" disabled={adminPrize === ""} onClick={handleSetResult}>
                Publicar resultado
              </button>
            </div>
          </div>
        )}

        {/* Actions */}
        <div className="text-center mt-4">
          {isAdmin && (
            <>
              <button className="btn btn-warning me-2 text-custom" onClick={() => navigate(`/contest-contestants/edit/${id}`)}>Editar</button>
              <button className="btn btn-danger me-2" onClick={handleDelete}>Eliminar</button>
            </>
          )}
          <button className="btn btn-custom" onClick={() => navigate("/")}>Voltar</button>
        </div>
      </div>
    </Layout>
  );
}
