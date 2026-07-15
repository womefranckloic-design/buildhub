import client from "./client";

export function mesNotifications() {
  return client.get("/notifications").then((r) => r.data);
}

export function marquerCommeLue(id) {
  return client.patch(`/notifications/${id}/lue`).then((r) => r.data);
}
