import { useEffect, useState } from "react";
import Alert from "../components/Alert/Alert";
import { BILLING_REASON_LABELS } from "../constants/billingReason";
import { listBillingNotifications } from "../services/billingService";
import { formatDateTime } from "../utils/formatters";
import styles from "./BillingPage.module.css";

const NO_DISCIPLINES = "Nenhuma disciplina";

function BillingPage() {
  const [notifications, setNotifications] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    listBillingNotifications()
      .then(setNotifications)
      .catch((requestError) => setError(requestError.message))
      .finally(() => setLoading(false));
  }, []);

  return (
    <section className={styles.page}>
      <h1>Cobranças</h1>
      <p className={styles.description}>
        Notificações enviadas ao sistema de cobranças (simulado) a cada matrícula, cancelamento e encerramento de
        semestre.
      </p>
      {error && <Alert type="error">{error}</Alert>}
      {loading && <p>Carregando notificações...</p>}
      {!loading && !error && notifications.length === 0 && (
        <p className={styles.empty}>Nenhuma notificação enviada ainda.</p>
      )}
      {notifications.length > 0 && (
        <div className={styles.tableWrapper}>
          <table>
            <thead>
              <tr>
                <th scope="col">Data</th>
                <th scope="col">Aluno</th>
                <th scope="col">Matrícula</th>
                <th scope="col">Semestre</th>
                <th scope="col">Disciplinas</th>
                <th scope="col">Créditos</th>
                <th scope="col">Motivo</th>
              </tr>
            </thead>
            <tbody>
              {notifications.map((notification) => (
                <tr key={notification.id}>
                  <td>{formatDateTime(notification.sentAt)}</td>
                  <td>{notification.studentName}</td>
                  <td>{notification.registrationNumber}</td>
                  <td>{notification.semester}</td>
                  <td>
                    {notification.disciplineCodes.length === 0
                      ? NO_DISCIPLINES
                      : notification.disciplineCodes.map((code, index) => (
                          <span key={code}>
                            {index > 0 && ", "}
                            <span className={styles.code}>{code}</span>
                          </span>
                        ))}
                  </td>
                  <td>{notification.totalCredits}</td>
                  <td>{BILLING_REASON_LABELS[notification.reason]}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  );
}

export default BillingPage;
