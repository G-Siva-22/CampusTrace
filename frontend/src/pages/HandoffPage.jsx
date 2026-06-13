import { useEffect, useState } from 'react'
import { useParams } from 'react-router-dom'
import { getHandoff, resolveHandoff } from '../api/handoffs'
import Badge from '../components/Badge'
import Loader from '../components/Loader'

export default function HandoffPage() {
  const { id } = useParams()
  const [handoff, setHandoff] = useState(null)
  const [form, setForm] = useState({ agreedLocation: '', agreedTime: '' })
  const [done, setDone] = useState(false)

  useEffect(() => { getHandoff(id).then(setHandoff) }, [id])

  async function submit(event) {
    event.preventDefault()
    setHandoff(await resolveHandoff(id, form))
    setDone(true)
  }

  if (!handoff) return <Loader />
  return (
    <div>
      {done && <div className="confetti mb-5 rounded-xl border border-green-200 bg-green-50 p-5 font-bold text-green-800">Completed. Finder earned +10 karma.</div>}
      <h1 className="text-3xl font-black">Handoff</h1>
      <Badge value={handoff.status} />
      <section className="mt-5 grid gap-4 md:grid-cols-2">
        {[handoff.match.lostReport, handoff.match.foundReport].map((report) => <article className="card p-5" key={report.id}><Badge value={report.type} /><h2 className="mt-3 text-xl font-bold">{report.title}</h2><p className="text-slate-600">{report.locationName}</p></article>)}
      </section>
      <form className="card mt-5 grid max-w-xl gap-4 p-5" onSubmit={submit}>
        <input className="form-input" required placeholder="Agreed location" value={form.agreedLocation} onChange={(e) => setForm({ ...form, agreedLocation: e.target.value })} />
        <input className="form-input" required type="datetime-local" value={form.agreedTime} onChange={(e) => setForm({ ...form, agreedTime: e.target.value })} />
        <button className="btn-primary" type="submit">Mark as Completed</button>
      </form>
    </div>
  )
}
