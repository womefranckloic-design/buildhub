import { motion } from "framer-motion";

const COLOR_STYLES = {
  blueprint: "border-blueprint-600 text-blueprint-700",
  amber: "border-amber-600 text-amber-600",
  green: "border-signal-green text-signal-green",
  red: "border-signal-red text-signal-red",
};

/**
 * Badge de statut inspire des tampons de validation utilises par les
 * controleurs techniques sur les documents de chantier : bordure epaisse,
 * legere rotation, typographie mono en capitales espacees. L'apparition
 * mime un tampon qui s'abat sur le papier (echelle + rotation exagerees
 * qui se relachent).
 */
export default function StatusStamp({ label, color = "blueprint", className = "" }) {
  const style = COLOR_STYLES[color] || COLOR_STYLES.blueprint;
  return (
    <motion.span
      initial={{ opacity: 0, scale: 1.8, rotate: -14 }}
      animate={{ opacity: 1, scale: 1, rotate: -2 }}
      transition={{ type: "spring", stiffness: 420, damping: 18 }}
      className={`inline-flex items-center rounded-sm border-2 px-2 py-0.5
                  font-mono text-[11px] font-semibold uppercase tracking-widest
                  ${style} ${className}`}
    >
      {label}
    </motion.span>
  );
}
