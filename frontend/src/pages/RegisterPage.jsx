import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/useAuth'

export default function RegisterPage() {
  const { register } = useAuth()
  const navigate = useNavigate()
  const [form, setForm] = useState({ name: '', email: '', password: '' })
  const [error, setError] = useState('')

  async function submit(event) {
    event.preventDefault()
    setError('')
    if (!form.email.endsWith('@college.edu')) return setError('Use your @college.edu email.')
    if (form.password.length < 8) return setError('Password must be at least 8 characters.')
    try {
      await register(form)
      navigate('/dashboard')
    } catch (err) {
      setError(err.response?.data?.message || 'Registration failed')
    }
  }

  return (
    <main className="grid min-h-screen place-items-center px-4">
      <form className="card w-full max-w-md p-8" onSubmit={submit}>
        <h1 className="text-3xl font-black text-slate-900">Register</h1>
        <label className="form-field mt-6"><span className="form-label">Name</span><input className="form-input" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} /></label>
        <label className="form-field mt-4"><span className="form-label">College email</span><input className="form-input" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} /></label>
        <label className="form-field mt-4"><span className="form-label">Password</span><input className="form-input" type="password" value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} /></label>
        {error && <p className="mt-3 text-sm text-red-600">{error}</p>}
        <button className="btn-primary mt-6 w-full" type="submit">Create account</button>
        <p className="mt-4 text-center text-sm text-slate-500">Already registered? <Link className="font-bold text-teal-700" to="/login">Login</Link></p>
      </form>
    </main>
  )
}
