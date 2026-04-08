// src/components/HITLPanel.jsx
import { useState, useEffect } from 'react'
import { AlertTriangle, CheckCircle, XCircle, RefreshCw,
         Calendar, DollarSign, ShieldOff, Clock } from 'lucide-react'
import { getPendingFlags, resolveFlag } from '../api'

const SEVERITY_STYLE = {
  CRITICAL: 'bg-red-500/15 text-red-400 border-red-500/30',
  HIGH:     'bg-orange-500/15 text-orange-400 border-orange-500/30',
  MEDIUM:   'bg-amber-500/15 text-amber-400 border-amber-500/30',
  LOW:      'bg-blue-500/15 text-blue-400 border-blue-500/30',
}

function FlagCard({ flag, onResolve, resolving }) {
  const sevStyle = SEVERITY_STYLE[flag.severity] || SEVERITY_STYLE.MEDIUM

  return (
    <div className="glass p-5 space-y-4">

      {/* Header */}
      <div className="flex items-start justify-between gap-3">
        <div className="flex items-center gap-2.5">
          <div className="w-8 h-8 rounded-lg bg-red-500/15 border border-red-500/25
                          flex items-center justify-center">
            <AlertTriangle size={15} className="text-red-400" />
          </div>
          <div>
            <p className="font-semibold text-slate-100 text-sm font-mono">
              {flag.trackingId}
            </p>
            <p className="text-xs text-slate-500 mt-0.5">
              Flag ID: {flag.id?.slice(0, 8)}
            </p>
          </div>
        </div>
        <span className={`badge border ${sevStyle}`}>
          {flag.severity}
        </span>
      </div>

      {/* Reason */}
      <div className="bg-slate-800/50 rounded-xl px-4 py-3">
        <p className="text-xs text-slate-500 mb-1">Reason</p>
        <p className="text-sm text-slate-300 leading-relaxed">{flag.reason}</p>
      </div>

      {/* Timestamp */}
      <div className="flex items-center gap-1.5 text-xs text-slate-500">
        <Clock size={11} />
        Flagged: {flag.createdAt
          ? new Date(flag.createdAt).toLocaleString('en-IN', { dateStyle: 'medium', timeStyle: 'short' })
          : 'Just now'}
      </div>

      {/* Action buttons */}
      <div className="grid grid-cols-3 gap-2 pt-1">
        <ActionBtn
          icon={<Calendar size={13} />}
          label="Reschedule"
          color="sky"
          onClick={() => onResolve(flag.id, 'RESCHEDULE')}
          disabled={resolving === flag.id}
          loading={resolving === flag.id}
        />
        <ActionBtn
          icon={<DollarSign size={13} />}
          label="Refund"
          color="emerald"
          onClick={() => onResolve(flag.id, 'REFUND')}
          disabled={resolving === flag.id}
          loading={resolving === flag.id}
        />
        <ActionBtn
          icon={<ShieldOff size={13} />}
          label="Dismiss"
          color="slate"
          onClick={() => onResolve(flag.id, 'DISMISS')}
          disabled={resolving === flag.id}
          loading={resolving === flag.id}
        />
      </div>
    </div>
  )
}

function ActionBtn({ icon, label, color, onClick, disabled, loading }) {
  const colors = {
    sky:     'bg-sky-500/15 text-sky-400 border-sky-500/30 hover:bg-sky-500/25',
    emerald: 'bg-emerald-500/15 text-emerald-400 border-emerald-500/30 hover:bg-emerald-500/25',
    slate:   'bg-slate-700/50 text-slate-400 border-slate-600/50 hover:bg-slate-600/50',
  }
  return (
    <button
      onClick={onClick}
      disabled={disabled}
      className={`flex flex-col items-center gap-1.5 px-3 py-2.5 rounded-xl
                  text-xs font-medium border transition-all duration-200
                  disabled:opacity-50 disabled:cursor-not-allowed ${colors[color]}`}
    >
      {loading ? <RefreshCw size={13} className="animate-spin" /> : icon}
      {label}
    </button>
  )
}

function ResolvedBanner({ resolved }) {
  const map = {
    RESCHEDULE: { icon: <CheckCircle size={14} />, text: 'Delivery rescheduled', color: 'text-sky-400' },
    REFUND:     { icon: <CheckCircle size={14} />, text: 'Refund approved',       color: 'text-emerald-400' },
    DISMISS:    { icon: <XCircle    size={14} />, text: 'Flag dismissed',         color: 'text-slate-400' },
  }
  const { icon, text, color } = map[resolved.action] || {}
  return (
    <div className={`flex items-center gap-2 px-4 py-3 rounded-xl
                     bg-slate-800/60 border border-slate-700/50 ${color}`}>
      {icon}
      <span className="text-sm">{text} — {resolved.trackingId}</span>
    </div>
  )
}

export default function HITLPanel() {
  const [flags,    setFlags]    = useState([])
  const [loading,  setLoading]  = useState(false)
  const [resolving,setResolving]= useState(null)  // flagId being resolved
  const [resolved, setResolved] = useState([])    // list of recently resolved
  const [opsName]               = useState('Ops Agent') // CHANGE THIS or add auth

  const fetchFlags = async () => {
    setLoading(true)
    try {
      const data = await getPendingFlags()
      setFlags(data)
    } catch (e) {
      console.error('Failed to fetch flags', e)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    fetchFlags()
    // Poll every 30 seconds for new flags
    const interval = setInterval(fetchFlags, 30_000)
    return () => clearInterval(interval)
  }, [])

  const handleResolve = async (flagId, action) => {
    setResolving(flagId)
    try {
      await resolveFlag(flagId, action, opsName)
      const resolvedFlag = flags.find(f => f.id === flagId)
      setFlags(prev => prev.filter(f => f.id !== flagId))
      setResolved(prev => [
        { ...resolvedFlag, action, resolvedAt: new Date().toISOString() },
        ...prev.slice(0, 4) // keep last 5
      ])
    } catch (e) {
      console.error('Failed to resolve flag', e)
    } finally {
      setResolving(null)
    }
  }

  return (
    <div className="flex flex-col gap-5">

      {/* ── Header ── */}
      <div className="flex items-center justify-between">
        <div>
          <h2 className="font-semibold text-slate-100">Escalation Queue</h2>
          <p className="text-xs text-slate-500 mt-0.5">
            Delay flags requiring human review
          </p>
        </div>
        <button
          onClick={fetchFlags}
          disabled={loading}
          className="flex items-center gap-2 px-4 py-2 rounded-xl text-xs font-medium
                     bg-slate-800 border border-slate-700 text-slate-300
                     hover:border-sky-500/40 transition-all"
        >
          <RefreshCw size={12} className={loading ? 'animate-spin' : ''} />
          Refresh
        </button>
      </div>

      {/* ── Pending flags ── */}
      {loading && flags.length === 0 ? (
        <div className="glass p-8 flex items-center justify-center gap-3 text-slate-500">
          <RefreshCw size={16} className="animate-spin" />
          <span className="text-sm">Loading flags…</span>
        </div>
      ) : flags.length === 0 ? (
        <div className="glass p-10 flex flex-col items-center justify-center gap-3 text-center">
          <div className="w-12 h-12 rounded-2xl bg-emerald-500/10 border border-emerald-500/20
                          flex items-center justify-center">
            <CheckCircle size={22} className="text-emerald-400" />
          </div>
          <p className="text-slate-300 font-medium">All clear!</p>
          <p className="text-slate-500 text-sm">No pending escalations right now.</p>
        </div>
      ) : (
        <div className="space-y-3">
          <p className="text-xs text-slate-500">
            {flags.length} pending {flags.length === 1 ? 'flag' : 'flags'}
          </p>
          {flags.map(flag => (
            <FlagCard
              key={flag.id}
              flag={flag}
              onResolve={handleResolve}
              resolving={resolving}
            />
          ))}
        </div>
      )}

      {/* ── Recently resolved ── */}
      {resolved.length > 0 && (
        <div className="space-y-2">
          <p className="text-xs text-slate-500 font-medium uppercase tracking-wider">
            Recently Resolved
          </p>
          {resolved.map((r, i) => (
            <ResolvedBanner key={i} resolved={r} />
          ))}
        </div>
      )}
    </div>
  )
}
