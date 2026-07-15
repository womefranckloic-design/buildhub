import client from "./client";

export function listerDocuments(projetId) {
  return client.get("/documents", { params: { projetId } }).then((r) => r.data);
}

export function obtenirDocument(id) {
  return client.get(`/documents/${id}`).then((r) => r.data);
}

export function creerDocument(payload) {
  return client.post("/documents", payload).then((r) => r.data);
}

export function historiqueVersions(documentId) {
  return client.get(`/documents/${documentId}/versions`).then((r) => r.data);
}

export function deposerVersion(documentId, fichier, commentaire, onProgress) {
  const formData = new FormData();
  formData.append("fichier", fichier);
  if (commentaire) formData.append("commentaire", commentaire);
  return client
    .post(`/documents/${documentId}/versions`, formData, {
      headers: { "Content-Type": "multipart/form-data" },
      onUploadProgress: onProgress,
    })
    .then((r) => r.data);
}
