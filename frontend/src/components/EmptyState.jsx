export default function EmptyState({ title = 'Nothing here yet', action }) {
  return (
    <div className="rounded-xl border border-dashed border-slate-300 bg-white p-8 text-center">
      <p className="text-lg font-semibold text-slate-800">{title}</p>
      {action && <div className="mt-4">{action}</div>}
    </div>
  )
}
