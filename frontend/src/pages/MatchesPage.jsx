import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { claimMatch, getMatches } from '../api/matches'
import EmptyState from '../components/EmptyState'
import Loader from '../components/Loader'
import MatchCard from '../components/MatchCard'

export default function MatchesPage() {
  const navigate = useNavigate()
  const [matches, setMatches] = useState(null)
  useEffect(() => { getMatches().then(setMatches) }, [])
  async function handleClaim(id) {
    const handoff = await claimMatch(id)
    navigate(`/handoffs/${handoff.id}`)
  }
  if (!matches) return <Loader />
  return (
    <div>
      <h1 className="text-3xl font-black">Matches</h1>
      <div className="mt-5 grid gap-4 md:grid-cols-2">{matches.map((match) => <MatchCard key={match.id} match={match} onClaim={handleClaim} />)}</div>
      {!matches.length && <EmptyState title="No matches yet" />}
    </div>
  )
}
