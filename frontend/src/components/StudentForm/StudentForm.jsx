import { useState } from "react";
import Button from "../Button/Button";
import Field from "../Field/Field";
import styles from "./StudentForm.module.css";

const EMPTY_VALUES = { username: "", password: "", name: "", registrationNumber: "", courseId: "" };
const KEEP_PASSWORD_HINT = "Deixe em branco para manter a senha atual.";

function toValues(student) {
  if (!student) {
    return EMPTY_VALUES;
  }
  return {
    username: student.username,
    password: "",
    name: student.name,
    registrationNumber: student.registrationNumber,
    courseId: student.courseId,
  };
}

function StudentForm({ student, courses, fieldErrors, submitting, onSubmit, onCancel }) {
  const [values, setValues] = useState(() => toValues(student));

  function handleChange(event) {
    const { name, value } = event.target;
    setValues((currentValues) => ({ ...currentValues, [name]: value }));
  }

  async function handleSubmit(event) {
    event.preventDefault();
    const { username, ...editableValues } = values;
    const saved = await onSubmit(student ? editableValues : { username, ...editableValues });
    if (saved) {
      setValues(EMPTY_VALUES);
    }
  }

  return (
    <form className={styles.form} onSubmit={handleSubmit} noValidate>
      <h2>{student ? "Editar aluno" : "Novo aluno"}</h2>
      <Field id="student-name" label="Nome" error={fieldErrors.name}>
        <input
          id="student-name"
          name="name"
          value={values.name}
          onChange={handleChange}
          aria-invalid={Boolean(fieldErrors.name)}
        />
      </Field>
      <Field id="student-registration" label="Número de matrícula" error={fieldErrors.registrationNumber}>
        <input
          id="student-registration"
          name="registrationNumber"
          inputMode="numeric"
          value={values.registrationNumber}
          onChange={handleChange}
          aria-invalid={Boolean(fieldErrors.registrationNumber)}
        />
      </Field>
      <Field id="student-course" label="Curso" error={fieldErrors.courseId}>
        <select
          id="student-course"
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
      <Field
        id="student-username"
        label="Usuário"
        error={fieldErrors.username}
        hint={student ? "O usuário não pode ser alterado." : "Exemplo: aluno.maria"}
      >
        <input
          id="student-username"
          name="username"
          autoComplete="off"
          value={values.username}
          onChange={handleChange}
          disabled={Boolean(student)}
          aria-invalid={Boolean(fieldErrors.username)}
        />
      </Field>
      <Field
        id="student-password"
        label={student ? "Nova senha" : "Senha inicial"}
        error={fieldErrors.password}
        hint={student ? KEEP_PASSWORD_HINT : "Mínimo de 8 caracteres."}
      >
        <input
          id="student-password"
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
          {student ? "Salvar alterações" : "Cadastrar aluno"}
        </Button>
        {student && (
          <Button variant="secondary" onClick={onCancel}>
            Cancelar
          </Button>
        )}
      </div>
    </form>
  );
}

export default StudentForm;
