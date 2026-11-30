import { useEffect, useState, useMemo, useCallback } from "react";
import { Plus, Search, RefreshCw, X, AlertCircle, CheckCircle2 } from "./Icons";
import { api, apiError } from "../services/api";
import { useAuth } from "../contexts/AuthContext";
import type { Column, DataRow, Field, FormValues } from "../types";
import { RecordList } from "./RecordList";
import { ControlledForm } from "./ControlledForm";
type Props = {
  title: string;
  eyebrow: string;
  description: string;
  resource: string;
  columns: Column[];
  fields: Field[];
  defaults: FormValues;
  toForm?: (row: DataRow) => FormValues;
  toPayload?: (data: FormValues) => FormValues;
  readOnly?: boolean;
  upload?: boolean;
  extra?: React.ReactNode;
};
export function CrudPage({
  title,
  eyebrow,
  description,
  resource,
  columns,
  fields,
  defaults,
  toForm,
  toPayload,
  readOnly = false,
  upload = false,
  extra,
}: Props) {
  const { refresh, user } = useAuth();
  const [rows, setRows] = useState<DataRow[]>([]),
    [loading, setLoading] = useState(true),
    [error, setError] = useState(""),
    [notice, setNotice] = useState(""),
    [search, setSearch] = useState(""),
    [open, setOpen] = useState(false),
    [editing, setEditing] = useState<DataRow | null>(null),
    [busy, setBusy] = useState(false),
    [errors, setErrors] = useState<Record<string, string>>({}),
    [deleting, setDeleting] = useState<DataRow | null>(null);
  const load = useCallback(async () => {
    setLoading(true);
    try {
      const { data } = await api.get<DataRow[]>("/" + resource);
      setRows(data);
    } catch (e) {
      setError(apiError(e).message);
    } finally {
      setLoading(false);
    }
  }, [resource]);
  useEffect(() => {
    void load();
  }, [load]);
  useEffect(() => {
    if (open || deleting) {
      const listener = (e: KeyboardEvent) => {
        if (e.key === "Escape" && !busy) {
          setOpen(false);
          setDeleting(null);
        }
      };
      document.addEventListener("keydown", listener);
      return () => document.removeEventListener("keydown", listener);
    }
  }, [open, deleting, busy]);
  const initial = useMemo(
    () =>
      editing ? (toForm ? toForm(editing) : { ...editing }) : { ...defaults },
    [editing, open],
  );
  const visible = rows.filter((row) =>
    JSON.stringify(row)
      .toLocaleLowerCase("pt-BR")
      .includes(search.toLocaleLowerCase("pt-BR")),
  );
  const edit = (row: DataRow | null) => {
    setEditing(row);
    setErrors({});
    setError("");
    setNotice("");
    setOpen(true);
  };
  const save = async (values: FormValues, file: File | null) => {
    setBusy(true);
    setError("");
    setErrors({});
    try {
      const payload = toPayload ? toPayload(values) : values;
      const response = editing
        ? await api.put("/" + resource + "/" + editing.id, payload)
        : await api.post("/" + resource, payload);
      const saved = response.data;
      if (upload && file) {
        try {
          const form = new FormData();
          form.append("arquivo", file);
          await api.post("/quadras/" + saved.id + "/imagem", form);
        } catch (e) {
          setEditing(saved);
          await load();
          setError(
            "A quadra foi salva, mas a foto não foi enviada. Selecione a foto novamente e salve. " +
              apiError(e).message,
          );
          return;
        }
      }
      if (resource === "usuarios" && saved.id === user?.id) await refresh();
      setOpen(false);
      setNotice("Registro salvo com sucesso.");
      await load();
    } catch (e) {
      const info = apiError(e);
      setError(info.message);
      setErrors(info.errors);
    } finally {
      setBusy(false);
    }
  };
  const remove = async () => {
    if (!deleting) return;
    setBusy(true);
    setError("");
    try {
      await api.delete("/" + resource + "/" + deleting.id);
      setDeleting(null);
      setNotice("Registro excluído com sucesso.");
      await load();
    } catch (e) {
      setError(apiError(e).message);
      setDeleting(null);
    } finally {
      setBusy(false);
    }
  };
  return (
    <>
      <div className="page-heading">
        <div>
          <p className="eyebrow">{eyebrow}</p>
          <h1>{title}</h1>
          <p>{description}</p>
        </div>
        {!readOnly && (
          <button className="button primary" onClick={() => edit(null)}>
            <Plus size={18} /> Novo registro
          </button>
        )}
      </div>
      {notice && (
        <div className="alert success" role="status">
          <CheckCircle2 size={18} />
          {notice}
        </div>
      )}
      {error && !open && (
        <div className="alert error" role="alert">
          <AlertCircle size={18} />
          {error}
        </div>
      )}
      {extra}
      <section className="panel list-panel">
        <div className="list-toolbar">
          <div>
            <h2>
              Todos os registros <span className="count">{rows.length}</span>
            </h2>
            <p>
              {readOnly
                ? "Consulte as informações disponíveis."
                : "Acompanhe e gerencie os dados em um só lugar."}
            </p>
          </div>
          <div className="toolbar-actions">
            <label className="search-box">
              <Search size={17} />
              <input
                aria-label="Buscar registros"
                placeholder="Buscar registros…"
                value={search}
                onChange={(e) => setSearch(e.target.value)}
              />
            </label>
            <button
              className="icon-button bordered"
              aria-label="Atualizar lista"
              onClick={() => {
                setError("");
                void load();
              }}
              disabled={loading}
            >
              <RefreshCw size={17} />
            </button>
          </div>
        </div>
        <RecordList
          rows={visible}
          columns={columns}
          loading={loading}
          onEdit={readOnly ? undefined : edit}
          onDelete={readOnly ? undefined : setDeleting}
        />
      </section>
      {open && (
        <div className="modal-backdrop">
          <section
            className="modal"
            role="dialog"
            aria-modal="true"
            aria-labelledby="form-title"
          >
            <div className="modal-heading">
              <div>
                <p className="eyebrow">{title}</p>
                <h2 id="form-title">
                  {editing ? "Editar registro" : "Novo registro"}
                </h2>
              </div>
              <button
                autoFocus
                className="icon-button"
                onClick={() => setOpen(false)}
                disabled={busy}
                aria-label="Fechar formulário"
              >
                <X />
              </button>
            </div>
            {error && (
              <div className="alert error" role="alert">
                {error}
              </div>
            )}
            <ControlledForm
              fields={fields}
              initial={initial}
              busy={busy}
              errors={errors}
              onSubmit={save}
              onCancel={() => setOpen(false)}
              upload={upload}
            />
          </section>
        </div>
      )}
      {deleting && (
        <div className="modal-backdrop">
          <section
            className="modal compact"
            role="alertdialog"
            aria-modal="true"
            aria-labelledby="delete-title"
          >
            <h2 id="delete-title">Excluir este registro?</h2>
            <p>
              O registro{" "}
              {deleting.nome ? "“" + deleting.nome + "”" : "#" + deleting.id}{" "}
              será removido. Dados vinculados podem impedir a exclusão.
            </p>
            <div className="form-actions">
              <button
                autoFocus
                className="button secondary"
                disabled={busy}
                onClick={() => setDeleting(null)}
              >
                Manter registro
              </button>
              <button
                className="button destructive"
                disabled={busy}
                onClick={() => void remove()}
              >
                {busy ? "Excluindo…" : "Confirmar exclusão"}
              </button>
            </div>
          </section>
        </div>
      )}
    </>
  );
}
