import { useState } from "react";
import Button from "../Button/Button";
import Field from "../Field/Field";
import styles from "./ProfessorForm.module.css";

const EMPTY_VALUES = { username: "", password: "", name: "" };
const KEEP_PASSWORD_HINT = "Deixe em branco para manter a senha atual.";

function toValues(professor) {
  return professor ? { username: professor.username, password: "", name: professor.name } : EMPTY_VALUES;
}

function ProfessorForm({ professor, fieldErrors, submitting, onSubmit, onCancel }) {
  const [values, setValues] = useState(() => toValues(professor));

  function handleChange(event) {
    const { name, value } = event.target;
    setValues((currentValues) => ({ ...currentValues, [name]: value }));
  }

  async function handleSubmit(event) {
    event.preventDefault();
    const payload = professor
      ? { name: values.name, password: values.password }
      : { username: values.username, password: values.password, name: values.name };
    const saved = await onSubmit(payload);
    if (saved) {
      setValues(EMPTY_VALUES);
    }
  }

  return (
    <form className={styles.form} onSubmit={handleSubmit} noValidate>
      <h2>{professor ? "Editar professor" : "Novo professor"}</h2>
      <Field id="professor-name" label="Nome" error={fieldErrors.name}>
        <input
          id="professor-name"
          name="name"
          value={values.name}
          onChange={handleChange}
          aria-invalid={Boolean(fieldErrors.name)}
        />
      </Field>
      <Field
        id="professor-username"
        label="Usuário"
        error={fieldErrors.username}
        hint={professor ? "O usuário não pode ser alterado." : "Exemplo: prof.ana"}
      >
        <input
          id="professor-username"
          name="username"
          autoComplete="off"
          value={values.username}
          onChange={handleChange}
          disabled={Boolean(professor)}
          aria-invalid={Boolean(fieldErrors.username)}
        />
      </Field>
      <Field
        id="professor-password"
        label={professor ? "Nova senha" : "Senha inicial"}
        error={fieldErrors.password}
        hint={professor ? KEEP_PASSWORD_HINT : "Mínimo de 8 caracteres."}
      >
        <input
          id="professor-password"
          name="password"
          type="password"
          autoComplete="new-password"
          value={values.password}
          onChange={handleChange}
          aria-invalid={Boolean(fieldErrors.password)}
        />
      </Field>
      <div className={styles.actions}>
        <Button type="submit" disabled={submitting}>
          {professor ? "Salvar alterações" : "Cadastrar professor"}
        </Button>
        {professor && (
          <Button variant="secondary" onClick={onCancel}>
            Cancelar
          </Button>
        )}
      </div>
    </form>
  );
}

export default ProfessorForm;
