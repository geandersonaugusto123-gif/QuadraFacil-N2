import { CrudPage } from "../components/CrudPage";
import { useOptions } from "../hooks/useOptions";
import type { Permission } from "../types";
export function UsuariosPage() {
  const roles = useOptions("permissoes");
  return (
    <CrudPage
      title="Usuários"
      eyebrow="QUEM FAZ O JOGO ACONTECER"
      description="Gerencie jogadores, dados de acesso e perfis do sistema."
      resource="usuarios"
      defaults={{
        nome: "",
        username: "",
        email: "",
        senha: "",
        telefone: "",
        permissaoIds: [],
      }}
      toForm={(r) => ({
        ...r,
        senha: "",
        permissaoIds: r.permissoes.map((p: Permission) => p.id),
      })}
      extra={
        roles.error && (
          <div className="alert error" role="alert">
            {roles.error}
          </div>
        )
      }
      columns={[
        {
          label: "Usuário",
          render: (r) => (
            <div className="cell-title">
              {r.nome}
              <small>@{r.username}</small>
            </div>
          ),
        },
        {
          label: "Contato",
          render: (r) => (
            <span>
              {r.email}
              <small className="block">{r.telefone}</small>
            </span>
          ),
        },
        {
          label: "Perfis",
          render: (r) =>
            r.permissoes.map((p: Permission) => (
              <span className="badge muted" key={p.id}>
                {p.nome}
              </span>
            )),
        },
      ]}
      fields={[
        {
          name: "nome",
          label: "Nome completo",
          required: true,
          maxLength: 100,
        },
        {
          name: "username",
          label: "Nome de usuário",
          required: true,
          maxLength: 60,
          hint: "3 a 60 letras, números, pontos, hífen ou sublinhado.",
        },
        {
          name: "email",
          label: "E-mail",
          type: "email",
          required: true,
          maxLength: 160,
        },
        { name: "telefone", label: "Telefone", maxLength: 25 },
        {
          name: "senha",
          label: "Senha",
          type: "password",
          maxLength: 72,
          hint: "Mínimo de 6 caracteres. Ao editar, deixe vazio para manter.",
        },
        {
          name: "permissaoIds",
          label: "Perfis de acesso",
          type: "multiselect",
          options: roles.options,
          required: true,
          hint: "Use Ctrl ou Cmd para selecionar mais de um perfil.",
        },
      ]}
    />
  );
}
