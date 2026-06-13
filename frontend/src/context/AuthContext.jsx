import { useMemo, useState } from 'react'
import * as authApi from '../api/auth'
import { AuthContext } from './AuthStore'

export function AuthProvider({ children }) {
  const [token, setToken] = useState(() => localStorage.getItem('campustrace_token'))
  const [user, setUser] = useState(() => {
    const stored = localStorage.getItem('campustrace_user')
    return stored ? JSON.parse(stored) : null
  })

  async function login(payload) {
    const data = await authApi.login({ ...payload, email: payload.email.trim().toLowerCase() })
    localStorage.setItem('campustrace_token', data.token)
    localStorage.setItem('campustrace_user', JSON.stringify(data.user))
    setToken(data.token)
    setUser(data.user)
    return data.user
  }

  async function register(payload) {
    const data = await authApi.register({ ...payload, email: payload.email.trim().toLowerCase() })
    localStorage.setItem('campustrace_token', data.token)
    localStorage.setItem('campustrace_user', JSON.stringify(data.user))
    setToken(data.token)
    setUser(data.user)
    return data.user
  }

  function logout() {
    localStorage.removeItem('campustrace_token')
    localStorage.removeItem('campustrace_user')
    setToken(null)
    setUser(null)
  }

  const value = useMemo(
    () => ({ user, token, login, register, logout, isAuthenticated: Boolean(token) }),
    [user, token],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}
