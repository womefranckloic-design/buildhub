import client from "./client";

export function listerAnomalies(projetId) {
  return client.get("/anomalies", { params: { projetId } }).then((r) => r.data);
}

export function obtenirAnomalie(id) {
  return client.get(`/anomalies/${id}`).then((r) => r.data);
}

export function mesAnomaliesAssignees() {
  return client.get("/anomalies/assignees-a-moi").then((r) => r.data);
}

export function signalerAnomalie(payload) {
  return client.post("/anomalies", payload).then((r) => r.data);
}

export function assignerAnomalie(id, assigneAId) {
  return client.patch(`/anomalies/${id}/assigner`, { assigneAId }).then((r) => r.data);
}

export function demarrerAnomalie(id) {
  return client.patch(`/anomalies/${id}/demarrer`).then((r) => r.data);
}

export function cloturerAnomalie(id) {
  return client.patch(`/anomalies/${id}/cloturer`).then((r) => r.data);
}
