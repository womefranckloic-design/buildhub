import { useEffect, useRef, useState } from "react";
import { Search, X } from "lucide-react";
import * as utilisateursApi from "../../api/utilisateurs";
import { ROLE_LABELS } from "../../utils/format";
import Avatar from "./Avatar";

export default function UserSearchCombobox({ value, onChange }) {
  const [q, setQ] = useState("");
  const [resultats, setResultats] = useState([]);
  const [ouvert, setOuvert] = useState(false);
  const [chargement, setChargement] = useState(false);
  const timeoutRef = useRef(null);
  const conteneurRef = useRef(null);

  useEffect(() => {
    function handleClickOutside(e) {
      if (conteneurRef.current && !conteneurRef.current.contains(e.target)) {
        setOuvert(false);
      }
    }
    document.addEventListener("mousedown", handleClickOutside);
    return () => document.removeEventListener("mousedown", handleClickOutside);
  }, []);

  function handleQueryChange(nouvelleValeur) {
    setQ(nouvelleValeur);
    if (timeoutRef.current) clearTimeout(timeoutRef.current);
    if (nouvelleValeur.trim().length < 2) {
      setResultats([]);
      return;
    }
    setChargement(true);
    timeoutRef.current = setTimeout(async () => {
      try {
        const data = await utilisateursApi.rechercherUtilisateurs(nouvelleValeur);
        setResultats(data);
      } finally {
        setChargement(false);
      }
    }, 300);
  }

  function selectionner(utilisateur) {
    onChange(utilisateur);
    setOuvert(false);
    setQ("");
    setResultats([]);
  }

  return (
    <div ref={conteneurRef} className="relative">
      {value ? (
        <div className="flex items-center justify-between rounded-md border border-blueprint-500 bg-blueprint-100/40 px-3 py-2">
          <div className="flex items-center gap-2">
            <Avatar nom={`${value.prenom} ${value.nom}`} size="sm" />
            <div>
              <p className="text-sm font-medium text-blueprint-900">{value.prenom} {value.nom}</p>
              <p className="text-xs text-ink-500">{value.email}</p>
            </div>
          </div>
          <button type="button" onClick={() => onChange(null)} className="rounded p-1 text-ink-500 hover:bg-white">
            <X className="h-4 w-4" />
          </button>
        </div>
      ) : (
        <div className="relative">
          <Search className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-ink-500" />
          <input
            className="input pl-9"
            placeholder="Rechercher par nom, prénom ou email…"
            value={q}
            onFocus={() => setOuvert(true)}
            onChange={(e) => handleQueryChange(e.target.value)}
          />
          {ouvert && q.trim().length >= 2 && (
            <div className="absolute z-10 mt-1 w-full rounded-md border border-ink-900/10 bg-white shadow-lg">
              {chargement ? (
                <p className="px-3 py-3 text-xs text-ink-500">Recherche…</p>
              ) : resultats.length === 0 ? (
                <p className="px-3 py-3 text-xs text-ink-500">Aucun utilisateur trouvé.</p>
              ) : (
                resultats.map((u) => (
                  <button
                    type="button"
                    key={u.id}
                    onClick={() => selectionner(u)}
                    className="flex w-full items-center gap-2 px-3 py-2 text-left hover:bg-paper-100"
                  >
                    <Avatar nom={`${u.prenom} ${u.nom}`} size="sm" />
                    <div className="min-w-0 flex-1">
                      <p className="truncate text-sm font-medium text-blueprint-900">{u.prenom} {u.nom}</p>
                      <p className="truncate text-xs text-ink-500">{u.email} · {ROLE_LABELS[u.role]}</p>
                    </div>
                  </button>
                ))
              )}
            </div>
          )}
        </div>
      )}
    </div>
  );
}
