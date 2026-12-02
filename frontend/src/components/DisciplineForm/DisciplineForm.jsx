import { useState } from "react";
import Button from "../Button/Button";
import Field from "../Field/Field";
import styles from "./DisciplineForm.module.css";

const EMPTY_VALUES = { code: "", name: "", credits: "", courseId: "" };

function toValues(discipline) {
  if (!discipline) {
    return EMPTY_VALUES;
  }
  return {
    code: discipline.code,
    name: discipline.name,
    credits: String(discipline.credits),
    courseId: discipline.courseId,
  };
}

function DisciplineForm({ discipline, courses, fieldErrors, submitting, onSubmit, onCancel }) {
  const [values, setValues] = useState(() => toValues(discipline));

  function handleChange(event) {
    const { name, value } = event.target;
    setValues((currentValues) => ({ ...currentValues, [name]: value }));
  }

  async function handleSubmit(event) {
    event.preventDefault();
    const saved = await onSubmit({
      code: values.code,
      name: values.name,
      credits: values.credits === "" ? null : Number(values.credits),
      courseId: values.courseId,
    });
    if (saved) {
      setValues(EMPTY_VALUES);
    }
  }

  return (
    <form className={styles.form} onSubmit={handleSubmit} noValidate>
      <h2>{discipline ? "Editar disciplina" : "Nova disciplina"}</h2>
      <Field id="discipline-code" label="Código" error={fieldErrors.code} hint="Exemplo: ES-201">
        <input
          id="discipline-code"
          name="code"
          value={values.code}
          onChange={handleChange}
          aria-invalid={Boolean(fieldErrors.code)}
        />
      </Field>
      <Field id="discipline-name" label="Nome" error={fieldErrors.name}>
        <input
          id="discipline-name"
          name="name"
          value={values.name}
          onChange={handleChange}
          aria-invalid={Boolean(fieldErrors.name)}
        />
      </Field>
      <Field id="discipline-credits" label="Créditos" error={fieldErrors.credits}>
        <input
          id="discipline-credits"
          name="credits"
          type="number"
          min="1"
          value={values.credits}
          onChange={handleChange}
          aria-invalid={Boolean(fieldErrors.credits)}
        />
      </Field>
      <Field id="discipline-course" label="Curso" error={fieldErrors.courseId}>
        <select
          id="discipline-course"
          name="courseId"
          value={values.courseId}
          onChange={handleChange}
          aria-invalid={Boolean(fieldErrors.courseId)}
        >
          <option value="">Escolha o curso</option>
          {courses.map((course) => (
            <option key={course.id} value={course.id}>
              {course.name}
            </option>
          ))}
        </select>
      </Field>
      <div className={styles.actions}>
        <Button type="submit" disabled={submitting}>
          {discipline ? "Salvar alterações" : "Cadastrar disciplina"}
        </Button>
        {discipline && (
          <Button variant="secondary" onClick={onCancel}>
            Cancelar
          </Button>
        )}
      </div>
    </form>
  );
}

export default DisciplineForm;
