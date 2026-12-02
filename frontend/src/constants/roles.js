export const ROLES = {
  STUDENT: "STUDENT",
  PROFESSOR: "PROFESSOR",
  SECRETARY: "SECRETARY",
};

export const ROLE_LABELS = {
  [ROLES.STUDENT]: "Aluno",
  [ROLES.PROFESSOR]: "Professor",
  [ROLES.SECRETARY]: "Secretaria",
};

export const HOME_PATH_BY_ROLE = {
  [ROLES.STUDENT]: "/matricula",
  [ROLES.PROFESSOR]: "/turmas",
  [ROLES.SECRETARY]: "/curriculos",
};
