import { Loader2 } from "lucide-react";

export default function Spinner({ className = "" }) {
  return <Loader2 className={`animate-spin text-blueprint-500 ${className}`} />;
}

export function PageSpinner({ label = "Chargement..." }) {
  return (
    <div className="flex h-full min-h-[240px] flex-col items-center justify-center gap-3 text-ink-500">
      <Spinner className="h-6 w-6" />
      <p className="font-mono text-xs uppercase tracking-widest">{label}</p>
    </div>
  );
}
