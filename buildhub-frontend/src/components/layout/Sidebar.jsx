import { NavLink } from "react-router-dom";
import { useTranslation } from "react-i18next";
import { FolderGit2, Bell, LogOut, HardHat } from "lucide-react";
import { useAuth } from "../../context/AuthContext";
import { ROLE_LABELS } from "../../utils/format";
import Avatar from "../ui/Avatar";
import LanguageSwitcher from "../ui/LanguageSwitcher";

export default function Sidebar() {
  const { utilisateur, logout } = useAuth();
  const { t } = useTranslation();
  const nomComplet = utilisateur ? `${utilisateur.prenom} ${utilisateur.nom}` : "";

  const navItems = [
    { to: "/projets", label: t("commun.projets"), icon: FolderGit2 },
    { to: "/notifications", label: t("commun.notifications"), icon: Bell },
  ];

  return (
    <aside className="flex h-screen w-64 shrink-0 flex-col border-r border-blueprint-900/10 bg-blueprint-900 text-paper-100">
      <div className="flex items-center justify-between px-5 py-5">
        <div className="flex items-center gap-2">
          <HardHat className="h-6 w-6 text-amber-500" strokeWidth={2} />
          <span className="font-display text-lg font-semibold tracking-tight">BuildHub</span>
        </div>
        <LanguageSwitcher />
      </div>

      <nav className="mt-4 flex-1 space-y-1 px-3">
        {navItems.map(({ to, label, icon: Icon }) => (
          <NavLink
            key={to}
            to={to}
            className={({ isActive }) =>
              `flex items-center gap-3 rounded-md px-3 py-2 text-sm font-medium transition-colors ${
                isActive
                  ? "bg-blueprint-700 text-white"
                  : "text-blueprint-100/70 hover:bg-blueprint-800 hover:text-white"
              }`
            }
          >
            <Icon className="h-4 w-4" />
            {label}
          </NavLink>
        ))}
      </nav>

      <div className="border-t border-white/10 px-4 py-4">
        <div className="flex items-center gap-3">
          <Avatar nom={nomComplet} />
          <div className="min-w-0 flex-1">
            <p className="truncate text-sm font-medium text-white">{nomComplet}</p>
            <p className="truncate text-xs text-blueprint-300">
              {ROLE_LABELS[utilisateur?.role] || utilisateur?.role}
            </p>
          </div>
          <button
            onClick={logout}
            title={t("commun.deconnexion")}
            className="rounded p-1.5 text-blueprint-300 hover:bg-blueprint-800 hover:text-white"
          >
            <LogOut className="h-4 w-4" />
          </button>
        </div>
      </div>
    </aside>
  );
}
