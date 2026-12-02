import { useState } from "react";
import Button from "../Button/Button";
import Field from "../Field/Field";
import styles from "./PeriodForm.module.css";

function PeriodForm({ period, fieldErrors, submitting, onSubmit }) {
  const [values, setValues] = useState({ startDate: period.startDate, endDate: period.endDate });

  function handleChange(event) {
    const { name, value } = event.target;
    setValues((currentValues) => ({ ...currentValues, [name]: value }));
  }

  function handleSubmit(event) {
    event.preventDefault();
    onSubmit({ startDate: values.startDate || null, endDate: values.endDate || null });
  }

  return (
    <form className={styles.form} onSubmit={handleSubmit} noValidate>
      <Field id="period-start" label="Início" error={fieldErrors.startDate}>
        <input
          id="period-start"
          name="startDate"
          type="date"
          value={values.startDate}
          onChange={handleChange}
          aria-invalid={Boolean(fieldErrors.startDate)}
        />
      </Field>
      <Field id="period-end" label="Fim" error={fieldErrors.endDate}>
        <input
          id="period-end"
          name="endDate"
          type="date"
          value={values.endDate}
          onChange={handleChange}
          aria-invalid={Boolean(fieldErrors.endDate)}
        />
      </Field>
      <Button type="submit" variant="secondary" disabled={submitting}>
        Salvar período
      </Button>
    </form>
  );
}

export default PeriodForm;
