import { useState, type FormEvent } from "react";
import { Link, useNavigate, useLocation } from "react-router-dom";
import { ArrowRight, ArrowUpRight } from "../components/Icons";
import { useAuth } from "../contexts/AuthContext";
import { apiError } from "../services/api";
import { Brand } from "../components/Layout";
export function LoginPage() {
  const { login } = useAuth(),
    navigate = useNavigate(),
    location = useLocation();
  const [username, setUsername] = useState(""),
    [senha, setSenha] = useState(""),
    [error, setError] = useState(""),
    [busy, setBusy] = useState(false);
  async function submit(e: FormEvent) {
    e.preventDefault();
    setBusy(true);
    setError("");
    try {
      await login(username, senha);
      navigate(location.state?.from || "/", { replace: true });
    } catch (e) {
      setError(apiError(e).message);
    } finally {
      setBusy(false);
    }
  }
  return (
    <div className="auth-page">
      <section className="auth-story">
        <Brand />
        <div>
          <p className="hero-label">SEU PRÓXIMO JOGO COMEÇA AQUI</p>
          <h1>
            O espaço certo.
            <br />A turma reunida.
            <br />
            <em>O jogo marcado.</em>
          </h1>
          <p>
            Mais praticidade para reservar.
            <br />
            Mais tempo para o que você gosta.
          </p>
        </div>
        <span>
          QuadraFácil · Conectando pessoas ao esporte <ArrowUpRight size={18} />
        </span>
      </section>
      <main className="auth-form-wrap">
        <div className="auth-form">
          <p className="eyebrow">BEM-VINDO DE VOLTA</p>
          <h1>Vamos para o jogo?</h1>
          <p>Entre na sua conta para organizar sua próxima partida.</p>
          {error && (
            <div className="alert error" role="alert">
              {error}
            </div>
          )}
          <form onSubmit={submit}>
            <label htmlFor="username">Nome de usuário</label>
            <input
              id="username"
              name="username"
              autoComplete="username"
              autoFocus
              required
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              placeholder="Seu nome de usuário"
            />
            <label htmlFor="senha">Senha</label>
            <input
              id="senha"
              type="password"
              name="senha"
              autoComplete="current-password"
              required
              value={senha}
              onChange={(e) => setSenha(e.target.value)}
              placeholder="Sua senha"
            />
            <button className="button primary" disabled={busy}>
              {busy ? "Entrando…" : "Entrar na minha conta"}
              <ArrowRight size={18} />
            </button>
          </form>
          <p className="auth-switch">
            Ainda não tem conta? <Link to="/cadastro">Cadastre-se</Link>
          </p>
          <div className="demo-box">
            <strong>Conheça o ambiente de demonstração</strong>
            <span>
              Administrador: <b>admin</b> / <b>admin123</b>
            </span>
            <span>
              Jogador: <b>joao</b> / <b>senha123</b>
            </span>
          </div>
        </div>
      </main>
    </div>
  );
}
