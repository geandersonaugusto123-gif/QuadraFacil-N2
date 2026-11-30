import { CrudPage } from "../components/CrudPage";
export function PermissoesPage() {
  return (
    <CrudPage
      title="Permissões"
      eyebrow="ACESSO COM ORGANIZAÇÃO"
      description="Defina perfis de acesso e mantenha a gestão nas mãos certas."
      resource="permissoes"
      defaults={{ nome: "", descricao: "" }}
      extra={
        <div className="info-strip">
          ADMIN gerencia o sistema. USER acessa os próprios dados. Perfis
          adicionais identificam grupos sem conceder acesso administrativo.
        </div>
      }
      columns={[
        { label: "Perfil", render: (r) => <strong>{r.nome}</strong> },
        { label: "Descrição", render: (r) => r.descricao },
      ]}
      fields={[
        {
          name: "nome",
          label: "Nome do perfil",
          required: true,
          maxLength: 40,
          hint: "Letras maiúsculas, números e sublinhado. Ex.: ATENDENTE.",
        },
        {
          name: "descricao",
          label: "Descrição",
          required: true,
          maxLength: 160,
        },
      ]}
    />
  );
}
