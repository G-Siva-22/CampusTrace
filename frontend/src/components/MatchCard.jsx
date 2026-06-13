import Badge from './Badge'

export default function MatchCard({ match, onClaim }) {
  const score = Number(match.score)
  const opposing = match.opposingReport || match.foundReport || match.lostReport
  return (
    <article className="card p-5">
      <div className="flex flex-wrap items-start justify-between gap-3">
        <div>
          <div className="mb-2 flex gap-2">
            <Badge value={match.confidence} />
            <Badge value={match.status} />
          </div>
          <h3 className="font-bold text-slate-900">{opposing?.title}</h3>
          <p className="text-sm text-slate-500">{opposing?.locationName} · {new Date(opposing?.itemTime).toLocaleString()}</p>
        </div>
        <strong className={score >= 80 ? 'text-green-700' : 'text-amber-700'}>{score.toFixed(0)}%</strong>
      </div>
      <div className="mt-4 h-2 rounded-full bg-slate-100">
        <div className={`h-2 rounded-full ${score >= 80 ? 'bg-green-500' : 'bg-amber-500'}`} style={{ width: `${Math.min(score, 100)}%` }} />
      </div>
      {onClaim && match.status === 'PENDING' && (
        <button className="btn-primary mt-4" type="button" onClick={() => onClaim(match.id)}>Claim Match</button>
      )}
    </article>
  )
}
