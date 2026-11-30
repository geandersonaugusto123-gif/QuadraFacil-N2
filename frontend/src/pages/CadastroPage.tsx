import { useState, type FormEvent } from "react";
import { Link, useNavigate } from "react-router-dom";
import { api, apiError } from "../services/api";
import { useAuth } from "../contexts/AuthContext";
import { Brand } from "../components/Layout";
export function CadastroPage() {
  const [values, setValues] = useState({
      nome: "",
      username: "",
      email: "",
      telefone: "",
      senha: "",
    }),
    [error, setError] = useState(""),
    [errors, setErrors] = useState<Record<string, string>>({}),
    [busy, setBusy] = useState(false);
  const { login } = useAuth(),
    navigate = useNavigate();
  async function submit(e: FormEvent) {
    e.preventDefault();
    setBusy(true);
    setError("");
    setErrors({});
    try {
      await api.post("/auth/cadastro", values);
      await login(values.username, values.senha);
      navigate("/");
    } catch (e) {
      const info = apiError(e);
      setError(info.message);
      setErrors(info.errors);
    } finally {
      setBusy(false);
    }
  }
  return (
    <main className="register-page">
      <Link to="/login" className="brand-link">
        <Brand />
      </Link>
      <section className="panel register-card">
        <p className="eyebrow">FAÇA PARTE DO JOGO</p>
        <h1>Crie sua conta</h1>
        <p>Seu próximo encontro com o esporte começa aqui.</p>
        {error && (
          <div className="alert error" role="alert">
            {error}
          </div>
        )}
        <form onSubmit={submit}>
          {[
            { name: "nome", label: "Nome completo", type: "text", max: 100 },
            {
              name: "username",
              label: "Nome de usuário",
              type: "text",
              max: 60,
            },
            { name: "email", label: "E-mail", type: "email", max: 160 },
            {
              name: "telefone",
              label: "Telefone (opcional)",
              type: "tel",
              max: 25,
            },
            {
              name: "senha",
              label: "Senha (mínimo de 6 caracteres)",
              type: "password",
              max: 72,
            },
          ].map((f) => (
            <div className="form-field" key={f.name}>
              <label htmlFor={f.name}>{f.label}</label>
              <input
                id={f.name}
                type={f.type}
                required={f.name !== "telefone"}
                minLength={f.name === "senha" ? 6 : undefined}
                maxLength={f.max}
                value={values[f.name as keyof typeof values]}
                onChange={(e) =>
                  setValues({ ...values, [f.name]: e.target.value })
                }
                autoComplete={f.name === "senha" ? "new-password" : undefined}
              />
              {errors[f.name] && (
                <small className="field-error">{errors[f.name]}</small>
              )}
            </div>
          ))}
          <button className="button primary" disabled={busy}>
            {busy ? "Criando conta…" : "Criar minha conta"}
          </button>
        </form>
        <p className="auth-switch">
          Já tem uma conta? <Link to="/login">Entrar</Link>
        </p>
      </section>
    </main>
  );
}
