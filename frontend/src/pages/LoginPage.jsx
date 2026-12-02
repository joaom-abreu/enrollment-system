import { useEffect, useState } from "react";
import { Navigate } from "react-router-dom";
import Alert from "../components/Alert/Alert";
import Button from "../components/Button/Button";
import Field from "../components/Field/Field";
import { useAuth } from "../hooks/useAuth";
import { getStatus } from "../services/statusService";
import styles from "./LoginPage.module.css";

const INITIAL_FORM = { username: "", password: "" };
const STATUS_ONLINE = "online";
const BACKEND_OFFLINE_MESSAGE = "Não foi possível conectar ao servidor. O login pode não funcionar agora.";
const DATABASE_OFFLINE_MESSAGE = "O banco de dados está indisponível no momento. O login pode não funcionar agora.";

function LoginPage() {
  const { user, login } = useAuth();
  const [form, setForm] = useState(INITIAL_FORM);
  const [error, setError] = useState("");
  const [fieldErrors, setFieldErrors] = useState({});
  const [submitting, setSubmitting] = useState(false);
  const [statusWarning, setStatusWarning] = useState("");

  useEffect(() => {
    getStatus()
      .then((status) => {
        if (status.mongodb !== STATUS_ONLINE) {
          setStatusWarning(DATABASE_OFFLINE_MESSAGE);
        }
      })
      .catch(() => setStatusWarning(BACKEND_OFFLINE_MESSAGE));
  }, []);

  if (user) {
    return <Navigate to="/" replace />;
  }

  function handleChange(event) {
    const { name, value } = event.target;
    setForm((currentForm) => ({ ...currentForm, [name]: value }));
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setSubmitting(true);
    setError("");
    setFieldErrors({});
    try {
      await login(form.username, form.password);
    } catch (requestError) {
      setError(requestError.message);
      setFieldErrors(requestError.fieldErrors ?? {});
      setSubmitting(false);
    }
  }

  return (
    <section className={styles.page}>
      <h1>Entrar</h1>
      {statusWarning && <Alert type="warning">{statusWarning}</Alert>}
      {error && <Alert type="error">{error}</Alert>}
      <form className={styles.form} onSubmit={handleSubmit} noValidate>
        <Field id="username" label="Usuário" error={fieldErrors.username}>
          <input
            id="username"
            name="username"
            autoComplete="username"
            value={form.username}
            onChange={handleChange}
            aria-invalid={Boolean(fieldErrors.username)}
          />
        </Field>
        <Field id="password" label="Senha" error={fieldErrors.password}>
          <input
            id="password"
            name="password"
            type="password"
            autoComplete="current-password"
            value={form.password}
            onChange={handleChange}
            aria-invalid={Boolean(fieldErrors.password)}
          />
        </Field>
        <Button type="submit" disabled={submitting}>
          {submitting ? "Entrando..." : "Entrar"}
        </Button>
      </form>
    </section>
  );
}

export default LoginPage;
