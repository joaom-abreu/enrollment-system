import { useEffect, useState } from "react";
import Alert from "../components/Alert/Alert";
import StatusBadge from "../components/StatusBadge/StatusBadge";
import { ENROLLMENT_STATUS_LABELS, ENROLLMENT_STATUS_TONES } from "../constants/enrollmentStatus";
import { ENROLLMENT_TYPE_LABELS } from "../constants/enrollmentType";
import { listMyEnrollments } from "../services/enrollmentService";
import { formatDateTime } from "../utils/formatters";
import styles from "./MyEnrollmentsPage.module.css";

function groupBySemester(enrollments) {
  const groups = new Map();
  for (const enrollment of enrollments) {
    const group = groups.get(enrollment.semester) ?? [];
    group.push(enrollment);
    groups.set(enrollment.semester, group);
  }
  return [...groups.entries()];
}

function MyEnrollmentsPage() {
  const [enrollments, setEnrollments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    listMyEnrollments()
      .then(setEnrollments)
      .catch((requestError) => setError(requestError.message))
      .finally(() => setLoading(false));
  }, []);

  return (
    <section className={styles.page}>
      <h1>Minhas matrículas</h1>
      {error && <Alert type="error">{error}</Alert>}
      {loading && <p>Carregando matrículas...</p>}
      {!loading && !error && enrollments.length === 0 && (
        <p className={styles.empty}>Você ainda não tem matrículas.</p>
      )}
      {groupBySemester(enrollments).map(([semester, semesterEnrollments]) => (
        <div key={semester} className={styles.semester}>
          <h2>Semestre {semester}</h2>
          <div className={styles.tableWrapper}>
            <table>
              <thead>
                <tr>
                  <th scope="col">Código</th>
                  <th scope="col">Disciplina</th>
                  <th scope="col">Créditos</th>
                  <th scope="col">Tipo</th>
                  <th scope="col">Status</th>
                  <th scope="col">Matriculado em</th>
                </tr>
              </thead>
              <tbody>
                {semesterEnrollments.map((enrollment) => (
                  <tr key={enrollment.id}>
                    <td>{enrollment.discipline.code}</td>
                    <td>{enrollment.discipline.name}</td>
                    <td>{enrollment.discipline.credits}</td>
                    <td>{ENROLLMENT_TYPE_LABELS[enrollment.type]}</td>
                    <td>
                      <StatusBadge tone={ENROLLMENT_STATUS_TONES[enrollment.status]}>
                        {ENROLLMENT_STATUS_LABELS[enrollment.status]}
                      </StatusBadge>
                    </td>
                    <td>{formatDateTime(enrollment.enrolledAt)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      ))}
    </section>
  );
}

export default MyEnrollmentsPage;
