import { format, formatDistanceToNow } from "date-fns";
import { fr } from "date-fns/locale";

export function formatDate(iso) {
  if (!iso) return "—";
  return format(new Date(iso), "d MMM yyyy 'à' HH:mm", { locale: fr });
}

export function formatDateCourt(iso) {
  if (!iso) return "—";
  return format(new Date(iso), "d MMM yyyy", { locale: fr });
}

export function formatRelatif(iso) {
  if (!iso) return "—";
  return formatDistanceToNow(new Date(iso), { addSuffix: true, locale: fr });
}

export function formatTaille(octets) {
  if (!octets && octets !== 0) return "—";
  if (octets < 1024) return `${octets} o`;
  if (octets < 1024 * 1024) return `${(octets / 1024).toFixed(1)} Ko`;
  return `${(octets / (1024 * 1024)).toFixed(1)} Mo`;
}

export const ROLE_LABELS = {
  ARCHITECTE: "Architecte",
  INGENIEUR_CHEF_PROJET: "Ingénieur / Chef de projet",
  CHEF_CHANTIER: "Chef de chantier",
  CONTROLEUR_TECHNIQUE: "Contrôleur technique",
  MAITRE_OUVRAGE: "Maître d'ouvrage",
  SOUS_TRAITANT: "Sous-traitant / Fournisseur",
  ADMINISTRATEUR: "Administrateur",
};

export const STATUT_PROJET_LABELS = {
  ACTIF: "Actif",
  ARCHIVE: "Archivé",
  SUSPENDU: "Suspendu",
};

export const TYPE_FICHIER_LABELS = {
  DWG: "DWG (AutoCAD)",
  IFC: "IFC (BIM)",
  RVT: "RVT (Revit)",
  PDF: "PDF",
  DXF: "DXF",
  AUTRE: "Autre",
};

export const STATUT_REVISION_LABELS = {
  PROPOSEE: "Proposée",
  EN_REVUE: "En revue",
  APPROUVEE: "Approuvée",
  REJETEE: "Rejetée",
  FUSIONNEE: "Fusionnée",
};

export const STATUT_REVISION_COLORS = {
  PROPOSEE: "blueprint",
  EN_REVUE: "amber",
  APPROUVEE: "green",
  REJETEE: "red",
  FUSIONNEE: "green",
};

export const STATUT_ANOMALIE_LABELS = {
  OUVERTE: "Ouverte",
  ASSIGNEE: "Assignée",
  EN_COURS: "En cours",
  CLOTUREE: "Clôturée",
};

export const STATUT_ANOMALIE_COLORS = {
  OUVERTE: "red",
  ASSIGNEE: "amber",
  EN_COURS: "blueprint",
  CLOTUREE: "green",
};

export const PRIORITE_LABELS = {
  BASSE: "Basse",
  MOYENNE: "Moyenne",
  HAUTE: "Haute",
  CRITIQUE: "Critique",
};

export const PRIORITE_COLORS = {
  BASSE: "blueprint",
  MOYENNE: "amber",
  HAUTE: "amber",
  CRITIQUE: "red",
};

export const STATUT_TACHE_LABELS = {
  A_FAIRE: "À faire",
  EN_COURS: "En cours",
  TERMINEE: "Terminée",
};

export function initiales(nomComplet) {
  if (!nomComplet) return "?";
  return nomComplet
    .split(" ")
    .filter(Boolean)
    .slice(0, 2)
    .map((s) => s[0].toUpperCase())
    .join("");
}
