import client from "./client";

export function listerRevisions(documentId) {
  return client.get("/revisions", { params: { documentId } }).then((r) => r.data);
}

export function obtenirRevision(id) {
  return client.get(`/revisions/${id}`).then((r) => r.data);
}

export function proposerRevision(payload) {
  return client.post("/revisions", payload).then((r) => r.data);
}

export function approuverRevision(id, motif) {
  return client.patch(`/revisions/${id}/approuver`, motif ? { motif } : {}).then((r) => r.data);
}

export function rejeterRevision(id, motif) {
  return client.patch(`/revisions/${id}/rejeter`, motif ? { motif } : {}).then((r) => r.data);
}
