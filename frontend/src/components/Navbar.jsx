import { NavLink, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/useAuth'

const nav = [
  ['Dashboard', '/dashboard'],
  ['Reports', '/reports'],
  ['My Reports', '/my-reports'],
  ['Matches', '/matches'],
  ['Profile', '/profile'],
]

export default function Navbar() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  function signOut() {
    logout()
    navigate('/login')
  }

  return (
    <header className="border-b border-slate-200 bg-white">
      <div className="mx-auto flex max-w-6xl flex-wrap items-center justify-between gap-4 px-4 py-4">
        <NavLink to="/dashboard" className="text-xl font-black text-teal-800">CampusTrace</NavLink>
        <nav className="flex flex-wrap items-center gap-2 text-sm font-semibold text-slate-600">
          {nav.map(([label, to]) => (
            <NavLink key={to} to={to} className={({ isActive }) => `rounded-lg px-3 py-2 ${isActive ? 'bg-teal-50 text-teal-800' : 'hover:bg-slate-100'}`}>
              {label}
            </NavLink>
          ))}
          {user?.role === 'ADMIN' && <NavLink to="/admin" className="rounded-lg px-3 py-2 hover:bg-slate-100">Admin</NavLink>}
        </nav>
        <button className="btn-secondary" type="button" onClick={signOut}>Logout</button>
      </div>
    </header>
  )
}
