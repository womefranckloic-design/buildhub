import { useEffect, useState } from "react";
import { useTranslation } from "react-i18next";
import toast from "react-hot-toast";
import { Bell, BellOff } from "lucide-react";
import * as notificationsApi from "../api/notifications";
import { extractErrorMessage } from "../api/client";
import { PageSpinner } from "../components/ui/Spinner";
import EmptyState from "../components/ui/EmptyState";
import BackButton from "../components/ui/BackButton";
import { formatRelatif } from "../utils/format";

export default function NotificationsPage() {
  const [notifications, setNotifications] = useState(null);
  const { t } = useTranslation();

  function charger() {
    notificationsApi.mesNotifications().then(setNotifications).catch((err) => toast.error(extractErrorMessage(err)));
  }

  useEffect(() => {
    charger();
  }, []);

  async function handleMarquerLue(id) {
    try {
      await notificationsApi.marquerCommeLue(id);
      charger();
    } catch (err) {
      toast.error(extractErrorMessage(err));
    }
  }

  if (!notifications) return <PageSpinner label="Chargement des notifications" />;

  return (
    <div>
      <BackButton to="/projets" label="Tous les projets" className="mb-2" />
      <div className="mb-6">
        <p className="eyebrow">{t("notifications.sousTitre")}</p>
        <h1 className="text-2xl font-semibold">{t("notifications.titre")}</h1>
      </div>

      {notifications.length === 0 ? (
        <EmptyState icon={BellOff} title={t("notifications.aucune")} description={t("notifications.aJour")} />
      ) : (
        <div className="card divide-y divide-ink-900/10">
          {notifications.map((n) => (
            <button
              key={n.id}
              onClick={() => !n.lu && handleMarquerLue(n.id)}
              className={`flex w-full items-start gap-3 px-5 py-4 text-left transition-colors ${
                n.lu ? "opacity-60" : "bg-blueprint-100/30 hover:bg-blueprint-100/50"
              }`}
            >
              <Bell className={`mt-0.5 h-4 w-4 shrink-0 ${n.lu ? "text-ink-500" : "text-amber-500"}`} />
              <div className="flex-1">
                <p className="text-sm text-ink-900">{n.contenu}</p>
                <p className="mt-1 text-xs text-ink-500">{formatRelatif(n.dateEnvoi)}</p>
              </div>
              {!n.lu && <span className="mt-1 h-2 w-2 shrink-0 rounded-full bg-amber-500" />}
            </button>
          ))}
        </div>
      )}
    </div>
  );
}
