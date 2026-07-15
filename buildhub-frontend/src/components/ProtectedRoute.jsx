import { Navigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

export default function ProtectedRoute({ children }) {
  const { estConnecte } = useAuth();
  if (!estConnecte) {
    return <Navigate to="/connexion" replace />;
  }
  return children;
}
