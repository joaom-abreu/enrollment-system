import { request } from "./httpClient";

export function listDisciplines(courseId) {
  const query = courseId ? `?courseId=${encodeURIComponent(courseId)}` : "";
  return request(`/api/disciplines${query}`);
}

export function createDiscipline(discipline) {
  return request("/api/disciplines", { method: "POST", body: discipline });
}

export function updateDiscipline(id, discipline) {
  return request(`/api/disciplines/${id}`, { method: "PUT", body: discipline });
}

export function deleteDiscipline(id) {
  return request(`/api/disciplines/${id}`, { method: "DELETE" });
}
