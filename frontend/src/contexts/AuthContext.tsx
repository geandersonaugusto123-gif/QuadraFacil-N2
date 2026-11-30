import {
  createContext,
  useContext,
  useState,
  useEffect,
  type ReactNode,
} from "react";
import { api } from "../services/api";
import type { User } from "../types";
type Auth = {
  user: User | null;
  loading: boolean;
  admin: boolean;
  login: (username: string, senha: string) => Promise<void>;
  logout: () => void;
  refresh: () => Promise<void>;
};
const Context = createContext<Auth | null>(null);
export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(null),
    [loading, setLoading] = useState(true);
  const logout = () => {
    sessionStorage.removeItem("qf-token");
    setUser(null);
  };
  const refresh = async () => {
    if (sessionStorage.getItem("qf-token")) {
      const { data } = await api.get<User>("/auth/me");
      setUser(data);
    }
  };
  useEffect(() => {
    refresh()
      .catch(logout)
      .finally(() => setLoading(false));
    window.addEventListener("qf-session-expired", logout);
    return () => window.removeEventListener("qf-session-expired", logout);
  }, []);
  const login = async (username: string, senha: string) => {
    const { data } = await api.post("/auth/login", { username, senha });
    sessionStorage.setItem("qf-token", data.token);
    setUser(data.usuario);
  };
  return (
    <Context.Provider
      value={{
        user,
        loading,
        admin: !!user?.permissoes.some((p) => p.nome === "ADMIN"),
        login,
        logout,
        refresh,
      }}
    >
      {children}
    </Context.Provider>
  );
}
export function useAuth() {
  const value = useContext(Context);
  if (!value) throw Error("AuthProvider ausente");
  return value;
}
