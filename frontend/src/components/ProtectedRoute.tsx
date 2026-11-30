import { Navigate, Outlet, useLocation } from "react-router-dom";
import { useAuth } from "../contexts/AuthContext";
export function ProtectedRoute({ adminOnly = false }: { adminOnly?: boolean }) {
  const { user, loading, admin } = useAuth();
  const location = useLocation();
  if (loading)
    return <div className="loading-screen">Carregando sua conta…</div>;
  if (!user)
    return <Navigate to="/login" state={{ from: location.pathname }} replace />;
  if (adminOnly && !admin) return <Navigate to="/" replace />;
  return <Outlet />;
}
