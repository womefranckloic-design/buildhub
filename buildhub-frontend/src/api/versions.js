import client from "./client";

export function obtenirVersion(id) {
  return client.get(`/versions/${id}`).then((r) => r.data);
}

export function comparerVersions(versionBaseId, versionProposeeId) {
  return client
    .get("/versions/comparer", { params: { versionBaseId, versionProposeeId } })
    .then((r) => r.data);
}

/**
 * Recupere le fichier d'une version sous forme d'URL objet (blob) exploitable
 * dans un <iframe> ou react-pdf, en respectant l'authentification JWT
 * (l'endpoint n'est pas public, un simple <img src> ne suffirait pas).
 */
export async function obtenirUrlFichier(versionId) {
  const response = await client.get(`/versions/${versionId}/fichier`, { responseType: "blob" });
  return window.URL.createObjectURL(response.data);
}
