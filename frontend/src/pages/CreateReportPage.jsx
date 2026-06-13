import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { createReportWithPhotos } from '../api/reports'

export default function CreateReportPage() {
  const navigate = useNavigate()
  const [matchCount, setMatchCount] = useState(null)
  const [form, setForm] = useState({ type: 'LOST', title: '', description: '', category: 'ID_CARD', locationName: '', itemTime: '', heldBySecurity: false })
  const [photos, setPhotos] = useState([])

  async function submit(event) {
    event.preventDefault()
    const report = await createReportWithPhotos({ ...form, itemTime: form.itemTime }, photos)
    setMatchCount(report.matchesFound || 0)
    setTimeout(() => navigate(`/reports/${report.id}`), 800)
  }

  return (
    <form className="card mx-auto max-w-2xl p-6" onSubmit={submit}>
      <h1 className="text-3xl font-black">Create report</h1>
      {matchCount !== null && <p className="mt-4 rounded-lg bg-green-50 p-3 text-green-700">Report created! {matchCount} possible matches found.</p>}
      <div className="mt-6 grid gap-4">
        <div className="flex gap-2">{['LOST', 'FOUND'].map((type) => <button key={type} type="button" className={form.type === type ? 'btn-primary' : 'btn-secondary'} onClick={() => setForm({ ...form, type })}>{type}</button>)}</div>
        <input className="form-input" required placeholder="Title" value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} />
        <textarea className="form-input" required rows="5" placeholder="Description" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} />
        <select className="form-input" value={form.category} onChange={(e) => setForm({ ...form, category: e.target.value })}>{['ID_CARD', 'WALLET', 'KEYS', 'ELECTRONICS', 'BAG', 'CLOTHING', 'OTHER'].map((c) => <option key={c}>{c}</option>)}</select>
        <input className="form-input" required placeholder="Location" value={form.locationName} onChange={(e) => setForm({ ...form, locationName: e.target.value })} />
        <input className="form-input" required type="datetime-local" value={form.itemTime} onChange={(e) => setForm({ ...form, itemTime: e.target.value })} />
        <label className="form-field">
          <span className="form-label">Photos</span>
          <input className="form-input" type="file" accept="image/*" multiple onChange={(e) => setPhotos([...e.target.files])} />
        </label>
        {photos.length > 0 && <p className="text-sm text-slate-500">{photos.length} image{photos.length > 1 ? 's' : ''} selected</p>}
        <label className="flex items-center gap-2 text-sm font-semibold"><input type="checkbox" checked={form.heldBySecurity} onChange={(e) => setForm({ ...form, heldBySecurity: e.target.checked })} /> Held by security?</label>
        <button className="btn-primary" type="submit">Submit report</button>
      </div>
    </form>
  )
}
