import client from "./client";

export function rechercherUtilisateurs(q) {
  if (!q || q.trim().length < 2) return Promise.resolve([]);
  return client.get("/utilisateurs", { params: { q } }).then((r) => r.data);
}
