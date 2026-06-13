import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/useAuth'

export default function LoginPage() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const [form, setForm] = useState({ email: '', password: '' })
  const [error, setError] = useState('')

  async function submit(event) {
    event.preventDefault()
    setError('')
    try {
      await login(form)
      navigate('/dashboard')
    } catch (err) {
      setError(err.response?.data?.message || 'Login failed')
    }
  }

  return (
    <main className="grid min-h-screen place-items-center px-4">
      <form className="card w-full max-w-md p-8" onSubmit={submit}>
        <h1 className="text-3xl font-black text-slate-900">Login</h1>
        <p className="mt-2 text-slate-500">Access your CampusTrace account.</p>
        <label className="form-field mt-6"><span className="form-label">Email</span><input className="form-input" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} /></label>
        <label className="form-field mt-4"><span className="form-label">Password</span><input className="form-input" type="password" value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} /></label>
        {error && <p className="mt-3 text-sm text-red-600">{error}</p>}
        <button className="btn-primary mt-6 w-full" type="submit">Login</button>
        <p className="mt-4 text-center text-sm text-slate-500">New here? <Link className="font-bold text-teal-700" to="/register">Register</Link></p>
      </form>
    </main>
  )
}
