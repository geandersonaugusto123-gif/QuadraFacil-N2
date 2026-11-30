import { CrudPage } from "../components/CrudPage";
import { Badge } from "../components/Badge";
import { useOptions } from "../hooks/useOptions";
import { useAuth } from "../contexts/AuthContext";
import { date, money, today } from "../types";
export function AssinaturasPage() {
  const { admin } = useAuth();
  const users = useOptions("usuarios", admin),
    plans = useOptions("planos");
  return (
    <CrudPage
      title={admin ? "Assinaturas" : "Minha assinatura"}
      eyebrow="ESPORTE COM BENEFÍCIOS"
      description="Vincule clientes a planos e acompanhe o período contratado."
      resource="assinaturas"
      readOnly={!admin}
      defaults={{
        usuarioId: "",
        planoId: "",
        dataInicio: today(),
        status: "ATIVA",
      }}
      toForm={(r) => ({
        usuarioId: r.usuario.id,
        planoId: r.plano.id,
        dataInicio: r.dataInicio,
        status: r.status,
      })}
      extra={
        <>
          <div className="info-strip">
            O término e o valor são calculados pelo plano. Assinaturas ativas
            não podem se sobrepor para o mesmo cliente.
          </div>
          {(users.error || plans.error) && (
            <div className="alert error" role="alert">
              {users.error || plans.error}
            </div>
          )}
        </>
      }
      columns={[
        {
          label: "Cliente / plano",
          render: (r) => (
            <div className="cell-title">
              {r.usuario.nome}
              <small>{r.plano.nome}</small>
            </div>
          ),
        },
        {
          label: "Período",
          render: (r) => (
            <span>
              {date(r.dataInicio)}
              <small className="block">até {date(r.dataFim)}</small>
            </span>
          ),
        },
        { label: "Valor contratado", render: (r) => money(r.valorContratado) },
        { label: "Desconto", render: (r) => r.descontoContratado + "%" },
        {
          label: "Situação",
          render: (r) => (
            <>
              <Badge value={r.status} />
              {r.status === "ATIVA" && r.dataFim < today() && (
                <small className="block">Período encerrado</small>
              )}
            </>
          ),
        },
      ]}
      fields={[
        {
          name: "usuarioId",
          label: "Cliente",
          type: "select",
          options: users.options,
          required: true,
        },
        {
          name: "planoId",
          label: "Plano",
          type: "select",
          options: plans.options,
          required: true,
        },
        {
          name: "dataInicio",
          label: "Data inicial",
          type: "date",
          required: true,
        },
        {
          name: "status",
          label: "Situação",
          type: "select",
          required: true,
          options: [
            { value: "ATIVA", label: "Ativa" },
            { value: "CANCELADA", label: "Cancelada" },
          ],
        },
      ]}
    />
  );
}
