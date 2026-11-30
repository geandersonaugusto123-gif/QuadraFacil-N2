import { CrudPage } from "../components/CrudPage";
import { Badge } from "../components/Badge";
import { money } from "../types";
import { useAuth } from "../contexts/AuthContext";
import { imageUrl } from "../services/api";
export function QuadrasPage() {
  const { admin } = useAuth();
  return (
    <CrudPage
      title="Quadras"
      eyebrow="ENCONTRE SEU PRÓXIMO JOGO"
      description="Espaços para reunir a turma, treinar e fazer acontecer."
      resource="quadras"
      readOnly={!admin}
      upload
      defaults={{
        nome: "",
        tipo: "FUTSAL",
        descricao: "",
        precoHora: "",
        status: "DISPONIVEL",
      }}
      columns={[
        {
          label: "Quadra",
          render: (r) => (
            <div className="court-cell">
              {r.imagemUrl ? (
                <img src={imageUrl(r.imagemUrl)} alt={"Foto de " + r.nome} />
              ) : (
                <span className="court-placeholder">QF</span>
              )}
              <div className="cell-title">
                {r.nome}
                <small>{r.descricao}</small>
              </div>
            </div>
          ),
        },
        { label: "Modalidade", render: (r) => r.tipo },
        { label: "Valor / hora", render: (r) => money(r.precoHora) },
        { label: "Situação", render: (r) => <Badge value={r.status} /> },
      ]}
      fields={[
        {
          name: "nome",
          label: "Nome da quadra",
          required: true,
          maxLength: 100,
        },
        {
          name: "tipo",
          label: "Modalidade",
          type: "select",
          required: true,
          options: ["FUTSAL", "SOCIETY", "BASQUETE", "VOLEI", "TENIS"].map(
            (value) => ({ value, label: value }),
          ),
        },
        {
          name: "precoHora",
          label: "Preço por hora (R$)",
          type: "number",
          min: 0.01,
          step: "0.01",
          required: true,
        },
        {
          name: "status",
          label: "Situação",
          type: "select",
          required: true,
          options: [
            { value: "DISPONIVEL", label: "Disponível" },
            { value: "INDISPONIVEL", label: "Indisponível" },
            { value: "MANUTENCAO", label: "Em manutenção" },
          ],
        },
        { name: "descricao", label: "Descrição", type: "textarea" },
      ]}
    />
  );
}
