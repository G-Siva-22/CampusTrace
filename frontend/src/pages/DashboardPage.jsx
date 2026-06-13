import { useEffect, useMemo, useState } from 'react'
import { Link } from 'react-router-dom'
import EmptyState from '../components/EmptyState'
import CampusMap from '../components/CampusMap'
import Loader from '../components/Loader'
import ReportCard from '../components/ReportCard'
import { getMatches } from '../api/matches'
import { getMyReports, getReports } from '../api/reports'
import { useAuth } from '../context/useAuth'

export default function DashboardPage() {
  const { user } = useAuth()
  const [reports, setReports] = useState([])
  const [mapReports, setMapReports] = useState([])
  const [matches, setMatches] = useState([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    Promise.all([getMyReports(), getMatches(), getReports({ size: 100 })]).then(([myReports, myMatches, allReports]) => {
      setReports(myReports)
      setMatches(myMatches)
      setMapReports(allReports.content || [])
      setLoading(false)
    })
  }, [])

  const stats = useMemo(() => ({
    open: reports.filter((r) => r.status === 'OPEN' || r.status === 'MATCHED').length,
    matches: matches.filter((m) => m.status === 'PENDING').length,
    resolved: reports.filter((r) => r.status === 'RESOLVED').length,
  }), [reports, matches])

  if (loading) return <Loader />

  return (
    <div>
      <section className="card p-6">
        <p className="text-sm font-bold uppercase tracking-wide text-teal-700">Welcome back</p>
        <h1 className="mt-2 text-3xl font-black text-slate-900">{user?.name}</h1>
        <p className="mt-1 text-slate-500">Karma score: <strong>{user?.karmaPoints}</strong></p>
      </section>
      <section className="mt-6 grid gap-4 md:grid-cols-3">
        {Object.entries({ 'My Open Reports': stats.open, 'Matches Awaiting': stats.matches, 'Items Resolved': stats.resolved }).map(([label, value]) => (
          <div className="card p-5" key={label}><p className="text-sm text-slate-500">{label}</p><strong className="text-3xl text-slate-900">{value}</strong></div>
        ))}
      </section>
      <section className="card mt-6 p-5">
        <div className="mb-4 flex items-center justify-between">
          <div>
            <h2 className="text-2xl font-black">Campus map</h2>
            <p className="text-sm text-slate-500">Pins show recent lost and found reports by campus location.</p>
          </div>
        </div>
        <CampusMap reports={mapReports} />
      </section>
      <div className="mt-8 flex items-center justify-between"><h2 className="text-2xl font-black">Recent activity</h2><Link className="btn-primary" to="/reports/create">+ Report an Item</Link></div>
      <div className="mt-4 grid gap-4 md:grid-cols-2">{reports.slice(0, 5).map((report) => <ReportCard key={report.id} report={report} />)}</div>
      {!reports.length && <EmptyState title="No reports yet" action={<Link className="btn-primary" to="/reports/create">Create report</Link>} />}
    </div>
  )
}
