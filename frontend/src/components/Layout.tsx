import { NavLink, Outlet } from "react-router-dom";
import {
  LayoutDashboard,
  CalendarDays,
  MapPin,
  Users,
  ShieldCheck,
  Ticket,
  Wallet,
  LogOut,
  ArrowUpRight,
} from "./Icons";
import { useAuth } from "../contexts/AuthContext";
export function Brand() {
  return (
    <div className="brand">
      <span className="brand-mark">
        Q<span>F</span>
      </span>
      <span>
        Quadra<span>Fácil</span>
        <small>SEU JOGO, SEU HORÁRIO.</small>
      </span>
    </div>
  );
}
export function Layout() {
  const { user, admin, logout } = useAuth();
  const menu = [
    { to: "/", text: "Visão geral", icon: LayoutDashboard },
    { to: "/quadras", text: "Quadras", icon: MapPin },
    {
      to: "/agendamentos",
      text: admin ? "Agendamentos" : "Minhas reservas",
      icon: CalendarDays,
    },
    { to: "/planos", text: "Planos", icon: Ticket },
    {
      to: "/assinaturas",
      text: admin ? "Assinaturas" : "Minha assinatura",
      icon: Wallet,
    },
    ...(admin
      ? [
          { to: "/usuarios", text: "Usuários", icon: Users },
          { to: "/permissoes", text: "Permissões", icon: ShieldCheck },
        ]
      : []),
  ];
  return (
    <div className="app-shell">
      <aside className="sidebar">
        <NavLink to="/" className="brand-link">
          <Brand />
        </NavLink>
        <div className="nav-label">SEU ESPAÇO</div>
        <nav aria-label="Menu principal">
          {menu.map(({ to, text, icon: Icon }) => (
            <NavLink key={to} to={to} end={to === "/"}>
              <Icon size={19} />
              {text}
            </NavLink>
          ))}
        </nav>
        <div className="sidebar-tip">
          <span className="mini-court" aria-hidden="true">
            ↗
          </span>
          <strong>Mais jogo. Menos espera.</strong>
          <p>Reserve seu próximo horário e reúna a turma.</p>
          <NavLink to="/agendamentos">
            Organizar um jogo <ArrowUpRight size={16} />
          </NavLink>
        </div>
        <div className="sidebar-bottom">
          <div className="avatar">{user?.nome.charAt(0)}</div>
          <div>
            <strong>{user?.nome}</strong>
            <small>{admin ? "Administrador" : "Jogador"}</small>
          </div>
          <button
            className="icon-button"
            aria-label="Sair da conta"
            title="Sair"
            onClick={logout}
          >
            <LogOut size={18} />
          </button>
        </div>
      </aside>
      <div className="workspace">
        <header className="topbar">
          <span>Bem-vindo ao seu espaço de jogo</span>
          <span className="topbar-status">
            <i /> QuadraFácil <b>•</b> {admin ? "Gestão" : "Jogador"}
          </span>
        </header>
        <main className="main-content">
          <Outlet />
        </main>
        <footer>
          QuadraFácil <span>Feito para conectar pessoas ao esporte.</span>
        </footer>
      </div>
    </div>
  );
}
