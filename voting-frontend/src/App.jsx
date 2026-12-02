// src/App.jsx
import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import LoginRegisterPage from "./pages/LoginRegisterPage";
import HomePage from "./pages/HomePage";
import ComingSoon from "./pages/ComingSoon";
import CreateContestContestantForm from "./components/CreateContestContestantForm";
import EditContestContestantForm from "./components/EditContestContestantForm";
import ContestContestantDetail from "./components/ContestContestantDetail";
import Navbar from "./components/NavBar";
import { getAuthUser } from "./helpers/axios_helper";

function NotFound() {
  return (
    <div style={{ padding: 20, textAlign: 'center' }}>
      <h1>404 - Page Not Found</h1>
      <p>The page you're looking for doesn't exist.</p>
    </div>
  );
}

// Managing contests is an admin capability; regular users only bet.
function RequireAdmin({ children }) {
  if (getAuthUser()?.role === "ADMIN") return children;
  return (
    <div style={{ padding: 20, textAlign: 'center' }}>
      <h4>Apenas administradores podem gerir concursos.</h4>
    </div>
  );
}

function App() {
  
  return (
    <Router>
      <Navbar /> 
      <Routes>
        <Route path="/" element={<HomePage />} />
        <Route path="/auth" element={<LoginRegisterPage/>} />
        <Route path="/soon/:feature" element={<ComingSoon />} />
        <Route path="*" element={<NotFound />} />
        <Route path="/contest-contestants/create" element={<RequireAdmin><CreateContestContestantForm /></RequireAdmin>} />
        <Route path="/contest-contestants/edit/:id" element={<RequireAdmin><EditContestContestantForm /></RequireAdmin>} />
        <Route path="/contest-contestants/detail/:id" element={<ContestContestantDetail />} />
      </Routes>
    </Router>
  );
}

export default App;