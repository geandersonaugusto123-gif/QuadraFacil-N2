import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";
import { AuthProvider } from "./contexts/AuthContext";
import { ProtectedRoute } from "./components/ProtectedRoute";
import { Layout } from "./components/Layout";
import { DashboardPage } from "./pages/DashboardPage";
import { LoginPage } from "./pages/LoginPage";
import { CadastroPage } from "./pages/CadastroPage";
import { QuadrasPage } from "./pages/QuadrasPage";
import { AgendamentosPage } from "./pages/AgendamentosPage";
import { PlanosPage } from "./pages/PlanosPage";
import { AssinaturasPage } from "./pages/AssinaturasPage";
import { UsuariosPage } from "./pages/UsuariosPage";
import { PermissoesPage } from "./pages/PermissoesPage";
export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route path="/cadastro" element={<CadastroPage />} />
          <Route element={<ProtectedRoute />}>
            <Route element={<Layout />}>
              <Route index element={<DashboardPage />} />
              <Route path="quadras" element={<QuadrasPage />} />
              <Route path="agendamentos" element={<AgendamentosPage />} />
              <Route path="planos" element={<PlanosPage />} />
              <Route path="assinaturas" element={<AssinaturasPage />} />
              <Route element={<ProtectedRoute adminOnly />}>
                <Route path="usuarios" element={<UsuariosPage />} />
                <Route path="permissoes" element={<PermissoesPage />} />
              </Route>
            </Route>
          </Route>
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </AuthProvider>
    </BrowserRouter>
  );
}
