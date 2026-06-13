import { useEffect, useState } from 'react'
import { adminUpdateReportStatus, getAdminReports, getAdminStats } from '../api/reports'
import Badge from '../components/Badge'
import Loader from '../components/Loader'

export default function AdminPage() {
  const [stats, setStats] = useState(null)
  const [reports, setReports] = useState(null)
  const [status, setStatus] = useState('')

  useEffect(() => { getAdminStats().then(setStats) }, [])
  useEffect(() => { getAdminReports({ status }).then(setReports) }, [status])

  async function changeStatus(id, nextStatus) {
    await adminUpdateReportStatus(id, nextStatus)
    setReports(await getAdminReports({ status }))
    setStats(await getAdminStats())
  }

  if (!stats || !reports) return <Loader />
  return (
    <div>
      <h1 className="text-3xl font-black">Admin</h1>
      <section className="mt-5 grid gap-4 md:grid-cols-4">
        <div className="card p-4"><p>Total</p><strong className="text-2xl">{stats.totalReports}</strong></div>
        <div className="card p-4"><p>Open</p><strong className="text-2xl">{stats.openReports}</strong></div>
        <div className="card p-4"><p>Resolved</p><strong className="text-2xl">{stats.resolvedReports}</strong></div>
        <div className="card p-4"><p>Match Rate</p><strong className="text-2xl">{Math.round(stats.matchRate * 100)}%</strong></div>
      </section>
      <select className="form-input mt-6 max-w-xs" value={status} onChange={(e) => setStatus(e.target.value)}><option value="">All statuses</option><option>OPEN</option><option>MATCHED</option><option>RESOLVED</option><option>EXPIRED</option></select>
      <div className="card mt-4 overflow-x-auto">
        <table className="w-full text-left text-sm">
          <thead className="bg-slate-50"><tr><th className="p-3">Title</th><th>Status</th><th>Type</th><th>Location</th><th>Change</th></tr></thead>
          <tbody>{reports.content.map((report) => <tr className="border-t border-slate-100" key={report.id}><td className="p-3 font-semibold">{report.title}</td><td><Badge value={report.status} /></td><td>{report.type}</td><td>{report.locationName}</td><td><select className="form-input my-2 max-w-36" value={report.status} onChange={(e) => changeStatus(report.id, e.target.value)}><option>OPEN</option><option>MATCHED</option><option>RESOLVED</option><option>EXPIRED</option></select></td></tr>)}</tbody>
        </table>
      </div>
    </div>
  )
}
