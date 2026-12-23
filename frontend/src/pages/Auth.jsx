import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import api, { errorText } from '../api'

export default function Auth({ register }) {
  const [form, setForm] = useState({ name: '', email: '', password: '' })
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const navigate = useNavigate()

  async function submit(e) {
    e.preventDefault()
    setBusy(true)
    setError('')
    try {
      const { data } = await api.post(register ? '/auth/register' : '/auth/login', form)
      localStorage.setItem('user', JSON.stringify(data))
      navigate('/exams')
    } catch (err) {
      setError(errorText(err))
      setBusy(false)
    }
  }

  const field = (name, label, type, extra) => (
    <div className="mb-3">
      <label className="form-label" htmlFor={name}>{label}</label>
      <input id={name} type={type} className="form-control" required value={form[name]}
        onChange={(e) => setForm({ ...form, [name]: e.target.value })} {...extra} />
    </div>
  )

  return (
    <div className="container py-5" style={{ maxWidth: 420 }}>
      <form className="card card-body" onSubmit={submit}>
        <h2 className="mb-3">{register ? 'Student registration' : 'Log in'}</h2>
        {error && <div className="alert alert-danger">{error}</div>}
        {register && field('name', 'Name', 'text', { maxLength: 100 })}
        {field('email', 'Email', 'email')}
        {field('password', 'Password', 'password', register ? { minLength: 8, maxLength: 72 } : {})}
        <button className="btn btn-primary" disabled={busy}>{busy ? 'Please wait…' : 'Submit'}</button>
        <Link className="mt-3" to={register ? '/login' : '/register'}>
          {register ? 'Already registered? Log in' : 'New student? Register'}
        </Link>
      </form>
    </div>
  )
}
