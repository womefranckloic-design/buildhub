import { useNavigate } from "react-router-dom";
import { motion } from "framer-motion";
import { ArrowLeft } from "lucide-react";

/**
 * Bouton retour coherent utilise sur toutes les pages internes de l'application.
 * Par defaut, revient a la page precedente dans l'historique du navigateur
 * (navigate(-1)) ; passer `to` pour forcer une destination fixe (utile quand
 * la page peut aussi etre atteinte directement via une URL partagee).
 */
export default function BackButton({ to, label = "Retour", className = "" }) {
  const navigate = useNavigate();

  function handleClick() {
    if (to) {
      navigate(to);
    } else {
      navigate(-1);
    }
  }

  return (
    <motion.button
      onClick={handleClick}
      whileHover={{ x: -3 }}
      transition={{ duration: 0.15 }}
      className={`inline-flex items-center gap-1.5 text-xs font-medium text-blueprint-500 hover:text-blueprint-700 ${className}`}
    >
      <ArrowLeft className="h-3.5 w-3.5" />
      {label}
    </motion.button>
  );
}
