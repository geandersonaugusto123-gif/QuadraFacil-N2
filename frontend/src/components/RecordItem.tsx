import { Pencil, Trash2 } from "./Icons";
import type { DataRow, Column } from "../types";
export function RecordItem({
  row,
  columns,
  onEdit,
  onDelete,
}: {
  row: DataRow;
  columns: Column[];
  onEdit?: (row: DataRow) => void;
  onDelete?: (row: DataRow) => void;
}) {
  return (
    <tr>
      {columns.map((c) => (
        <td key={c.label}>{c.render(row)}</td>
      ))}
      {(onEdit || onDelete) && (
        <td>
          <div className="row-actions">
            {onEdit && (
              <button
                className="text-button"
                onClick={() => onEdit(row)}
                aria-label={"Editar " + (row.nome || "registro " + row.id)}
              >
                <Pencil size={15} /> Editar
              </button>
            )}
            {onDelete && (
              <button
                className="text-button danger"
                onClick={() => onDelete(row)}
                aria-label={"Excluir " + (row.nome || "registro " + row.id)}
              >
                <Trash2 size={15} /> Excluir
              </button>
            )}
          </div>
        </td>
      )}
    </tr>
  );
}
