import { useEffect, useState } from 'react'

function App() {
  const [status, setStatus] = useState('Checking connection…')

  useEffect(() => {
    const controller = new AbortController()
    async function checkBackend() {
      try {
        const response = await fetch('/api/health', { signal: controller.signal })
        if (!response.ok) throw new Error('Backend unavailable')
        const data = await response.json()
        if (data.status !== 'UP') throw new Error('Backend unavailable')
        setStatus('Connected')
      } catch {
        if (!controller.signal.aborted) setStatus('Offline — start the backend and refresh.')
      }
    }
    void checkBackend()
    return () => controller.abort()
  }, [])

  return (
    <main className="flex min-h-screen items-center justify-center bg-emerald-50 px-6 py-12 text-slate-900">
      <section className="w-full max-w-xl rounded-3xl bg-white p-8 shadow-sm sm:p-12">
        <p className="text-sm font-semibold uppercase tracking-widest text-emerald-700">
          Let the giving begin
        </p>
        <h1 className="mt-4 text-5xl font-bold tracking-tight">Secret Santa</h1>
        <p className="mt-5 text-lg leading-relaxed text-slate-600">
          A little mystery. A thoughtful gift. A reason to smile.
        </p>
        <p role="status" className="mt-8 rounded-xl bg-emerald-50 p-4 text-sm text-emerald-900">
          Backend: {status}
        </p>
      </section>
    </main>
  )
}

export default App
