import { Link, useParams } from "react-router-dom";
import Layout from "./Layout";

const FEATURE_NAMES = {
  historico: "Histórico de Apostas",
  comunidade: "Apostas da Comunidade",
  ranking: "Ranking",
  estatisticas: "Estatísticas",
  perfil: "Perfil",
  notificacoes: "Notificações",
  definicoes: "Definições",
  faq: "FAQ",
  pesquisa: "Pesquisa",
};

export default function ComingSoon() {
  const { feature } = useParams();
  const name = FEATURE_NAMES[feature] || "Esta página";

  return (
    <Layout>
      <div className="container my-5 text-center">
        <h2 className="text-custom mb-3">{name}</h2>
        <p className="text-muted mb-4">
          🚧 Esta funcionalidade ainda está em desenvolvimento — brevemente!
        </p>
        <Link to="/" className="btn btn-custom">Voltar aos concursos</Link>
      </div>
    </Layout>
  );
}
