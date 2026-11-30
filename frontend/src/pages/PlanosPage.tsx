import { CrudPage } from "../components/CrudPage";
import { Badge } from "../components/Badge";
import { money } from "../types";
import { useAuth } from "../contexts/AuthContext";
export function PlanosPage() {
  const { admin } = useAuth();
  return (
    <CrudPage
      title="Planos"
      eyebrow="MAIS VANTAGENS EM QUADRA"
      description="Benefícios para quem faz do esporte parte da rotina."
      resource="planos"
      readOnly={!admin}
      defaults={{
        nome: "",
        descricao: "",
        preco: "",
        duracaoDias: 30,
        descontoPercentual: 0,
        ativo: true,
      }}
      columns={[
        {
          label: "Plano",
          render: (r) => (
            <div className="cell-title">
              {r.nome}
              <small>{r.descricao}</small>
            </div>
          ),
        },
        { label: "Valor", render: (r) => money(r.preco) },
        { label: "Duração", render: (r) => r.duracaoDias + " dias" },
        { label: "Desconto", render: (r) => r.descontoPercentual + "%" },
        { label: "Situação", render: (r) => <Badge value={r.ativo} /> },
      ]}
      fields={[
        {
          name: "nome",
          label: "Nome do plano",
          required: true,
          maxLength: 100,
        },
        {
          name: "preco",
          label: "Preço (R$)",
          type: "number",
          min: 0.01,
          step: "0.01",
          required: true,
        },
        {
          name: "duracaoDias",
          label: "Duração em dias",
          type: "number",
          min: 1,
          max: 366,
          required: true,
        },
        {
          name: "descontoPercentual",
          label: "Desconto nas reservas (%)",
          type: "number",
          min: 0,
          max: 100,
          step: "0.01",
          required: true,
        },
        { name: "descricao", label: "Descrição", type: "textarea" },
        { name: "ativo", label: "Plano ativo", type: "checkbox" },
      ]}
    />
  );
}
