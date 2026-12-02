import { useState } from "react";
import Button from "../Button/Button";
import Field from "../Field/Field";
import styles from "./CourseForm.module.css";

const EMPTY_VALUES = { name: "", credits: "" };

function toValues(course) {
  return course ? { name: course.name, credits: String(course.credits) } : EMPTY_VALUES;
}

function CourseForm({ course, fieldErrors, submitting, onSubmit, onCancel }) {
  const [values, setValues] = useState(() => toValues(course));

  function handleChange(event) {
    const { name, value } = event.target;
    setValues((currentValues) => ({ ...currentValues, [name]: value }));
  }

  async function handleSubmit(event) {
    event.preventDefault();
    const saved = await onSubmit({
      name: values.name,
      credits: values.credits === "" ? null : Number(values.credits),
    });
    if (saved) {
      setValues(EMPTY_VALUES);
    }
  }

  return (
    <form className={styles.form} onSubmit={handleSubmit} noValidate>
      <h2>{course ? "Editar curso" : "Novo curso"}</h2>
      <Field id="course-name" label="Nome" error={fieldErrors.name}>
        <input
          id="course-name"
          name="name"
          value={values.name}
          onChange={handleChange}
          aria-invalid={Boolean(fieldErrors.name)}
        />
      </Field>
      <Field id="course-credits" label="Créditos" error={fieldErrors.credits}>
        <input
          id="course-credits"
          name="credits"
          type="number"
          min="1"
          value={values.credits}
          onChange={handleChange}
          aria-invalid={Boolean(fieldErrors.credits)}
        />
      </Field>
      <div className={styles.actions}>
        <Button type="submit" disabled={submitting}>
          {course ? "Salvar alterações" : "Cadastrar curso"}
        </Button>
        {course && (
          <Button variant="secondary" onClick={onCancel}>
            Cancelar
          </Button>
        )}
      </div>
    </form>
  );
}

export default CourseForm;
