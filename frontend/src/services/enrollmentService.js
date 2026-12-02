import { request } from "./httpClient";

export function enroll(curriculumId, disciplineId, type) {
  return request("/api/enrollments", { method: "POST", body: { curriculumId, disciplineId, type } });
}

export function listMyEnrollments(curriculumId) {
  const query = curriculumId ? `?curriculumId=${encodeURIComponent(curriculumId)}` : "";
  return request(`/api/enrollments/me${query}`);
}

export function cancelEnrollment(id) {
  return request(`/api/enrollments/${id}/cancel`, { method: "PATCH" });
}
