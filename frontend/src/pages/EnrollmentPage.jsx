import { useEffect, useState } from "react";
import Alert from "../components/Alert/Alert";
import Button from "../components/Button/Button";
import StatusBadge from "../components/StatusBadge/StatusBadge";
import { ENROLLMENT_STATUS_LABELS, ENROLLMENT_STATUS_TONES } from "../constants/enrollmentStatus";
import { ENROLLMENT_TYPE_LABELS, ENROLLMENT_TYPE_LIMITS, ENROLLMENT_TYPES } from "../constants/enrollmentType";
import { offeringStatusLabel, offeringStatusTone } from "../constants/offeringStatus";
import { PERIOD_STATUS_LABELS, PERIOD_STATUS_TONES } from "../constants/periodStatus";
import { getCurrentCurriculum } from "../services/curriculumService";
import { cancelEnrollment, enroll, listMyEnrollments } from "../services/enrollmentService";
import { formatDate } from "../utils/formatters";
import styles from "./EnrollmentPage.module.css";

const OPEN_STATUS = "OPEN";
const CLOSED_STATUS = "CLOSED";
const ACTIVE_STATUS = "ACTIVE";
const CURRENT_STATUSES = ["ACTIVE", "CONFIRMED"];
const PERIOD_CLOSED_MESSAGE = "Período de matrículas fechado.";
const RESULT_MESSAGE = "O semestre foi encerrado. Veja abaixo o resultado das suas matrículas.";

function countByType(enrollments, type) {
  return enrollments.filter((enrollment) => enrollment.type === type).length;
}

function EnrollmentPage() {
  const [curriculum, setCurriculum] = useState(null);
  const [enrollments, setEnrollments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [message, setMessage] = useState(null);

  useEffect(() => {
    getCurrentCurriculum()
      .then(async (currentCurriculum) => {
        setCurriculum(currentCurriculum);
        setEnrollments(await listMyEnrollments(currentCurriculum.id));
      })
      .catch((error) => setMessage({ type: "error", text: error.message }))
      .finally(() => setLoading(false));
  }, []);

  async function refresh() {
    const [updatedCurriculum, updatedEnrollments] = await Promise.all([
      getCurrentCurriculum(),
      listMyEnrollments(curriculum.id),
    ]);
    setCurriculum(updatedCurriculum);
    setEnrollments(updatedEnrollments);
  }

  async function handleEnroll(offering, type) {
    setSubmitting(true);
    setMessage(null);
    try {
      await enroll(curriculum.id, offering.disciplineId, type);
      await refresh();
      setMessage({ type: "success", text: `Matrícula em ${offering.code} realizada.` });
    } catch (error) {
      setMessage({ type: "error", text: error.message });
    } finally {
      setSubmitting(false);
    }
  }

  async function handleCancel(enrollment) {
    if (!window.confirm(`Cancelar a matrícula em ${enrollment.discipline.code} - ${enrollment.discipline.name}?`)) {
      return;
    }
    setSubmitting(true);
    setMessage(null);
    try {
      await cancelEnrollment(enrollment.id);
      await refresh();
      setMessage({ type: "success", text: `Matrícula em ${enrollment.discipline.code} cancelada.` });
    } catch (error) {
      setMessage({ type: "error", text: error.message });
    } finally {
      setSubmitting(false);
    }
  }

  if (loading) {
    return <p>Carregando semestre...</p>;
  }

  if (!curriculum) {
    return (
      <section className={styles.page}>
        <h1>Matrícula</h1>
        {message && <Alert type={message.type}>{message.text}</Alert>}
      </section>
    );
  }

  const { period, offerings } = curriculum;
  const isOpen = period.status === OPEN_STATUS;
  const currentEnrollments = enrollments.filter((enrollment) => CURRENT_STATUSES.includes(enrollment.status));
  const enrolledIds = new Set(currentEnrollments.map((enrollment) => enrollment.discipline.id));
  const counts = {
    [ENROLLMENT_TYPES.MANDATORY]: countByType(currentEnrollments, ENROLLMENT_TYPES.MANDATORY),
    [ENROLLMENT_TYPES.OPTIONAL]: countByType(currentEnrollments, ENROLLMENT_TYPES.OPTIONAL),
  };
  const totalCredits = currentEnrollments.reduce((sum, enrollment) => sum + enrollment.discipline.credits, 0);

  function canEnroll(offering, type) {
    return (
      offering.status === OPEN_STATUS &&
      offering.vacancies > 0 &&
      !enrolledIds.has(offering.disciplineId) &&
      counts[type] < ENROLLMENT_TYPE_LIMITS[type]
    );
  }

  return (
    <section className={styles.page}>
      <h1>Matrícula · {curriculum.semester}</h1>
      <p className={styles.period}>
        Período de matrículas: {formatDate(period.startDate)} a {formatDate(period.endDate)}{" "}
        <StatusBadge tone={PERIOD_STATUS_TONES[period.status]}>{PERIOD_STATUS_LABELS[period.status]}</StatusBadge>
      </p>
      {!isOpen && <Alert type="warning">{PERIOD_CLOSED_MESSAGE}</Alert>}
      {period.status === CLOSED_STATUS && <Alert type="info">{RESULT_MESSAGE}</Alert>}
      {message && <Alert type={message.type}>{message.text}</Alert>}

      <div className={styles.card}>
        <h2>Minhas matrículas do semestre</h2>
        <ul className={styles.counters}>
          <li>
            Obrigatórias {counts.MANDATORY}/{ENROLLMENT_TYPE_LIMITS.MANDATORY}
          </li>
          <li>
            Optativas {counts.OPTIONAL}/{ENROLLMENT_TYPE_LIMITS.OPTIONAL}
          </li>
          <li>{totalCredits} créditos</li>
        </ul>
        {enrollments.length === 0 && <p className={styles.empty}>Você ainda não se matriculou neste semestre.</p>}
        {enrollments.length > 0 && (
          <ul className={styles.myList}>
            {enrollments.map((enrollment) => (
              <li key={enrollment.id} className={styles.myItem}>
                <span>
                  <strong>{enrollment.discipline.code}</strong> {enrollment.discipline.name} ·{" "}
                  {ENROLLMENT_TYPE_LABELS[enrollment.type]} · {enrollment.discipline.credits} créditos
                </span>
                <span className={styles.myActions}>
                  <StatusBadge tone={ENROLLMENT_STATUS_TONES[enrollment.status]}>
                    {ENROLLMENT_STATUS_LABELS[enrollment.status]}
                  </StatusBadge>
                  {isOpen && enrollment.status === ACTIVE_STATUS && (
                    <Button variant="danger" disabled={submitting} onClick={() => handleCancel(enrollment)}>
                      Cancelar
                    </Button>
                  )}
                </span>
              </li>
            ))}
          </ul>
        )}
      </div>

      <h2>Disciplinas ofertadas</h2>
      <div className={styles.tableWrapper}>
        <table>
          <thead>
            <tr>
              <th scope="col">Código</th>
              <th scope="col">Disciplina</th>
              <th scope="col">Créditos</th>
              <th scope="col">Professor</th>
              <th scope="col">Vagas</th>
              <th scope="col">Status</th>
              {isOpen && <th scope="col">Matricular como</th>}
            </tr>
          </thead>
          <tbody>
            {offerings.map((offering) => (
              <tr key={offering.disciplineId}>
                <td>{offering.code}</td>
                <td>{offering.name}</td>
                <td>{offering.credits}</td>
                <td>{offering.professorName}</td>
                <td>{offering.vacancies}</td>
                <td>
                  <StatusBadge tone={offeringStatusTone(offering)}>{offeringStatusLabel(offering)}</StatusBadge>
                </td>
                {isOpen && (
                  <td>
                    <div className={styles.rowActions}>
                      <Button
                        disabled={submitting || !canEnroll(offering, ENROLLMENT_TYPES.MANDATORY)}
                        onClick={() => handleEnroll(offering, ENROLLMENT_TYPES.MANDATORY)}
                        aria-label={`Matricular em ${offering.code} como obrigatória`}
                      >
                        Obrigatória
                      </Button>
                      <Button
                        variant="secondary"
                        disabled={submitting || !canEnroll(offering, ENROLLMENT_TYPES.OPTIONAL)}
                        onClick={() => handleEnroll(offering, ENROLLMENT_TYPES.OPTIONAL)}
                        aria-label={`Matricular em ${offering.code} como optativa`}
                      >
                        Optativa
                      </Button>
                    </div>
                  </td>
                )}
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </section>
  );
}

export default EnrollmentPage;
