import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import Alert from "../components/Alert/Alert";
import StatusBadge from "../components/StatusBadge/StatusBadge";
import { ENROLLMENT_STATUS_LABELS, ENROLLMENT_STATUS_TONES } from "../constants/enrollmentStatus";
import { ENROLLMENT_TYPE_LABELS } from "../constants/enrollmentType";
import { useAuth } from "../hooks/useAuth";
import { getCurriculum, getRoster } from "../services/curriculumService";
import styles from "./RosterPage.module.css";

function RosterPage() {
  const { curriculumId, disciplineId } = useParams();
  const { isSecretary } = useAuth();
  const [roster, setRoster] = useState([]);
  const [title, setTitle] = useState("");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    Promise.all([getRoster(curriculumId, disciplineId), getCurriculum(curriculumId)])
      .then(([entries, curriculum]) => {
        const offering = curriculum.offerings.find((candidate) => candidate.disciplineId === disciplineId);
        setRoster(entries);
        setTitle(`${offering.code} · ${offering.name} · ${curriculum.semester}`);
      })
      .catch((requestError) => setError(requestError.message))
      .finally(() => setLoading(false));
  }, [curriculumId, disciplineId]);

  const backLink = isSecretary ? `/curriculos/${curriculumId}` : "/turmas";

  return (
    <section className={styles.page}>
      <Link to={backLink}>Voltar</Link>
      <h1>Alunos da turma</h1>
      {title && <p className={styles.subtitle}>{title}</p>}
      {error && <Alert type="error">{error}</Alert>}
      {loading && <p>Carregando alunos...</p>}
      {!loading && !error && roster.length === 0 && (
        <p className={styles.empty}>Nenhum aluno matriculado nesta turma.</p>
      )}
      {roster.length > 0 && (
        <>
          <p>{roster.length} aluno(s) matriculado(s).</p>
          <div className={styles.tableWrapper}>
            <table>
              <thead>
                <tr>
                  <th scope="col">Nome</th>
                  <th scope="col">Matrícula</th>
                  <th scope="col">Curso</th>
                  <th scope="col">Tipo</th>
                  <th scope="col">Status</th>
                </tr>
              </thead>
              <tbody>
                {roster.map((entry) => (
                  <tr key={entry.studentId}>
                    <td>{entry.name}</td>
                    <td>{entry.registrationNumber}</td>
                    <td>{entry.courseName}</td>
                    <td>{ENROLLMENT_TYPE_LABELS[entry.type]}</td>
                    <td>
                      <StatusBadge tone={ENROLLMENT_STATUS_TONES[entry.status]}>
                        {ENROLLMENT_STATUS_LABELS[entry.status]}
                      </StatusBadge>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </>
      )}
    </section>
  );
}

export default RosterPage;
