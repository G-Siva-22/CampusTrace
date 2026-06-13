import { Link } from 'react-router-dom'
import Badge from './Badge'

function timeAgo(value) {
  const diff = Date.now() - new Date(value).getTime()
  const hours = Math.max(1, Math.floor(diff / 36e5))
  return hours < 24 ? `${hours}h ago` : `${Math.floor(hours / 24)}d ago`
}

export default function ReportCard({ report }) {
  return (
    <Link to={`/reports/${report.id}`} className="card block p-5 transition hover:-translate-y-0.5 hover:shadow-md">
      <div className="mb-3 flex flex-wrap gap-2">
        <Badge value={report.type} />
        <Badge value={report.status} />
        <Badge value={report.category} />
      </div>
      <h3 className="text-lg font-bold text-slate-900">{report.title}</h3>
      <p className="mt-2 line-clamp-2 text-sm text-slate-600">{report.description}</p>
      <div className="mt-4 flex flex-wrap justify-between gap-3 text-sm text-slate-500">
        <span>{report.locationName}</span>
        <span>{timeAgo(report.createdAt)}</span>
      </div>
    </Link>
  )
}
