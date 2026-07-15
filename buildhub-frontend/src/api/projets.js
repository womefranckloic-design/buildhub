import client from "./client";

export function listerMesProjets() {
  return client.get("/projets").then((r) => r.data);
}

export function obtenirProjet(id) {
  return client.get(`/projets/${id}`).then((r) => r.data);
}

export function creerProjet(payload) {
  return client.post("/projets", payload).then((r) => r.data);
}

export function mettreAJourProjet(id, payload) {
  return client.put(`/projets/${id}`, payload).then((r) => r.data);
}

export function archiverProjet(id) {
  return client.patch(`/projets/${id}/archiver`).then((r) => r.data);
}

export function listerMembres(projetId) {
  return client.get(`/projets/${projetId}/membres`).then((r) => r.data);
}

export function ajouterMembre(projetId, payload) {
  return client.post(`/projets/${projetId}/membres`, payload).then((r) => r.data);
}

export async function telechargerRapport(projetId, nomProjet) {
  const response = await client.get(`/projets/${projetId}/rapport`, { responseType: "blob" });
  const url = window.URL.createObjectURL(new Blob([response.data], { type: "application/pdf" }));
  const a = document.createElement("a");
  a.href = url;
  a.download = `rapport-${(nomProjet || "projet").toLowerCase().replace(/\s+/g, "-")}.pdf`;
  document.body.appendChild(a);
  a.click();
  a.remove();
  window.URL.revokeObjectURL(url);
}
