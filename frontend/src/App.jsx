import { Navigate, NavLink, Route, Routes, useNavigate } from 'react-router-dom'
import { getUser } from './api'
import Auth from './pages/Auth'
import Exams from './pages/Exams'
import TakeExam from './pages/TakeExam'
import { ResultDetail, ResultList } from './pages/Results'

function Student({ children }) {
  const navigate = useNavigate()
  const user = getUser()
  if (!user) return <Navigate to="/login" replace />
  const logout = () => { localStorage.removeItem('user'); navigate('/login') }
  if (user.role !== 'STUDENT') {
    return (
      <div className="container py-5">
        <div className="alert alert-info">Admin pages are not built yet. Use Postman for admin tasks.</div>
        <button className="btn btn-secondary" onClick={logout}>Log out</button>
      </div>
    )
  }
  return (
    <div className="layout">
      <nav className="sidebar nav nav-pills flex-column p-3">
        <span className="text-white fw-bold mb-3">{user.name}</span>
        <NavLink className="nav-link" to="/exams">Available exams</NavLink>
        <NavLink className="nav-link" to="/results">My results</NavLink>
        <button className="nav-link btn btn-link" onClick={logout}>Log out</button>
      </nav>
      <main className="content">{children}</main>
    </div>
  )
}

function Home() {
  return (
    <div className="container py-5 text-center">
      <h1>Online Examination System</h1>
      <p className="lead">Take timed exams and see your results instantly.</p>
      <NavLink className="btn btn-primary me-2" to={getUser() ? '/exams' : '/login'}>
        {getUser() ? 'Dashboard' : 'Log in'}
      </NavLink>
      {!getUser() && <NavLink className="btn btn-outline-primary" to="/register">Register</NavLink>}
    </div>
  )
}

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<Home />} />
      <Route path="/login" element={<Auth key="login" />} />
      <Route path="/register" element={<Auth key="register" register />} />
      <Route path="/exams" element={<Student><Exams /></Student>} />
      <Route path="/exams/:examId" element={<Student><TakeExam /></Student>} />
      <Route path="/results" element={<Student><ResultList /></Student>} />
      <Route path="/results/:id" element={<Student><ResultDetail /></Student>} />
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}
