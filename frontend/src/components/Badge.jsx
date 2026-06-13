const styles = {
  OPEN: 'bg-blue-50 text-blue-700',
  MATCHED: 'bg-amber-50 text-amber-700',
  RESOLVED: 'bg-green-50 text-green-700',
  EXPIRED: 'bg-slate-100 text-slate-600',
  LOST: 'bg-rose-50 text-rose-700',
  FOUND: 'bg-teal-50 text-teal-700',
  PENDING: 'bg-amber-50 text-amber-700',
  CLAIMED: 'bg-purple-50 text-purple-700',
  REJECTED: 'bg-red-50 text-red-700',
  COMPLETED: 'bg-green-50 text-green-700',
  STRONG: 'bg-green-50 text-green-700',
  POSSIBLE: 'bg-amber-50 text-amber-700',
}

export default function Badge({ value }) {
  return (
    <span className={`inline-flex rounded-full px-2.5 py-1 text-xs font-bold ${styles[value] || 'bg-slate-100 text-slate-700'}`}>
      {String(value).replaceAll('_', ' ')}
    </span>
  )
}
