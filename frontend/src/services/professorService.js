import { request } from "./httpClient";

export function listProfessors() {
  return request("/api/professors");
}

export function createProfessor(professor) {
  return request("/api/professors", { method: "POST", body: professor });
}

export function updateProfessor(id, professor) {
  return request(`/api/professors/${id}`, { method: "PUT", body: professor });
}

export function deleteProfessor(id) {
  return request(`/api/professors/${id}`, { method: "DELETE" });
}

export function listMyOfferings() {
  return request("/api/professors/me/offerings");
}
