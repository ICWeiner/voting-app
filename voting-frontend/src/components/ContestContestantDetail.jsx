import React, { useEffect, useState } from "react";
import { useParams, useNavigate } from "react-router-dom";
import Layout from "../pages/Layout";
import { request, getAuthUser } from "../helpers/axios_helper";

export default function ContestContestantDetail() {
  const { id } = useParams(); // contest id
  const navigate = useNavigate();
  const [contest, setContest] = useState(null);
  const [loading, setLoading] = useState(true);
  const [myVote, setMyVote] = useState(null); // contestantId the current user voted for
  const [voting, setVoting] = useState(false);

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

  const fetchMyVote = async () => {
    if (!authUser) {
      setMyVote(null);
      return;
    }
    try {
      const res = await request("get", `/vote/my?contestId=${id}`);
      // 204 No Content means the user has not voted yet
      setMyVote(res.status === 204 ? null : res.data?.contestantId ?? null);
    } catch {
      setMyVote(null);
    }
  };

  useEffect(() => {
    fetchContest();
    fetchMyVote();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [id]);

  const handleVote = async (contestantId) => {
    if (voting) return;
    setVoting(true);
    try {
      await request("post", "/vote", { contestId: Number(id), contestantId });
      setMyVote(contestantId);
      await fetchContest(); // refresh vote counts
    } catch (err) {
      console.error(err);
      alert(err.response?.data?.message || "Falha ao registar o voto.");
    } finally {
      setVoting(false);
    }
  };

  const handleSetResult = async (contestantId, contestantName) => {
    if (!window.confirm(`Marcar "${contestantName}" como vencedor deste concurso?`)) return;
    try {
      await request("put", `/contests/result/${id}`, { contestantId });
      await fetchContest();
    } catch (err) {
      console.error(err);
      alert(err.response?.data?.message || "Falha ao definir o resultado.");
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

  const { title, description, startDateTime, endDateTime, prize, contestContestants, winnerContestantId } = contest;

  const formatDateTime = (date) => {
    const d = new Date(date);
    return d.toLocaleString([], { dateStyle: "short", timeStyle: "short" });
  };

  const main = contestContestants?.find(c => !c.isSuperJoker);
  const superJoker = contestContestants?.find(c => c.isSuperJoker);
  const resultPublished = winnerContestantId != null;

  const renderContestantCard = (cc, headerLabel) => {
    if (!cc) return null;
    const contestantId = cc.contestant?.id;
    const isWinner = resultPublished && contestantId === winnerContestantId;
    const isMyVote = myVote === contestantId;
    const isMyVoteCorrect = isMyVote && isWinner;

    return (
      <div className="col-md-6 mb-4">
        <div className={`card shadow-sm ${isWinner ? "border-success" : "border-warning"}`}>
          <div className="card-header bg-custom text-white fw-bold d-flex justify-content-between align-items-center">
            <span>{headerLabel}</span>
            {isWinner && <span className="badge bg-warning text-dark">🏆 Vencedor</span>}
          </div>
          <div className="card-body bg-light text-custom">
            <p><strong>Nome:</strong> {cc.contestant?.name}</p>
            <p><strong>Profissão:</strong> {cc.contestant?.profession || "---"}</p>
            <p><strong>Idade:</strong> {cc.contestant?.age || "---"}</p>
            <p><strong>Estudos:</strong> {cc.contestant?.studies || "---"}</p>
            <p><strong>Notas:</strong> {cc.contestant?.notes || "---"}</p>
            <p><strong>Votos:</strong> {cc.voteCount ?? 0}</p>

            {/* outcome for the logged-in user, once the result is published */}
            {resultPublished && myVote !== null && (
              <span className={`badge ${isMyVoteCorrect ? "bg-success" : "bg-danger"}`}>
                {isMyVoteCorrect ? "Acertaste! ✔" : "Erraste ✘"}
              </span>
            )}

            {/* voting (only before the result is out) */}
            {!resultPublished && myVote !== null && (
              <span className={isMyVote ? "badge bg-success" : "badge bg-secondary"}>
                {isMyVote ? "O meu voto" : "Já votou neste concurso"}
              </span>
            )}
            {!resultPublished && myVote === null && (
              <button
                className="btn btn-warning text-custom"
                disabled={voting}
                onClick={() => handleVote(contestantId)}
              >
                {voting ? "A registar..." : "Votar"}
              </button>
            )}

            {/* admin can publish the result */}
            {isAdmin && !resultPublished && (
              <button
                className="btn btn-sm btn-outline-success ms-2"
                onClick={() => handleSetResult(contestantId, cc.contestant?.name)}
              >
                Marcar como vencedor
              </button>
            )}
          </div>
        </div>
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
          <div className="card-body bg-light text-custom">
            <p><strong>Título:</strong> {title}</p>
            <p><strong>Descrição:</strong> {description}</p>
            <p><strong>Início:</strong> {startDateTime ? formatDateTime(startDateTime) : "---"}</p>
            <p><strong>Fim:</strong> {endDateTime ? formatDateTime(endDateTime) : "---"}</p>
            <p><strong>Prémio:</strong> {prize != null ? `${prize} €` : "---"}</p>
            {resultPublished && (
              <p><strong>Resultado:</strong> <span className="text-success">publicado</span></p>
            )}
          </div>
        </div>

        {/* Contestants */}
        <div className="row">
          {renderContestantCard(main, "Concorrente Principal")}
          {renderContestantCard(superJoker, "Concorrente Super Joker")}
        </div>

        {/* Actions */}
        <div className="text-center mt-4">
          <button className="btn btn-warning me-2 text-custom" onClick={() => navigate(`/contest-contestants/edit/${id}`)}>Editar</button>
          <button className="btn btn-danger me-2" onClick={handleDelete}>Eliminar</button>
          <button className="btn btn-custom" onClick={() => navigate("/")}>Voltar</button>
        </div>
      </div>
    </Layout>
  );
}
