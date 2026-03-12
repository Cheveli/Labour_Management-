import { useAuth } from "./context/AuthContext";
import LoginPage from "./pages/LoginPage";
import DashboardPage from "./pages/DashboardPage";

function App() {
  const { token } = useAuth();

  if (!token) {
    return <LoginPage />;
  }

  return <DashboardPage />;
}

export default App;
