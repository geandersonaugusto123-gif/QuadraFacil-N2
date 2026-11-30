export function Badge({ value }: { value: string | boolean }) {
  const text =
    typeof value === "boolean" ? (value ? "ATIVO" : "INATIVO") : value;
  const good = ["ATIVO", "ATIVA", "DISPONIVEL", "CONFIRMADO"].includes(text);
  const bad = ["CANCELADA", "CANCELADO", "INDISPONIVEL", "INATIVO"].includes(
    text,
  );
  return (
    <span className={"badge " + (good ? "good" : bad ? "muted" : "warning")}>
      {text.replaceAll("_", " ")}
    </span>
  );
}
