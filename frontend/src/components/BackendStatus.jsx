import { useEffect, useState } from 'react'
import { checkBackendHealth } from '../services/healthService'

function BackendStatus() {
  const [status, setStatus] = useState('Checking...')
  const [details, setDetails] = useState(null)

  useEffect(() => {
    const checkConnection = async () => {
      try {
        const data = await checkBackendHealth()

        setStatus('Connected')
        setDetails(data)
      } catch (error) {
        setStatus('Disconnected')
        console.error('Backend connection failed:', error)
      }
    }

    checkConnection()
  }, [])

  return (
    <div className="border-b border-slate-200 bg-white px-4 py-2 text-xs text-[#172B3A] dark:border-slate-800 dark:bg-[#0F172A] dark:text-slate-200">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <span className="font-semibold">
          Backend Status:{' '}
          <span
            className={
              status === 'Connected'
                ? 'text-[#35A58A]'
                : status === 'Disconnected'
                ? 'text-rose-500'
                : 'text-amber-500'
            }
          >
            {status}
          </span>
        </span>
        {details && (
          <span className="font-mono text-[11px] text-[#64748B] dark:text-slate-400">
            {details.application} — {details.message}
          </span>
        )}
      </div>
    </div>
  )
}

export default BackendStatus
