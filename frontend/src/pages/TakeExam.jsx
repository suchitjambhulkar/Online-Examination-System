import { useEffect, useRef, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import api, { errorText } from '../api'

export default function TakeExam() {
  const { examId } = useParams()
  const navigate = useNavigate()
  const [exam, setExam] = useState(null)
  const [attempt, setAttempt] = useState(null)
  const [answers, setAnswers] = useState({})
  const [index, setIndex] = useState(0)
  const [seconds, setSeconds] = useState(0)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const saving = useRef(Promise.resolve())
  const submitting = useRef(false)

  useEffect(() => {
    api.get(`/student/exams/${examId}`).then((r) => setExam(r.data)).catch((e) => setError(errorText(e)))
  }, [examId])

  async function start() {
    setBusy(true)
    setError('')
    try {
      const { data } = await api.post(`/student/exams/${examId}/start`)
      setAnswers(Object.fromEntries(data.questions.map((q) => [q.id, q.selectedOptionId])))
      setSeconds(data.remainingSeconds)
      setAttempt({ ...data, deadline: Date.now() + data.remainingSeconds * 1000 })
    } catch (e) {
      setError(errorText(e))
    }
    setBusy(false)
  }

  async function submit() {
    if (submitting.current) return
    submitting.current = true
    setBusy(true)
    try {
      await saving.current
      const { data } = await api.post(`/student/attempts/${attempt.attemptId}/submit`)
      navigate(`/results/${data.id}`, { replace: true })
    } catch (e) {
      if (e.response?.status === 409) return navigate('/results', { replace: true })
      setError(errorText(e))
      submitting.current = false
      setBusy(false)
    }
  }

  useEffect(() => {
    if (!attempt) return
    const id = setInterval(() => {
      const left = Math.max(0, Math.ceil((attempt.deadline - Date.now()) / 1000))
      setSeconds(left)
      if (left === 0) {
        clearInterval(id)
        submit()
      }
    }, 500)
    return () => clearInterval(id)
  }, [attempt])

  function choose(questionId, optionId) {
    setAnswers((a) => ({ ...a, [questionId]: optionId }))
    saving.current = saving.current
      .then(() => api.post(`/student/attempts/${attempt.attemptId}/answers`, { questionId, optionId }))
      .then(() => setError(''))
      .catch((e) => {
        setAnswers((a) => ({ ...a, [questionId]: null }))
        setError(`Answer not saved. Select it again. ${errorText(e)}`)
      })
  }

  const alert = error && <div className="alert alert-danger">{error}</div>
  if (!exam) return alert || <div className="spinner-border" role="status" />

  if (!attempt) {
    return (
      <div className="card card-body">
        {alert}
        <h2>{exam.title}</h2>
        <ul>
          <li>Duration: {exam.durationMinutes} minutes. The server controls the timer.</li>
          <li>Total marks: {exam.totalMarks}. Passing marks: {exam.passingMarks}.</li>
          <li>You get one attempt. Answers save as you select them.</li>
          <li>The exam submits automatically when time ends.</li>
        </ul>
        <button className="btn btn-primary" disabled={busy} onClick={start}>Start or resume exam</button>
      </div>
    )
  }

  const question = attempt.questions[index]
  return (
    <>
      <div className="d-flex justify-content-between align-items-center mb-3">
        <h3>{attempt.title}</h3>
        <span className="timer badge text-bg-dark">
          {Math.floor(seconds / 60)}:{String(seconds % 60).padStart(2, '0')}
        </span>
      </div>
      {alert}
      <div className="d-flex flex-wrap gap-2 mb-3">
        {attempt.questions.map((q, i) => (
          <button key={q.id} onClick={() => setIndex(i)}
            className={`btn ${answers[q.id] ? 'btn-success' : 'btn-outline-secondary'} ${i === index ? 'border-3 border-primary' : ''}`}>
            {i + 1}
          </button>
        ))}
      </div>
      <div className="card card-body">
        <h5>{index + 1}. {question.text} <small className="text-muted">({question.marks} marks)</small></h5>
        {question.options.map((o) => (
          <label className="form-check border rounded p-2 ps-5 my-1" key={o.id}>
            <input type="radio" className="form-check-input" name={`q${question.id}`} disabled={busy || seconds === 0}
              checked={answers[question.id] === o.id} onChange={() => choose(question.id, o.id)} />
            {o.text}
          </label>
        ))}
      </div>
      <div className="d-flex gap-2 mt-3">
        <button className="btn btn-outline-primary" disabled={index === 0} onClick={() => setIndex(index - 1)}>Previous</button>
        <button className="btn btn-outline-primary" disabled={index === attempt.questions.length - 1}
          onClick={() => setIndex(index + 1)}>Next</button>
        <button className="btn btn-danger ms-auto" disabled={busy}
          onClick={() => window.confirm('Submit the exam? You cannot change answers afterwards.') && submit()}>
          Submit exam
        </button>
      </div>
    </>
  )
}
