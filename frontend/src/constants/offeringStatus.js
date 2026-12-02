export const OFFERING_STATUS_LABELS = {
  OPEN: "Inscrições abertas",
  ACTIVE: "Ativa",
  CANCELLED: "Cancelada",
};

export const FULL_OFFERING_LABEL = "Lotada";

export function offeringStatusLabel(offering) {
  if (offering.status === "OPEN" && offering.vacancies === 0) {
    return FULL_OFFERING_LABEL;
  }
  return OFFERING_STATUS_LABELS[offering.status];
}
