export type Permission = { id: number; nome: string; descricao: string };
export type User = {
  id: number;
  nome: string;
  username: string;
  email: string;
  telefone: string;
  permissoes: Permission[];
};
export type DataRow = { id: number; [key: string]: any };
export type FormValues = Record<string, any>;
export type Option = { value: string | number; label: string };
export type Field = {
  name: string;
  label: string;
  type?:
    | "text"
    | "email"
    | "password"
    | "number"
    | "date"
    | "time"
    | "textarea"
    | "select"
    | "checkbox"
    | "multiselect";
  required?: boolean;
  min?: number | string;
  max?: number;
  step?: string;
  maxLength?: number;
  options?: Option[];
  hint?: string;
};
export type Column = {
  label: string;
  render: (row: DataRow) => React.ReactNode;
};
export const money = (n: unknown) =>
  new Intl.NumberFormat("pt-BR", { style: "currency", currency: "BRL" }).format(
    Number(n) || 0,
  );
export const date = (s: string) =>
  s ? new Intl.DateTimeFormat("pt-BR").format(new Date(s + "T12:00:00")) : "—";
export const today = () =>
  new Date().toLocaleDateString("en-CA", { timeZone: "America/Sao_Paulo" });
