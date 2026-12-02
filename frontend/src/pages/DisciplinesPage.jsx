import { useEffect, useState } from "react";
import Alert from "../components/Alert/Alert";
import Button from "../components/Button/Button";
import DisciplineForm from "../components/DisciplineForm/DisciplineForm";
import Field from "../components/Field/Field";
import { listCourses } from "../services/courseService";
import {
  createDiscipline,
  deleteDiscipline,
  listDisciplines,
  updateDiscipline,
} from "../services/disciplineService";
import styles from "./DisciplinesPage.module.css";

const FIX_FIELDS_MESSAGE = "Confira os campos destacados.";

function DisciplinesPage() {
  const [disciplines, setDisciplines] = useState([]);
  const [courses, setCourses] = useState([]);
  const [courseFilter, setCourseFilter] = useState("");
  const [loading, setLoading] = useState(true);
  const [editingDiscipline, setEditingDiscipline] = useState(null);
  const [fieldErrors, setFieldErrors] = useState({});
  const [submitting, setSubmitting] = useState(false);
  const [message, setMessage] = useState(null);

  useEffect(() => {
    listCourses()
      .then(setCourses)
      .catch((error) => setMessage({ type: "error", text: error.message }));
  }, []);

  useEffect(() => {
    listDisciplines(courseFilter)
      .then(setDisciplines)
      .catch((error) => setMessage({ type: "error", text: error.message }))
      .finally(() => setLoading(false));
  }, [courseFilter]);

  async function refreshDisciplines() {
    setDisciplines(await listDisciplines(courseFilter));
  }

  async function handleSubmit(values) {
    setSubmitting(true);
    setFieldErrors({});
    setMessage(null);
    try {
      if (editingDiscipline) {
        await updateDiscipline(editingDiscipline.id, values);
      } else {
        await createDiscipline(values);
      }
      await refreshDisciplines();
      setEditingDiscipline(null);
      setMessage({ type: "success", text: editingDiscipline ? "Disciplina atualizada." : "Disciplina cadastrada." });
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

  function handleEdit(discipline) {
    setEditingDiscipline(discipline);
    setFieldErrors({});
    setMessage(null);
  }

  function handleCancel() {
    setEditingDiscipline(null);
    setFieldErrors({});
  }

  async function handleDelete(discipline) {
    if (!window.confirm(`Excluir a disciplina "${discipline.code} - ${discipline.name}"?`)) {
      return;
    }
    setMessage(null);
    try {
      await deleteDiscipline(discipline.id);
      if (editingDiscipline?.id === discipline.id) {
        handleCancel();
      }
      await refreshDisciplines();
      setMessage({ type: "success", text: "Disciplina excluída." });
    } catch (error) {
      setMessage({ type: "error", text: error.message });
    }
  }

  return (
    <section className={styles.page}>
      <h1>Disciplinas</h1>
      {message && <Alert type={message.type}>{message.text}</Alert>}
      <DisciplineForm
        key={editingDiscipline?.id ?? "new"}
        discipline={editingDiscipline}
        courses={courses}
        fieldErrors={fieldErrors}
        submitting={submitting}
        onSubmit={handleSubmit}
        onCancel={handleCancel}
      />
      <div className={styles.filter}>
        <Field id="course-filter" label="Filtrar por curso">
          <select id="course-filter" value={courseFilter} onChange={(event) => setCourseFilter(event.target.value)}>
            <option value="">Todos os cursos</option>
            {courses.map((course) => (
              <option key={course.id} value={course.id}>
                {course.name}
              </option>
            ))}
          </select>
        </Field>
      </div>
      {loading && <p>Carregando disciplinas...</p>}
      {!loading && disciplines.length === 0 && <p className={styles.empty}>Nenhuma disciplina encontrada.</p>}
      {disciplines.length > 0 && (
        <div className={styles.tableWrapper}>
          <table>
            <thead>
              <tr>
                <th scope="col">Código</th>
                <th scope="col">Nome</th>
                <th scope="col">Créditos</th>
                <th scope="col">Curso</th>
                <th scope="col">Ações</th>
              </tr>
            </thead>
            <tbody>
              {disciplines.map((discipline) => (
                <tr key={discipline.id}>
                  <td>{discipline.code}</td>
                  <td>{discipline.name}</td>
                  <td>{discipline.credits}</td>
                  <td>{discipline.courseName}</td>
                  <td>
                    <div className={styles.rowActions}>
                      <Button variant="secondary" onClick={() => handleEdit(discipline)}>
                        Editar
                      </Button>
                      <Button variant="danger" onClick={() => handleDelete(discipline)}>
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

export default DisciplinesPage;
