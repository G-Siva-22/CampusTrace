import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { claimMatch } from '../api/matches'
import { getReport, getReportMatches, updateReportStatus } from '../api/reports'
import Badge from '../components/Badge'
import Loader from '../components/Loader'
import MatchCard from '../components/MatchCard'
import { useAuth } from '../context/useAuth'

export default function ReportDetailPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const { user } = useAuth()
  const [report, setReport] = useState(null)
  const [matches, setMatches] = useState([])

  useEffect(() => {
    Promise.all([getReport(id), getReportMatches(id)]).then(([r, m]) => {
      setReport(r)
      setMatches(m)
    })
  }, [id])

  async function handleClaim(matchId) {
    const handoff = await claimMatch(matchId)
    navigate(`/handoffs/${handoff.id}`)
  }

  async function markResolved() {
    setReport(await updateReportStatus(id, 'RESOLVED'))
  }

  if (!report) return <Loader />
  const owner = user?.id === report.userId

  return (
    <div className="grid gap-6 lg:grid-cols-[1fr_360px]">
      <section className="card p-6">
        <div className="flex flex-wrap gap-2"><Badge value={report.type} /><Badge value={report.status} /><Badge value={report.category} /></div>
        <h1 className="mt-4 text-3xl font-black">{report.title}</h1>
        <p className="mt-3 text-slate-600">{report.description}</p>
        {report.photoUrls?.length > 0 && (
          <div className="mt-5 grid gap-3 sm:grid-cols-2">
            {report.photoUrls.map((url) => (
              <img
                alt={report.title}
                className="h-56 w-full rounded-xl object-cover"
                key={url}
                src={`http://localhost:8080${url}`}
              />
            ))}
          </div>
        )}
        <dl className="mt-6 grid gap-4 sm:grid-cols-2">
          <div><dt className="text-sm text-slate-500">Location</dt><dd className="font-semibold">{report.locationName}</dd></div>
          <div><dt className="text-sm text-slate-500">Item time</dt><dd className="font-semibold">{new Date(report.itemTime).toLocaleString()}</dd></div>
          <div><dt className="text-sm text-slate-500">Held by security</dt><dd className="font-semibold">{report.heldBySecurity ? 'Yes' : 'No'}</dd></div>
          <div><dt className="text-sm text-slate-500">Reporter</dt><dd className="font-semibold">{report.reporterName}</dd></div>
        </dl>
        {owner && <div className="mt-6 flex gap-3"><button className="btn-primary" onClick={markResolved}>Mark Resolved</button><button className="btn-secondary" type="button">Delete</button></div>}
      </section>
      <aside>
        <h2 className="mb-4 text-xl font-black">Possible Matches</h2>
        <div className="grid gap-4">{matches.map((match) => <MatchCard key={match.id} match={match} onClaim={handleClaim} />)}</div>
      </aside>
    </div>
  )
}
