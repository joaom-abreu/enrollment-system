import { request } from "./httpClient";

export function listCourses() {
  return request("/api/courses");
}

export function createCourse(course) {
  return request("/api/courses", { method: "POST", body: course });
}

export function updateCourse(id, course) {
  return request(`/api/courses/${id}`, { method: "PUT", body: course });
}

export function deleteCourse(id) {
  return request(`/api/courses/${id}`, { method: "DELETE" });
}
