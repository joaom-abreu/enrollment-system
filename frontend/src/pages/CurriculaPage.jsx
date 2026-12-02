import { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import Alert from "../components/Alert/Alert";
import CurriculumForm from "../components/CurriculumForm/CurriculumForm";
import { PERIOD_STATUS_LABELS } from "../constants/periodStatus";
import { createCurriculum, listCurricula } from "../services/curriculumService";
import { formatDate } from "../utils/formatters";
import styles from "./CurriculaPage.module.css";

const FIX_FIELDS_MESSAGE = "Confira os campos destacados.";

function CurriculaPage() {
  const navigate = useNavigate();
  const [curricula, setCurricula] = useState([]);
  const [loading, setLoading] = useState(true);
  const [fieldErrors, setFieldErrors] = useState({});
  const [submitting, setSubmitting] = useState(false);
  const [message, setMessage] = useState(null);

  useEffect(() => {
    listCurricula()
      .then(setCurricula)
      .catch((error) => setMessage({ type: "error", text: error.message }))
      .finally(() => setLoading(false));
  }, []);

  async function handleCreate(values) {
    setSubmitting(true);
    setFieldErrors({});
    setMessage(null);
    try {
      const curriculum = await createCurriculum(values);
      navigate(`/curriculos/${curriculum.id}`);
    } catch (error) {
      const errors = error.fieldErrors ?? {};
      setFieldErrors(errors);
      setMessage({ type: "error", text: Object.keys(errors).length ? FIX_FIELDS_MESSAGE : error.message });
      setSubmitting(false);
    }
  }

  return (
    <section className={styles.page}>
      <h1>Currículos</h1>
      {message && <Alert type={message.type}>{message.text}</Alert>}
      <CurriculumForm fieldErrors={fieldErrors} submitting={submitting} onSubmit={handleCreate} />
      {loading && <p>Carregando currículos...</p>}
      {!loading && curricula.length === 0 && <p className={styles.empty}>Nenhum currículo cadastrado.</p>}
      {curricula.length > 0 && (
        <div className={styles.tableWrapper}>
          <table>
            <thead>
              <tr>
                <th scope="col">Semestre</th>
                <th scope="col">Período de matrículas</th>
                <th scope="col">Status</th>
                <th scope="col">Ofertas</th>
                <th scope="col">Ações</th>
              </tr>
            </thead>
            <tbody>
              {curricula.map((curriculum) => (
                <tr key={curriculum.id}>
                  <td>{curriculum.semester}</td>
                  <td>
                    {formatDate(curriculum.startDate)} a {formatDate(curriculum.endDate)}
                  </td>
                  <td>{PERIOD_STATUS_LABELS[curriculum.periodStatus]}</td>
                  <td>{curriculum.offeringCount}</td>
                  <td>
                    <Link to={`/curriculos/${curriculum.id}`}>Abrir</Link>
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

export default CurriculaPage;
