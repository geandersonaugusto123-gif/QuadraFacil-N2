import { Inbox } from "./Icons";
import { RecordItem } from "./RecordItem";
import type { DataRow, Column } from "../types";
type Props = {
  rows: DataRow[];
  columns: Column[];
  loading: boolean;
  onEdit?: (row: DataRow) => void;
  onDelete?: (row: DataRow) => void;
};
export function RecordList({
  rows,
  columns,
  loading,
  onEdit,
  onDelete,
}: Props) {
  if (loading)
    return (
      <div className="empty-state" role="status">
        Carregando registros…
      </div>
    );
  if (!rows.length)
    return (
      <div className="empty-state">
        <Inbox size={36} />
        <h3>Nenhum registro por aqui</h3>
        <p>Cadastre um novo item ou ajuste sua busca.</p>
      </div>
    );
  return (
    <div className="table-scroll">
      <table>
        <thead>
          <tr>
            {columns.map((c) => (
              <th key={c.label} scope="col">
                {c.label}
              </th>
            ))}
            {(onEdit || onDelete) && <th scope="col">Ações</th>}
          </tr>
        </thead>
        <tbody>
          {rows.map((row) => (
            <RecordItem
              key={row.id}
              row={row}
              columns={columns}
              onEdit={onEdit}
              onDelete={onDelete}
            />
          ))}
        </tbody>
      </table>
    </div>
  );
}
