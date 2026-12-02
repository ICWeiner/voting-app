import AuthForm from "../components/AuthForm";
import { useNavigate } from "react-router-dom";
import { setAuthHeader, setAuthUser } from '../helpers/axios_helper';

export default function LoginRegisterPage() {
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
    <div style={{ maxWidth: "400px", margin: "2rem auto" }}>
      <AuthForm type="register" onSuccess={handleSuccess} />
      <hr />
      <AuthForm type="login" onSuccess={handleSuccess} />
    </div>
  );
}
