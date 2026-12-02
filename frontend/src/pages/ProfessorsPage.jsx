import { useEffect, useState } from "react";
import Alert from "../components/Alert/Alert";
import Button from "../components/Button/Button";
import ProfessorForm from "../components/ProfessorForm/ProfessorForm";
import {
  createProfessor,
  deleteProfessor,
  listProfessors,
  updateProfessor,
} from "../services/professorService";
import styles from "./ProfessorsPage.module.css";

const FIX_FIELDS_MESSAGE = "Confira os campos destacados.";

function ProfessorsPage() {
  const [professors, setProfessors] = useState([]);
  const [loading, setLoading] = useState(true);
  const [editingProfessor, setEditingProfessor] = useState(null);
  const [fieldErrors, setFieldErrors] = useState({});
  const [submitting, setSubmitting] = useState(false);
  const [message, setMessage] = useState(null);

  useEffect(() => {
    listProfessors()
      .then(setProfessors)
      .catch((error) => setMessage({ type: "error", text: error.message }))
      .finally(() => setLoading(false));
  }, []);

  async function refreshProfessors() {
    setProfessors(await listProfessors());
  }

  async function handleSubmit(values) {
    setSubmitting(true);
    setFieldErrors({});
    setMessage(null);
    try {
      if (editingProfessor) {
        await updateProfessor(editingProfessor.id, values);
      } else {
        await createProfessor(values);
      }
      await refreshProfessors();
      setEditingProfessor(null);
      setMessage({ type: "success", text: editingProfessor ? "Professor atualizado." : "Professor cadastrado." });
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

  function handleEdit(professor) {
    setEditingProfessor(professor);
    setFieldErrors({});
    setMessage(null);
  }

  function handleCancel() {
    setEditingProfessor(null);
    setFieldErrors({});
  }

  async function handleDelete(professor) {
    if (!window.confirm(`Excluir o professor "${professor.name}"?`)) {
      return;
    }
    setMessage(null);
    try {
      await deleteProfessor(professor.id);
      if (editingProfessor?.id === professor.id) {
        handleCancel();
      }
      await refreshProfessors();
      setMessage({ type: "success", text: "Professor excluído." });
    } catch (error) {
      setMessage({ type: "error", text: error.message });
    }
  }

  return (
    <section className={styles.page}>
      <h1>Professores</h1>
      {message && <Alert type={message.type}>{message.text}</Alert>}
      <ProfessorForm
        key={editingProfessor?.id ?? "new"}
        professor={editingProfessor}
        fieldErrors={fieldErrors}
        submitting={submitting}
        onSubmit={handleSubmit}
        onCancel={handleCancel}
      />
      {loading && <p>Carregando professores...</p>}
      {!loading && professors.length === 0 && <p className={styles.empty}>Nenhum professor cadastrado.</p>}
      {professors.length > 0 && (
        <div className={styles.tableWrapper}>
          <table>
            <thead>
              <tr>
                <th scope="col">Nome</th>
                <th scope="col">Usuário</th>
                <th scope="col">Ações</th>
              </tr>
            </thead>
            <tbody>
              {professors.map((professor) => (
                <tr key={professor.id}>
                  <td>{professor.name}</td>
                  <td>{professor.username}</td>
                  <td>
                    <div className={styles.rowActions}>
                      <Button variant="secondary" onClick={() => handleEdit(professor)}>
                        Editar
                      </Button>
                      <Button variant="danger" onClick={() => handleDelete(professor)}>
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

export default ProfessorsPage;
