import { useEffect, useMemo, useState } from 'react'
import api, { unwrap } from '../api/axios'
import Loader from '../components/Loader'
import { useAuth } from '../context/useAuth'

export default function ProfilePage() {
  const { user } = useAuth()
  const [profile, setProfile] = useState(null)
  useEffect(() => { api.get(`/users/${user.id}/profile`).then(unwrap).then(setProfile) }, [user.id])
  const badge = useMemo(() => {
    const points = profile?.karmaPoints || 0
    if (points >= 30) return 'Good Samaritan'
    if (points >= 10) return 'Helper'
    return 'New Member'
  }, [profile])
  if (!profile) return <Loader />
  return (
    <div className="card mx-auto max-w-2xl p-6">
      <div className="flex items-center gap-4">
        <div className="grid h-20 w-20 place-items-center rounded-full bg-teal-700 text-2xl font-black text-white">{profile.name.split(' ').map((p) => p[0]).join('').slice(0, 2)}</div>
        <div><h1 className="text-3xl font-black">{profile.name}</h1><p className="text-slate-500">{badge}</p></div>
      </div>
      <section className="mt-6 grid gap-4 sm:grid-cols-3">
        <div><p className="text-sm text-slate-500">Karma Points</p><strong className="text-3xl">{profile.karmaPoints}</strong></div>
        <div><p className="text-sm text-slate-500">Reports Created</p><strong className="text-3xl">{profile.reportsCreated}</strong></div>
        <div><p className="text-sm text-slate-500">Items Resolved</p><strong className="text-3xl">{profile.resolvedCount}</strong></div>
      </section>
    </div>
  )
}
