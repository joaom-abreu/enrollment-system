import { request } from "./httpClient";

export function listBillingNotifications() {
  return request("/api/billing-notifications");
}
