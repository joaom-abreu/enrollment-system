import { useState } from "react";
import Button from "../Button/Button";
import Field from "../Field/Field";
import styles from "./OfferingForm.module.css";

const EMPTY_VALUES = { disciplineId: "", professorId: "" };

function OfferingForm({ disciplines, professors, fieldErrors, submitting, onSubmit }) {
  const [values, setValues] = useState(EMPTY_VALUES);

  function handleChange(event) {
    const { name, value } = event.target;
    setValues((currentValues) => ({ ...currentValues, [name]: value }));
  }

  async function handleSubmit(event) {
    event.preventDefault();
    const saved = await onSubmit(values);
    if (saved) {
      setValues(EMPTY_VALUES);
    }
  }

  return (
    <form className={styles.form} onSubmit={handleSubmit} noValidate>
      <h2>Adicionar oferta</h2>
      <Field id="offering-discipline" label="Disciplina" error={fieldErrors.disciplineId}>
        <select
          id="offering-discipline"
          name="disciplineId"
          value={values.disciplineId}
          onChange={handleChange}
          aria-invalid={Boolean(fieldErrors.disciplineId)}
        >
          <option value="">Escolha a disciplina</option>
          {disciplines.map((discipline) => (
            <option key={discipline.id} value={discipline.id}>
              {discipline.code} - {discipline.name}
            </option>
          ))}
        </select>
      </Field>
      <Field id="offering-professor" label="Professor" error={fieldErrors.professorId}>
        <select
          id="offering-professor"
          name="professorId"
          value={values.professorId}
          onChange={handleChange}
          aria-invalid={Boolean(fieldErrors.professorId)}
        >
          <option value="">Escolha o professor</option>
          {professors.map((professor) => (
            <option key={professor.id} value={professor.id}>
              {professor.name}
            </option>
          ))}
        </select>
      </Field>
      <div>
        <Button type="submit" disabled={submitting}>
          Adicionar oferta
        </Button>
      </div>
    </form>
  );
}

export default OfferingForm;
