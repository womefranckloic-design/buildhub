import { openDB } from "idb";
import * as anomaliesApi from "../api/anomalies";

/**
 * Implemente le besoin BF-22 du rapport de conception : la saisie d'une
 * anomalie de chantier ne doit pas attendre une connexion reseau. Les
 * signalements effectues hors-ligne (ou suite a une erreur reseau) sont mis
 * en file d'attente dans IndexedDB, puis synchronises automatiquement des
 * que la connexion revient.
 *
 * Portee assumee : seul le signalement d'anomalie est mis en file (c'est le
 * cas d'usage terrain documente), pas l'ensemble de l'application.
 */

const DB_NAME = "buildhub-offline";
const STORE = "anomalies-en-attente";

let dbPromise = null;
function getDb() {
  if (!dbPromise) {
    dbPromise = openDB(DB_NAME, 1, {
      upgrade(db) {
        db.createObjectStore(STORE, { keyPath: "idLocal" });
      },
    });
  }
  return dbPromise;
}

const listeners = new Set();

function notifierListeners() {
  listerAnomaliesEnAttente().then((items) => listeners.forEach((cb) => cb(items)));
}

export function onFileAttenteChange(callback) {
  listeners.add(callback);
  return () => listeners.delete(callback);
}

export async function ajouterAnomalieEnAttente(payload) {
  const db = await getDb();
  const idLocal = `local-${Date.now()}-${Math.random().toString(36).slice(2, 8)}`;
  await db.put(STORE, { idLocal, payload, dateCreationLocale: new Date().toISOString() });
  notifierListeners();
  return idLocal;
}

export async function listerAnomaliesEnAttente() {
  const db = await getDb();
  return db.getAll(STORE);
}

export async function retirerAnomalieEnAttente(idLocal) {
  const db = await getDb();
  await db.delete(STORE, idLocal);
  notifierListeners();
}

/**
 * Tente d'envoyer chaque anomalie en attente au serveur. Appelee au retour
 * de connexion (evenement "online") et peut aussi etre declenchee manuellement.
 */
export async function synchroniserFileAttente() {
  const items = await listerAnomaliesEnAttente();
  for (const item of items) {
    try {
      await anomaliesApi.signalerAnomalie(item.payload);
      await retirerAnomalieEnAttente(item.idLocal);
    } catch {
      // Le serveur reste injoignable ou la requete echoue encore : on la garde
      // en file et on reessaiera au prochain retour de connexion.
      break;
    }
  }
}

if (typeof window !== "undefined") {
  window.addEventListener("online", () => {
    synchroniserFileAttente();
  });
}
