import { request } from "./httpClient";

export function listStudents(search) {
  const query = search ? `?search=${encodeURIComponent(search)}` : "";
  return request(`/api/students${query}`);
}

export function createStudent(student) {
  return request("/api/students", { method: "POST", body: student });
}

export function updateStudent(id, student) {
  return request(`/api/students/${id}`, { method: "PUT", body: student });
}

export function deleteStudent(id) {
  return request(`/api/students/${id}`, { method: "DELETE" });
}
