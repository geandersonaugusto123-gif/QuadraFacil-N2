import { useEffect, useState } from "react";
import { api, apiError } from "../services/api";
import type { Option, DataRow } from "../types";
export function useOptions(resource: string, enabled = true) {
  const [options, setOptions] = useState<Option[]>([]),
    [error, setError] = useState("");
  useEffect(() => {
    if (!enabled) return;
    let active = true;
    api
      .get<DataRow[]>("/" + resource)
      .then(({ data }) => {
        if (active)
          setOptions(
            data.map((r) => ({
              value: r.id,
              label: r.nome + (r.username ? " (@" + r.username + ")" : ""),
            })),
          );
      })
      .catch((e) => {
        if (active) setError(apiError(e).message);
      });
    return () => {
      active = false;
    };
  }, [resource, enabled]);
  return { options, error };
}
