import { useEffect, useState } from "react";
import Alert from "../components/Alert/Alert";
import Button from "../components/Button/Button";
import Field from "../components/Field/Field";
import StudentForm from "../components/StudentForm/StudentForm";
import { listCourses } from "../services/courseService";
import { createStudent, deleteStudent, listStudents, updateStudent } from "../services/studentService";
import styles from "./StudentsPage.module.css";

const FIX_FIELDS_MESSAGE = "Confira os campos destacados.";

function StudentsPage() {
  const [students, setStudents] = useState([]);
  const [courses, setCourses] = useState([]);
  const [searchText, setSearchText] = useState("");
  const [search, setSearch] = useState("");
  const [loading, setLoading] = useState(true);
  const [editingStudent, setEditingStudent] = useState(null);
  const [fieldErrors, setFieldErrors] = useState({});
  const [submitting, setSubmitting] = useState(false);
  const [message, setMessage] = useState(null);

  useEffect(() => {
    listCourses()
      .then(setCourses)
      .catch((error) => setMessage({ type: "error", text: error.message }));
  }, []);

  useEffect(() => {
    listStudents(search)
      .then(setStudents)
      .catch((error) => setMessage({ type: "error", text: error.message }))
      .finally(() => setLoading(false));
  }, [search]);

  async function refreshStudents() {
    setStudents(await listStudents(search));
  }

  function handleSearch(event) {
    event.preventDefault();
    setSearch(searchText.trim());
  }

  function handleClearSearch() {
    setSearchText("");
    setSearch("");
  }

  async function handleSubmit(values) {
    setSubmitting(true);
    setFieldErrors({});
    setMessage(null);
    try {
      if (editingStudent) {
        await updateStudent(editingStudent.id, values);
      } else {
        await createStudent(values);
      }
      await refreshStudents();
      setEditingStudent(null);
      setMessage({ type: "success", text: editingStudent ? "Aluno atualizado." : "Aluno cadastrado." });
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

  function handleEdit(student) {
    setEditingStudent(student);
    setFieldErrors({});
    setMessage(null);
  }

  function handleCancel() {
    setEditingStudent(null);
    setFieldErrors({});
  }

  async function handleDelete(student) {
    if (!window.confirm(`Excluir o aluno "${student.name}"?`)) {
      return;
    }
    setMessage(null);
    try {
      await deleteStudent(student.id);
      if (editingStudent?.id === student.id) {
        handleCancel();
      }
      await refreshStudents();
      setMessage({ type: "success", text: "Aluno excluído." });
    } catch (error) {
      setMessage({ type: "error", text: error.message });
    }
  }

  return (
    <section className={styles.page}>
      <h1>Alunos</h1>
      {message && <Alert type={message.type}>{message.text}</Alert>}
      <StudentForm
        key={editingStudent?.id ?? "new"}
        student={editingStudent}
        courses={courses}
        fieldErrors={fieldErrors}
        submitting={submitting}
        onSubmit={handleSubmit}
        onCancel={handleCancel}
      />
      <form className={styles.search} onSubmit={handleSearch} role="search">
        <Field id="student-search" label="Buscar por nome ou número de matrícula">
          <input id="student-search" value={searchText} onChange={(event) => setSearchText(event.target.value)} />
        </Field>
        <div className={styles.searchActions}>
          <Button type="submit" variant="secondary">
            Buscar
          </Button>
          {search && (
            <Button variant="secondary" onClick={handleClearSearch}>
              Limpar
            </Button>
          )}
        </div>
      </form>
      {loading && <p>Carregando alunos...</p>}
      {!loading && students.length === 0 && <p className={styles.empty}>Nenhum aluno encontrado.</p>}
      {students.length > 0 && (
        <div className={styles.tableWrapper}>
          <table>
            <thead>
              <tr>
                <th scope="col">Nome</th>
                <th scope="col">Matrícula</th>
                <th scope="col">Curso</th>
                <th scope="col">Usuário</th>
                <th scope="col">Ações</th>
              </tr>
            </thead>
            <tbody>
              {students.map((student) => (
                <tr key={student.id}>
                  <td>{student.name}</td>
                  <td>{student.registrationNumber}</td>
                  <td>{student.courseName}</td>
                  <td>{student.username}</td>
                  <td>
                    <div className={styles.rowActions}>
                      <Button variant="secondary" onClick={() => handleEdit(student)}>
                        Editar
                      </Button>
                      <Button variant="danger" onClick={() => handleDelete(student)}>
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

export default StudentsPage;
