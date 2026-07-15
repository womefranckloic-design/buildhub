export default function EmptyState({ icon: Icon, title, description, action }) {
  return (
    <div className="flex flex-col items-center justify-center rounded-lg border border-dashed border-ink-900/15 bg-white/60 px-6 py-14 text-center">
      {Icon && <Icon className="mb-3 h-8 w-8 text-blueprint-300" strokeWidth={1.5} />}
      <h3 className="font-display text-base font-semibold text-blueprint-900">{title}</h3>
      {description && <p className="mt-1 max-w-sm text-sm text-ink-500">{description}</p>}
      {action && <div className="mt-4">{action}</div>}
    </div>
  );
}
