import { useState } from "react";
import { api, apiError } from "../services/api";
import type { Option } from "../types";
import { today } from "../types";
export function Availability({ options }: { options: Option[] }) {
  const [quadra, setQuadra] = useState(""),
    [data, setData] = useState(today()),
    [slots, setSlots] = useState<{ inicio: string; fim: string }[] | null>(
      null,
    ),
    [error, setError] = useState(""),
    [busy, setBusy] = useState(false);
  return (
    <details className="panel availability">
      <summary>
        Consultar horários disponíveis <span>08h às 22h</span>
      </summary>
      <form
        onSubmit={async (e) => {
          e.preventDefault();
          setBusy(true);
          setError("");
          try {
            setSlots(
              (
                await api.get("/agendamentos/disponiveis", {
                  params: { quadraId: quadra, data },
                })
              ).data,
            );
          } catch (e) {
            setError(apiError(e).message);
            setSlots(null);
          } finally {
            setBusy(false);
          }
        }}
      >
        <label>
          Quadra
          <select
            aria-label="Quadra para consultar horários"
            required
            value={quadra}
            onChange={(e) => {
              setQuadra(e.target.value);
              setSlots(null);
            }}
          >
            <option value="">Selecione…</option>
            {options.map((o) => (
              <option key={o.value} value={o.value}>
                {o.label}
              </option>
            ))}
          </select>
        </label>
        <label>
          Data
          <input
            aria-label="Data para consultar horários"
            type="date"
            required
            min={today()}
            value={data}
            onChange={(e) => {
              setData(e.target.value);
              setSlots(null);
            }}
          />
        </label>
        <button className="button secondary" disabled={busy}>
          {busy ? "Consultando…" : "Consultar horários"}
        </button>
      </form>
      {error && (
        <div className="alert error" role="alert">
          {error}
        </div>
      )}
      {slots && (
        <div className="slots">
          {slots.length ? (
            slots.map((s) => (
              <span key={s.inicio}>
                {s.inicio.slice(0, 5)} – {s.fim.slice(0, 5)}
              </span>
            ))
          ) : (
            <p>Nenhum horário livre nessa data.</p>
          )}
        </div>
      )}
    </details>
  );
}
