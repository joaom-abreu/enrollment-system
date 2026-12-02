import { request } from "./httpClient";

export function getStatus() {
  return request("/api/status");
}
