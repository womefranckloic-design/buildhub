import { initiales } from "../../utils/format";

const PALETTE = ["#1F4368", "#3E7CB1", "#C87F1E", "#3E8C5A", "#C1443A", "#6B7280"];

function hashCode(str = "") {
  let hash = 0;
  for (let i = 0; i < str.length; i++) hash = str.charCodeAt(i) + ((hash << 5) - hash);
  return Math.abs(hash);
}

export default function Avatar({ nom, size = "md" }) {
  const bg = PALETTE[hashCode(nom) % PALETTE.length];
  const sizeClasses = size === "sm" ? "h-6 w-6 text-[10px]" : "h-9 w-9 text-xs";
  return (
    <span
      className={`inline-flex ${sizeClasses} shrink-0 items-center justify-center rounded-full font-mono font-semibold text-white`}
      style={{ backgroundColor: bg }}
      title={nom}
    >
      {initiales(nom)}
    </span>
  );
}
