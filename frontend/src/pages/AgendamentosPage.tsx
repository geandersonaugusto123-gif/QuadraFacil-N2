import { CrudPage } from "../components/CrudPage";
import { Badge } from "../components/Badge";
import { Availability } from "../components/Availability";
import { useOptions } from "../hooks/useOptions";
import { useAuth } from "../contexts/AuthContext";
import { date, money, today } from "../types";
export function AgendamentosPage() {
  const { admin, user } = useAuth();
  const users = useOptions("usuarios", admin),
    courts = useOptions("quadras");
  return (
    <CrudPage
      key={admin ? "admin" : "user"}
      title={admin ? "Agendamentos" : "Minhas reservas"}
      eyebrow="SEU PRÓXIMO ENCONTRO EM QUADRA"
      description="Organize horários, acompanhe reservas e prepare o próximo jogo."
      resource="agendamentos"
      defaults={{
        usuarioId: user?.id,
        quadraId: "",
        dataAgendamento: today(),
        horaInicio: "18:00",
        horaFim: "19:00",
        status: "PENDENTE",
        observacoes: "",
      }}
      toForm={(r) => ({
        usuarioId: r.usuario.id,
        quadraId: r.quadra.id,
        dataAgendamento: r.dataAgendamento,
        horaInicio: r.horaInicio.slice(0, 5),
        horaFim: r.horaFim.slice(0, 5),
        status: admin
          ? r.status
          : r.status === "CANCELADO"
            ? "CANCELADO"
            : "PENDENTE",
        observacoes: r.observacoes,
      })}
      extra={
        <>
          <Availability options={courts.options} />
          {(users.error || courts.error) && (
            <div role="alert" className="alert error">
              {users.error || courts.error}
            </div>
          )}
        </>
      }
      columns={[
        {
          label: "Reserva",
          render: (r) => (
            <div className="cell-title">
              {r.quadra.nome}
              <small>
                {r.usuario.nome} · #{r.id}
              </small>
            </div>
          ),
        },
        { label: "Data", render: (r) => date(r.dataAgendamento) },
        {
          label: "Horário",
          render: (r) =>
            r.horaInicio.slice(0, 5) + " – " + r.horaFim.slice(0, 5),
        },
        { label: "Total", render: (r) => money(r.valorTotal) },
        { label: "Situação", render: (r) => <Badge value={r.status} /> },
      ]}
      fields={[
        {
          name: "usuarioId",
          label: "Cliente",
          type: "select",
          required: true,
          options: admin
            ? users.options
            : [{ value: user!.id, label: user!.nome }],
        },
        {
          name: "quadraId",
          label: "Quadra",
          type: "select",
          required: true,
          options: courts.options,
        },
        {
          name: "dataAgendamento",
          label: "Data",
          type: "date",
          required: true,
          min: today(),
        },
        { name: "horaInicio", label: "Início", type: "time", required: true },
        { name: "horaFim", label: "Término", type: "time", required: true },
        {
          name: "status",
          label: "Situação",
          type: "select",
          required: true,
          options: (admin
            ? ["PENDENTE", "CONFIRMADO", "CANCELADO", "FINALIZADO"]
            : ["PENDENTE", "CANCELADO"]
          ).map((value) => ({ value, label: value })),
        },
        { name: "observacoes", label: "Observações", type: "textarea" },
      ]}
      toPayload={(v) => ({
        ...v,
        usuarioId: Number(v.usuarioId),
        quadraId: Number(v.quadraId),
      })}
    />
  );
}
