import { useState, useEffect, type FormEvent } from "react";
import { Save, Upload, X } from "./Icons";
import type { Field, FormValues } from "../types";
type Props = {
  fields: Field[];
  initial: FormValues;
  busy: boolean;
  errors: Record<string, string>;
  onSubmit: (values: FormValues, file: File | null) => Promise<void>;
  onCancel: () => void;
  upload?: boolean;
};
export function ControlledForm({
  fields,
  initial,
  busy,
  errors,
  onSubmit,
  onCancel,
  upload,
}: Props) {
  const [values, setValues] = useState<FormValues>(initial),
    [file, setFile] = useState<File | null>(null),
    [preview, setPreview] = useState(""),
    [fileError, setFileError] = useState("");
  useEffect(() => {
    setValues(initial);
    setFile(null);
    setFileError("");
  }, [initial]);
  useEffect(() => {
    if (!file) {
      setPreview("");
      return;
    }
    const url = URL.createObjectURL(file);
    setPreview(url);
    return () => URL.revokeObjectURL(url);
  }, [file]);
  const submit = (event: FormEvent) => {
    event.preventDefault();
    if (!fileError) void onSubmit(values, file);
  };
  return (
    <form onSubmit={submit} className="controlled-form">
      <div className="form-fields">
        {fields.map((field) => {
          const id = "field-" + field.name;
          const common = {
            id,
            name: field.name,
            required: field.required,
            disabled: busy,
            "aria-invalid": !!errors[field.name],
            "aria-describedby": errors[field.name] ? id + "-error" : undefined,
          };
          return (
            <div
              className={
                "form-field " + (field.type === "textarea" ? "wide" : "")
              }
              key={field.name}
            >
              <label htmlFor={id}>
                {field.label}
                {field.required && <span> *</span>}
              </label>
              {field.type === "checkbox" ? (
                <label className="checkbox-label">
                  <input
                    {...common}
                    type="checkbox"
                    required={false}
                    checked={!!values[field.name]}
                    onChange={(e) =>
                      setValues({ ...values, [field.name]: e.target.checked })
                    }
                  />
                  Disponível para contratação
                </label>
              ) : field.type === "select" || field.type === "multiselect" ? (
                <select
                  {...common}
                  multiple={field.type === "multiselect"}
                  value={
                    values[field.name] ??
                    (field.type === "multiselect" ? [] : "")
                  }
                  onChange={(e) =>
                    setValues({
                      ...values,
                      [field.name]:
                        field.type === "multiselect"
                          ? Array.from(e.target.selectedOptions).map((o) =>
                              Number(o.value),
                            )
                          : e.target.value,
                    })
                  }
                >
                  {field.type !== "multiselect" && (
                    <option value="">Selecione…</option>
                  )}
                  {field.options?.map((o) => (
                    <option key={o.value} value={o.value}>
                      {o.label}
                    </option>
                  ))}
                </select>
              ) : field.type === "textarea" ? (
                <textarea
                  {...common}
                  rows={3}
                  maxLength={field.maxLength || 1000}
                  value={values[field.name] ?? ""}
                  onChange={(e) =>
                    setValues({ ...values, [field.name]: e.target.value })
                  }
                />
              ) : (
                <input
                  {...common}
                  type={field.type || "text"}
                  min={field.min}
                  max={field.max}
                  step={field.step}
                  maxLength={field.maxLength}
                  autoComplete={
                    field.type === "password" ? "new-password" : undefined
                  }
                  value={values[field.name] ?? ""}
                  onChange={(e) =>
                    setValues({ ...values, [field.name]: e.target.value })
                  }
                />
              )}{" "}
              {field.hint && <small>{field.hint}</small>}
              {errors[field.name] && (
                <small className="field-error" id={id + "-error"}>
                  {errors[field.name]}
                </small>
              )}
            </div>
          );
        })}
        {upload && (
          <div className="form-field wide">
            <label htmlFor="court-image">
              <Upload size={15} /> Foto da quadra (opcional)
            </label>
            <input
              id="court-image"
              type="file"
              accept="image/png,image/jpeg"
              disabled={busy}
              onChange={(e) => {
                const chosen = e.target.files?.[0] || null;
                const invalid =
                  chosen &&
                  (chosen.size > 2 * 1024 * 1024 ||
                    !["image/png", "image/jpeg"].includes(chosen.type));
                setFileError(
                  invalid ? "Escolha uma imagem PNG ou JPEG de até 2 MB." : "",
                );
                setFile(invalid ? null : chosen);
              }}
            />
            <small>PNG ou JPEG, até 2 MB. A foto será enviada ao salvar.</small>
            {fileError && <small className="field-error">{fileError}</small>}
            {preview && (
              <img
                className="upload-preview"
                src={preview}
                alt="Prévia da foto selecionada"
              />
            )}
          </div>
        )}
      </div>
      <div className="form-actions">
        <button
          className="button secondary"
          type="button"
          disabled={busy}
          onClick={onCancel}
        >
          <X size={16} /> Cancelar
        </button>
        <button
          className="button primary"
          type="submit"
          disabled={busy || !!fileError}
        >
          <Save size={16} />
          {busy ? "Salvando…" : "Salvar registro"}
        </button>
      </div>
    </form>
  );
}
