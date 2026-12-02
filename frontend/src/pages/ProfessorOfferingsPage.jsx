import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import Alert from "../components/Alert/Alert";
import StatusBadge from "../components/StatusBadge/StatusBadge";
import { offeringStatusLabel, offeringStatusTone } from "../constants/offeringStatus";
import { listMyOfferings } from "../services/professorService";
import styles from "./ProfessorOfferingsPage.module.css";


function groupBySemester(offerings) {
  const groups = new Map();
  for (const offering of offerings) {
    const group = groups.get(offering.semester) ?? [];
    group.push(offering);
    groups.set(offering.semester, group);
  }
  return [...groups.entries()];
}

function ProfessorOfferingsPage() {
  const [offerings, setOfferings] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    listMyOfferings()
      .then(setOfferings)
      .catch((requestError) => setError(requestError.message))
      .finally(() => setLoading(false));
  }, []);

  return (
    <section className={styles.page}>
      <h1>Minhas turmas</h1>
      {error && <Alert type="error">{error}</Alert>}
      {loading && <p>Carregando turmas...</p>}
      {!loading && !error && offerings.length === 0 && (
        <p className={styles.empty}>Você ainda não tem disciplinas ofertadas.</p>
      )}
      {groupBySemester(offerings).map(([semester, semesterOfferings]) => (
        <div key={semester} className={styles.semester}>
          <h2>Semestre {semester}</h2>
          <div className={styles.tableWrapper}>
            <table>
              <thead>
                <tr>
                  <th scope="col">Código</th>
                  <th scope="col">Disciplina</th>
                  <th scope="col">Status</th>
                  <th scope="col">Alunos</th>
                  <th scope="col">Ações</th>
                </tr>
              </thead>
              <tbody>
                {semesterOfferings.map((offering) => (
                  <tr key={`${offering.curriculumId}-${offering.disciplineId}`}>
                    <td>{offering.code}</td>
                    <td>{offering.name}</td>
                    <td>
                      <StatusBadge tone={offeringStatusTone(offering)}>{offeringStatusLabel(offering)}</StatusBadge>
                    </td>
                    <td>{offering.activeEnrollments}</td>
                    <td>
                      <Link to={`/turmas/${offering.curriculumId}/${offering.disciplineId}`}>Ver alunos</Link>
                    </td>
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

export default ProfessorOfferingsPage;
