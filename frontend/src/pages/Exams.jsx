import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import api, { errorText } from '../api'

export default function Exams() {
  const [exams, setExams] = useState(null)
  const [search, setSearch] = useState('')
  const [error, setError] = useState('')

  useEffect(() => {
    api.get('/student/exams').then((r) => setExams(r.data)).catch((e) => setError(errorText(e)))
  }, [])

  if (error) return <div className="alert alert-danger">{error}</div>
  if (!exams) return <div className="spinner-border" role="status" />
  const shown = exams.filter((e) => e.title.toLowerCase().includes(search.toLowerCase()))

  return (
    <>
      <h2>Available exams</h2>
      <input className="form-control my-3" placeholder="Search exams" value={search}
        onChange={(e) => setSearch(e.target.value)} />
      {shown.length === 0 && <p>No exams found.</p>}
      <div className="row g-3">
        {shown.map((exam) => (
          <div className="col-md-4" key={exam.id}>
            <div className="card card-body h-100">
              <h5>{exam.title}</h5>
              <p>{exam.description}</p>
              <p className="text-muted">{exam.durationMinutes} min · {exam.totalMarks} marks</p>
              <Link className="btn btn-primary mt-auto" to={`/exams/${exam.id}`}>View instructions</Link>
            </div>
          </div>
        ))}
      </div>
    </>
  )
}
