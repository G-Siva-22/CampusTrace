import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import EmptyState from '../components/EmptyState'
import Loader from '../components/Loader'
import ReportCard from '../components/ReportCard'
import { getReports } from '../api/reports'

const categories = ['', 'ID_CARD', 'WALLET', 'KEYS', 'ELECTRONICS', 'BAG', 'CLOTHING', 'OTHER']
const statuses = ['', 'OPEN', 'MATCHED', 'RESOLVED', 'EXPIRED']

export default function ReportsPage() {
  const [params, setParams] = useState({ keyword: '', type: '', category: '', status: '', page: 0, size: 9 })
  const [data, setData] = useState(null)

  useEffect(() => {
    getReports(Object.fromEntries(Object.entries(params).filter(([, v]) => v !== ''))).then(setData)
  }, [params])

  if (!data) return <Loader />

  return (
    <div>
      <div className="flex flex-wrap items-center justify-between gap-3"><h1 className="text-3xl font-black">Reports</h1><Link className="btn-primary" to="/reports/create">+ Report an Item</Link></div>
      <section className="card mt-5 grid gap-3 p-4 md:grid-cols-4">
        <input className="form-input" placeholder="Search title or description" value={params.keyword} onChange={(e) => setParams({ ...params, keyword: e.target.value, page: 0 })} />
        <select className="form-input" value={params.type} onChange={(e) => setParams({ ...params, type: e.target.value, page: 0 })}><option value="">All types</option><option>LOST</option><option>FOUND</option></select>
        <select className="form-input" value={params.category} onChange={(e) => setParams({ ...params, category: e.target.value, page: 0 })}>{categories.map((c) => <option key={c} value={c}>{c || 'All categories'}</option>)}</select>
        <select className="form-input" value={params.status} onChange={(e) => setParams({ ...params, status: e.target.value, page: 0 })}>{statuses.map((s) => <option key={s} value={s}>{s || 'All statuses'}</option>)}</select>
      </section>
      <section className="mt-5 grid gap-4 md:grid-cols-3">{data.content.map((report) => <ReportCard key={report.id} report={report} />)}</section>
      {!data.content.length && <EmptyState title="No reports match your filters" />}
      <div className="mt-6 flex justify-center gap-3"><button className="btn-secondary" disabled={params.page === 0} onClick={() => setParams({ ...params, page: params.page - 1 })}>Previous</button><button className="btn-secondary" disabled={data.last} onClick={() => setParams({ ...params, page: params.page + 1 })}>Next</button></div>
    </div>
  )
}
