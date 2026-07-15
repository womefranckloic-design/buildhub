import { motion } from "framer-motion";

/**
 * Fait apparaitre son contenu en fondu + leger glissement vertical des qu'il
 * entre dans le viewport. `delay` permet de creer des apparitions en cascade
 * pour des listes de cartes (ex. delay={i * 0.08}).
 */
export default function Reveal({ children, delay = 0, y = 18, className = "" }) {
  return (
    <motion.div
      className={className}
      initial={{ opacity: 0, y }}
      whileInView={{ opacity: 1, y: 0 }}
      viewport={{ once: true, margin: "-60px" }}
      transition={{ duration: 0.5, delay, ease: [0.22, 1, 0.36, 1] }}
    >
      {children}
    </motion.div>
  );
}
