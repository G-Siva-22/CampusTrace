import { useEffect, useState } from 'react'
import EmptyState from '../components/EmptyState'
import Loader from '../components/Loader'
import ReportCard from '../components/ReportCard'
import { getMyReports } from '../api/reports'

export default function MyReportsPage() {
  const [reports, setReports] = useState(null)
  useEffect(() => { getMyReports().then(setReports) }, [])
  if (!reports) return <Loader />
  return (
    <div>
      <h1 className="text-3xl font-black">My Reports</h1>
      <div className="mt-5 grid gap-4 md:grid-cols-3">{reports.map((report) => <ReportCard key={report.id} report={report} />)}</div>
      {!reports.length && <EmptyState title="You have not created reports yet" />}
    </div>
  )
}
