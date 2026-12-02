import { useEffect, useState } from "react";
import Alert from "../components/Alert/Alert";
import Button from "../components/Button/Button";
import CourseForm from "../components/CourseForm/CourseForm";
import { createCourse, deleteCourse, listCourses, updateCourse } from "../services/courseService";
import styles from "./CoursesPage.module.css";

const FIX_FIELDS_MESSAGE = "Confira os campos destacados.";

function CoursesPage() {
  const [courses, setCourses] = useState([]);
  const [loading, setLoading] = useState(true);
  const [editingCourse, setEditingCourse] = useState(null);
  const [fieldErrors, setFieldErrors] = useState({});
  const [submitting, setSubmitting] = useState(false);
  const [message, setMessage] = useState(null);

  useEffect(() => {
    listCourses()
      .then(setCourses)
      .catch((error) => setMessage({ type: "error", text: error.message }))
      .finally(() => setLoading(false));
  }, []);

  async function refreshCourses() {
    setCourses(await listCourses());
  }

  async function handleSubmit(values) {
    setSubmitting(true);
    setFieldErrors({});
    setMessage(null);
    try {
      if (editingCourse) {
        await updateCourse(editingCourse.id, values);
      } else {
        await createCourse(values);
      }
      await refreshCourses();
      setEditingCourse(null);
      setMessage({ type: "success", text: editingCourse ? "Curso atualizado." : "Curso cadastrado." });
      return true;
    } catch (error) {
      const errors = error.fieldErrors ?? {};
      setFieldErrors(errors);
      setMessage({ type: "error", text: Object.keys(errors).length ? FIX_FIELDS_MESSAGE : error.message });
      return false;
    } finally {
      setSubmitting(false);
    }
  }

  function handleEdit(course) {
    setEditingCourse(course);
    setFieldErrors({});
    setMessage(null);
  }

  function handleCancel() {
    setEditingCourse(null);
    setFieldErrors({});
  }

  async function handleDelete(course) {
    if (!window.confirm(`Excluir o curso "${course.name}"?`)) {
      return;
    }
    setMessage(null);
    try {
      await deleteCourse(course.id);
      if (editingCourse?.id === course.id) {
        handleCancel();
      }
      await refreshCourses();
      setMessage({ type: "success", text: "Curso excluído." });
    } catch (error) {
      setMessage({ type: "error", text: error.message });
    }
  }

  return (
    <section className={styles.page}>
      <h1>Cursos</h1>
      {message && <Alert type={message.type}>{message.text}</Alert>}
      <CourseForm
        key={editingCourse?.id ?? "new"}
        course={editingCourse}
        fieldErrors={fieldErrors}
        submitting={submitting}
        onSubmit={handleSubmit}
        onCancel={handleCancel}
      />
      {loading && <p>Carregando cursos...</p>}
      {!loading && courses.length === 0 && <p className={styles.empty}>Nenhum curso cadastrado.</p>}
      {courses.length > 0 && (
        <div className={styles.tableWrapper}>
          <table>
            <thead>
              <tr>
                <th scope="col">Nome</th>
                <th scope="col">Créditos</th>
                <th scope="col">Disciplinas</th>
                <th scope="col">Ações</th>
              </tr>
            </thead>
            <tbody>
              {courses.map((course) => (
                <tr key={course.id}>
                  <td>{course.name}</td>
                  <td>{course.credits}</td>
                  <td>{course.disciplineCount}</td>
                  <td>
                    <div className={styles.rowActions}>
                      <Button variant="secondary" onClick={() => handleEdit(course)}>
                        Editar
                      </Button>
                      <Button variant="danger" onClick={() => handleDelete(course)}>
                        Excluir
                      </Button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  );
}

export default CoursesPage;
