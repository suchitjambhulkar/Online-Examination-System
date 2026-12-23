import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import api, { errorText } from '../api'

function useResults(url) {
  const [data, setData] = useState(null)
  const [error, setError] = useState('')
  useEffect(() => {
    api.get(url).then((r) => setData(r.data)).catch((e) => setError(errorText(e)))
  }, [url])
  return [data, error]
}

const Status = ({ passed }) => (
  <span className={`badge ${passed ? 'text-bg-success' : 'text-bg-danger'}`}>{passed ? 'Pass' : 'Fail'}</span>
)

export function ResultList() {
  const [results, error] = useResults('/student/results')
  const [search, setSearch] = useState('')
  if (error) return <div className="alert alert-danger">{error}</div>
  if (!results) return <div className="spinner-border" role="status" />
  return (
    <>
      <h2>My results</h2>
      <input className="form-control my-3" placeholder="Search by exam" value={search}
        onChange={(e) => setSearch(e.target.value)} />
      <div className="table-responsive">
        <table className="table table-striped bg-white">
          <thead><tr><th>Exam</th><th>Marks</th><th>Percentage</th><th>Status</th><th></th></tr></thead>
          <tbody>
            {results.filter((r) => r.examTitle.toLowerCase().includes(search.toLowerCase())).map((r) => (
              <tr key={r.id}>
                <td>{r.examTitle}</td><td>{r.obtainedMarks}/{r.totalMarks}</td><td>{r.percentage}%</td>
                <td><Status passed={r.passed} /></td><td><Link to={`/results/${r.id}`}>View</Link></td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </>
  )
}

export function ResultDetail() {
  const { id } = useParams()
  const [result, error] = useResults(`/student/results/${id}`)
  if (error) return <div className="alert alert-danger">{error}</div>
  if (!result) return <div className="spinner-border" role="status" />
  return (
    <div className="card card-body text-center">
      <h2>{result.examTitle}</h2>
      <p className="display-4">{result.percentage}%</p>
      <p>{result.obtainedMarks} of {result.totalMarks} marks <Status passed={result.passed} /></p>
      <p className="text-muted">Submitted {new Date(result.submittedAt).toLocaleString()}</p>
      <Link to="/results">All results</Link>
    </div>
  )
}
