import client from "./client";

export function listerTaches(projetId) {
  return client.get("/taches", { params: { projetId } }).then((r) => r.data);
}

export function mesTaches() {
  return client.get("/taches/mes-taches").then((r) => r.data);
}

export function creerTache(payload) {
  return client.post("/taches", payload).then((r) => r.data);
}

export function changerStatutTache(id, statut) {
  return client.patch(`/taches/${id}/statut`, { statut }).then((r) => r.data);
}
