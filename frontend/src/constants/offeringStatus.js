export const OFFERING_STATUS_LABELS = {
  OPEN: "Inscrições abertas",
  ACTIVE: "Ativa",
  CANCELLED: "Cancelada",
};

const OFFERING_STATUS_TONES = {
  OPEN: "info",
  ACTIVE: "success",
  CANCELLED: "danger",
};

export const FULL_OFFERING_LABEL = "Lotada";
const FULL_OFFERING_TONE = "warning";

function isFull(offering) {
  return offering.status === "OPEN" && offering.vacancies === 0;
}

export function offeringStatusLabel(offering) {
  return isFull(offering) ? FULL_OFFERING_LABEL : OFFERING_STATUS_LABELS[offering.status];
}

export function offeringStatusTone(offering) {
  return isFull(offering) ? FULL_OFFERING_TONE : OFFERING_STATUS_TONES[offering.status];
}
