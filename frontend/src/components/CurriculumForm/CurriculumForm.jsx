import { useState } from "react";
import Button from "../Button/Button";
import Field from "../Field/Field";
import styles from "./CurriculumForm.module.css";

const EMPTY_VALUES = { semester: "", startDate: "", endDate: "" };

function CurriculumForm({ fieldErrors, submitting, onSubmit }) {
  const [values, setValues] = useState(EMPTY_VALUES);

  function handleChange(event) {
    const { name, value } = event.target;
    setValues((currentValues) => ({ ...currentValues, [name]: value }));
  }

  function handleSubmit(event) {
    event.preventDefault();
    onSubmit({
      semester: values.semester.trim(),
      startDate: values.startDate || null,
      endDate: values.endDate || null,
    });
  }

  return (
    <form className={styles.form} onSubmit={handleSubmit} noValidate>
      <h2>Novo semestre</h2>
      <Field id="curriculum-semester" label="Semestre" error={fieldErrors.semester} hint="Exemplo: 2027/2">
        <input
          id="curriculum-semester"
          name="semester"
          value={values.semester}
          onChange={handleChange}
          aria-invalid={Boolean(fieldErrors.semester)}
        />
      </Field>
      <Field id="curriculum-start" label="Início das matrículas" error={fieldErrors.startDate}>
        <input
          id="curriculum-start"
          name="startDate"
          type="date"
          value={values.startDate}
          onChange={handleChange}
          aria-invalid={Boolean(fieldErrors.startDate)}
        />
      </Field>
      <Field id="curriculum-end" label="Fim das matrículas" error={fieldErrors.endDate}>
        <input
          id="curriculum-end"
          name="endDate"
          type="date"
          value={values.endDate}
          onChange={handleChange}
          aria-invalid={Boolean(fieldErrors.endDate)}
        />
      </Field>
      <div>
        <Button type="submit" disabled={submitting}>
          Criar currículo
        </Button>
      </div>
    </form>
  );
}

export default CurriculumForm;
