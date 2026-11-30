import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import {
  ArrowUpRight,
  MapPin,
  CalendarDays,
  Ticket,
  Wallet,
  ArrowRight,
} from "../components/Icons";
import { useAuth } from "../contexts/AuthContext";
import { api, apiError } from "../services/api";
import { Badge } from "../components/Badge";
import type { DataRow } from "../types";
import { date, money, today } from "../types";
export function DashboardPage() {
  const { user, admin } = useAuth();
  const [courts, setCourts] = useState<DataRow[]>([]),
    [bookings, setBookings] = useState<DataRow[]>([]),
    [plans, setPlans] = useState<DataRow[]>([]),
    [subs, setSubs] = useState<DataRow[]>([]),
    [loading, setLoading] = useState(true),
    [error, setError] = useState("");
  useEffect(() => {
    Promise.all(
      ["quadras", "agendamentos", "planos", "assinaturas"].map((r) =>
        api.get<DataRow[]>("/" + r),
      ),
    )
      .then(([q, a, p, s]) => {
        setCourts(q.data);
        setBookings(a.data);
        setPlans(p.data);
        setSubs(s.data);
      })
      .catch((e) => setError(apiError(e).message))
      .finally(() => setLoading(false));
  }, []);
  const upcoming = bookings
    .filter((b) => b.status !== "CANCELADO" && b.dataAgendamento >= today())
    .sort((a, b) =>
      (a.dataAgendamento + a.horaInicio).localeCompare(
        b.dataAgendamento + b.horaInicio,
      ),
    )
    .slice(0, 4);
  return (
    <>
      <div className="page-heading">
        <div>
          <p className="eyebrow">BOM TER VOCÊ POR AQUI</p>
          <h1>
            Olá, {user?.nome.split(" ")[0]}
            <span className="greeting-dot">.</span>
          </h1>
          <p>Seu espaço para organizar o esporte e aproveitar cada partida.</p>
        </div>
        <span className="date-pill">
          {new Intl.DateTimeFormat("pt-BR", { dateStyle: "long" }).format(
            new Date(),
          )}
        </span>
      </div>
      {error && (
        <div className="alert error" role="alert">
          {error}
        </div>
      )}
      <section className="dashboard-hero">
        <div className="hero-copy">
          <span className="hero-label">
            <i /> A PRÓXIMA PARTIDA É SUA
          </span>
          <h2>
            Menos planejamento.
            <br />
            Mais tempo em quadra.
          </h2>
          <p>
            Escolha o espaço, combine o horário e deixe o resto com a gente.
          </p>
          <Link className="button lime" to="/agendamentos">
            Agendar uma partida <ArrowUpRight size={18} />
          </Link>
        </div>
        <div className="hero-stamp">
          ESPORTE QUE
          <br />
          <strong>CONECTA.</strong>
        </div>
      </section>
      <div className="stats-grid">
        {[
          {
            label: "Quadras disponíveis",
            value: courts.filter((q) => q.status === "DISPONIVEL").length,
            icon: MapPin,
            to: "/quadras",
            note: "Encontre seu espaço",
          },
          {
            label: admin ? "Reservas na agenda" : "Suas reservas",
            value: bookings.filter(
              (b) => b.status !== "CANCELADO" && b.dataAgendamento >= today(),
            ).length,
            icon: CalendarDays,
            to: "/agendamentos",
            note: "Próximos encontros",
          },
          {
            label: "Planos ativos",
            value: plans.filter((p) => p.ativo).length,
            icon: Ticket,
            to: "/planos",
            note: "Vantagens para jogar mais",
          },
          {
            label: admin ? "Assinaturas vigentes" : "Sua assinatura",
            value: subs.filter(
              (s) =>
                s.status === "ATIVA" &&
                s.dataInicio <= today() &&
                s.dataFim >= today(),
            ).length,
            icon: Wallet,
            to: "/assinaturas",
            note: "Benefícios em movimento",
          },
        ].map(({ label, value, icon: Icon, to, note }) => (
          <Link to={to} className="stat-card" key={label}>
            <div>
              <span>{label}</span>
              <Icon size={20} />
            </div>
            <strong>{loading ? "—" : value}</strong>
            <p>
              {note}
              <ArrowUpRight size={15} />
            </p>
          </Link>
        ))}
      </div>
      <div className="dashboard-bottom">
        <section className="panel upcoming-panel">
          <div className="section-title">
            <div>
              <p className="eyebrow">AGENDA EM DIA</p>
              <h2>Próximas partidas</h2>
            </div>
            <Link to="/agendamentos">
              Ver agenda <ArrowRight size={16} />
            </Link>
          </div>
          {loading ? (
            <div className="empty-state">Carregando agenda…</div>
          ) : !upcoming.length ? (
            <div className="empty-state">
              <CalendarDays size={30} />
              <h3>Sua próxima partida espera por você</h3>
              <p>Reserve um horário para começar.</p>
            </div>
          ) : (
            upcoming.map((b) => (
              <div className="booking-preview" key={b.id}>
                <div className="calendar-tile">
                  <strong>{b.dataAgendamento.slice(8)}</strong>
                  <span>
                    {date(b.dataAgendamento).slice(3, 5)}/
                    {b.dataAgendamento.slice(0, 4)}
                  </span>
                </div>
                <div className="cell-title">
                  {b.quadra.nome}
                  <small>
                    {b.horaInicio.slice(0, 5)} – {b.horaFim.slice(0, 5)} ·{" "}
                    {b.usuario.nome}
                  </small>
                </div>
                <div className="booking-price">
                  {money(b.valorTotal)}
                  <Badge value={b.status} />
                </div>
              </div>
            ))
          )}
        </section>
        <section className="game-note">
          <Ticket size={28} />
          <p className="eyebrow">VANTAGEM DE QUEM JOGA</p>
          <h2>
            Esporte na rotina.
            <br />
            Desconto na reserva.
          </h2>
          <p>
            Conheça os planos e encontre o incentivo que faltava para a próxima
            partida.
          </p>
          <Link to="/planos">
            Explorar planos <ArrowUpRight size={18} />
          </Link>
          <div className="court-art" aria-hidden="true">
            <i />
          </div>
        </section>
      </div>
    </>
  );
}
