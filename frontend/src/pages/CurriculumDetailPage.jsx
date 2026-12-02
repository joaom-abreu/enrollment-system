import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import Alert from "../components/Alert/Alert";
import Button from "../components/Button/Button";
import OfferingForm from "../components/OfferingForm/OfferingForm";
import PeriodForm from "../components/PeriodForm/PeriodForm";
import { offeringStatusLabel } from "../constants/offeringStatus";
import { PERIOD_STATUS_LABELS } from "../constants/periodStatus";
import {
  addOffering,
  closeEnrollmentPeriod,
  getCurriculum,
  removeOffering,
  updatePeriod,
} from "../services/curriculumService";
import { listDisciplines } from "../services/disciplineService";
import { listProfessors } from "../services/professorService";
import { formatDate } from "../utils/formatters";
import styles from "./CurriculumDetailPage.module.css";

const CLOSED_STATUS = "CLOSED";
const FIX_FIELDS_MESSAGE = "Confira os campos destacados.";
const MIN_STUDENTS = 3;
const NO_VACANCIES_AFTER_CLOSE = "—";

function closeConfirmation(semester) {
  return (
    `Encerrar o período de matrículas de ${semester}?\n\n` +
    `Disciplinas com ${MIN_STUDENTS} ou mais alunos ficam ativas e as matrículas delas são confirmadas. ` +
    "As outras são canceladas. Cada aluno recebe a cobrança final. Esta ação não pode ser desfeita."
  );
}

function closeSummary(result) {
  return (
    `Período de ${result.semester} encerrado: ${result.activeOfferings} disciplina(s) ativa(s), ` +
    `${result.cancelledOfferings} cancelada(s) e ${result.notifiedStudents} aluno(s) notificado(s).`
  );
}

function errorText(error) {
  return Object.keys(error.fieldErrors ?? {}).length ? FIX_FIELDS_MESSAGE : error.message;
}

function CurriculumDetailPage() {
  const { id } = useParams();
  const [curriculum, setCurriculum] = useState(null);
  const [disciplines, setDisciplines] = useState([]);
  const [professors, setProfessors] = useState([]);
  const [loading, setLoading] = useState(true);
  const [periodErrors, setPeriodErrors] = useState({});
  const [offeringErrors, setOfferingErrors] = useState({});
  const [submitting, setSubmitting] = useState(false);
  const [message, setMessage] = useState(null);

  useEffect(() => {
    Promise.all([getCurriculum(id), listDisciplines(), listProfessors()])
      .then(([loadedCurriculum, loadedDisciplines, loadedProfessors]) => {
        setCurriculum(loadedCurriculum);
        setDisciplines(loadedDisciplines);
        setProfessors(loadedProfessors);
      })
      .catch((error) => setMessage({ type: "error", text: error.message }))
      .finally(() => setLoading(false));
  }, [id]);

  async function handlePeriodSubmit(period) {
    setSubmitting(true);
    setPeriodErrors({});
    setMessage(null);
    try {
      setCurriculum(await updatePeriod(id, period));
      setMessage({ type: "success", text: "Período de matrículas atualizado." });
    } catch (error) {
      setPeriodErrors(error.fieldErrors ?? {});
      setMessage({ type: "error", text: errorText(error) });
    } finally {
      setSubmitting(false);
    }
  }

  async function handleAddOffering(offering) {
    setSubmitting(true);
    setOfferingErrors({});
    setMessage(null);
    try {
      setCurriculum(await addOffering(id, offering));
      setMessage({ type: "success", text: "Oferta adicionada." });
      return true;
    } catch (error) {
      setOfferingErrors(error.fieldErrors ?? {});
      setMessage({ type: "error", text: errorText(error) });
      return false;
    } finally {
      setSubmitting(false);
    }
  }

  async function handleRemoveOffering(offering) {
    if (!window.confirm(`Remover a oferta de ${offering.code} - ${offering.name}?`)) {
      return;
    }
    setMessage(null);
    try {
      await removeOffering(id, offering.disciplineId);
      setCurriculum(await getCurriculum(id));
      setMessage({ type: "success", text: "Oferta removida." });
    } catch (error) {
      setMessage({ type: "error", text: error.message });
    }
  }

  async function handleClose() {
    if (!window.confirm(closeConfirmation(curriculum.semester))) {
      return;
    }
    setSubmitting(true);
    setMessage(null);
    try {
      const result = await closeEnrollmentPeriod(id);
      setCurriculum(await getCurriculum(id));
      setMessage({ type: "success", text: closeSummary(result) });
    } catch (error) {
      setMessage({ type: "error", text: error.message });
    } finally {
      setSubmitting(false);
    }
  }

  if (loading) {
    return <p>Carregando currículo...</p>;
  }

  if (!curriculum) {
    return (
      <section className={styles.page}>
        {message && <Alert type={message.type}>{message.text}</Alert>}
        <Link to="/curriculos">Voltar para os currículos</Link>
      </section>
    );
  }

  const { period, offerings } = curriculum;
  const isClosed = period.status === CLOSED_STATUS;
  const offeredIds = new Set(offerings.map((offering) => offering.disciplineId));
  const availableDisciplines = disciplines.filter((discipline) => !offeredIds.has(discipline.id));

  return (
    <section className={styles.page}>
      <Link to="/curriculos">Voltar para os currículos</Link>
      <h1>Currículo {curriculum.semester}</h1>
      {message && <Alert type={message.type}>{message.text}</Alert>}
      {isClosed && <Alert type="info">Semestre encerrado: o currículo está disponível só para leitura.</Alert>}

      <div className={styles.card}>
        <h2>Período de matrículas</h2>
        <p>
          {formatDate(period.startDate)} a {formatDate(period.endDate)} ·{" "}
          <strong>{PERIOD_STATUS_LABELS[period.status]}</strong>
        </p>
        {!isClosed && (
          <PeriodForm
            key={`${period.startDate}-${period.endDate}`}
            period={period}
            fieldErrors={periodErrors}
            submitting={submitting}
            onSubmit={handlePeriodSubmit}
          />
        )}
      </div>

      {!isClosed && (
        <div className={styles.card}>
          <h2>Encerrar período de matrículas</h2>
          <p>
            Ao encerrar, cada disciplina com pelo menos {MIN_STUDENTS} alunos fica ativa e as demais são canceladas.
            Depois disso, o semestre fica só para leitura.
          </p>
          <div>
            <Button variant="danger" disabled={submitting} onClick={handleClose}>
              Encerrar período de matrículas
            </Button>
          </div>
        </div>
      )}

      <h2>Ofertas</h2>
      {offerings.length === 0 && <p className={styles.empty}>Nenhuma disciplina ofertada ainda.</p>}
      {offerings.length > 0 && (
        <div className={styles.tableWrapper}>
          <table>
            <thead>
              <tr>
                <th scope="col">Código</th>
                <th scope="col">Disciplina</th>
                <th scope="col">Créditos</th>
                <th scope="col">Professor</th>
                <th scope="col">Status</th>
                <th scope="col">Matriculados</th>
                <th scope="col">Vagas</th>
                <th scope="col">Ações</th>
              </tr>
            </thead>
            <tbody>
              {offerings.map((offering) => (
                <tr key={offering.disciplineId}>
                  <td>{offering.code}</td>
                  <td>{offering.name}</td>
                  <td>{offering.credits}</td>
                  <td>{offering.professorName}</td>
                  <td>{offeringStatusLabel(offering)}</td>
                  <td>{offering.enrolledStudents}</td>
                  <td>{isClosed ? NO_VACANCIES_AFTER_CLOSE : offering.vacancies}</td>
                  <td>
                    <div className={styles.rowActions}>
                      <Link to={`/turmas/${curriculum.id}/${offering.disciplineId}`}>Ver alunos</Link>
                      {!isClosed && (
                        <Button variant="danger" onClick={() => handleRemoveOffering(offering)}>
                          Remover
                        </Button>
                      )}
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {!isClosed && (
        <OfferingForm
          disciplines={availableDisciplines}
          professors={professors}
          fieldErrors={offeringErrors}
          submitting={submitting}
          onSubmit={handleAddOffering}
        />
      )}
    </section>
  );
}

export default CurriculumDetailPage;
