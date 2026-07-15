import client from "./client";

export function listerCommentaires(revisionId) {
  return client.get("/commentaires", { params: { revisionId } }).then((r) => r.data);
}

export function ajouterCommentaire(payload) {
  return client.post("/commentaires", payload).then((r) => r.data);
}
