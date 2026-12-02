import { request } from "./httpClient";

export function listCurricula() {
  return request("/api/curricula");
}

export function getCurriculum(id) {
  return request(`/api/curricula/${id}`);
}

export function createCurriculum(curriculum) {
  return request("/api/curricula", { method: "POST", body: curriculum });
}

export function updatePeriod(id, period) {
  return request(`/api/curricula/${id}/period`, { method: "PUT", body: period });
}

export function addOffering(id, offering) {
  return request(`/api/curricula/${id}/offerings`, { method: "POST", body: offering });
}

export function removeOffering(id, disciplineId) {
  return request(`/api/curricula/${id}/offerings/${disciplineId}`, { method: "DELETE" });
}

export function getCurrentCurriculum() {
  return request("/api/curricula/current");
}

export function closeEnrollmentPeriod(id) {
  return request(`/api/curricula/${id}/close`, { method: "POST" });
}

export function getRoster(curriculumId, disciplineId) {
  return request(`/api/curricula/${curriculumId}/offerings/${disciplineId}/students`);
}
