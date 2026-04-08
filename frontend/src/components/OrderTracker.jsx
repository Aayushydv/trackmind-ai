// src/components/OrderTracker.jsx
import { useState } from 'react'
import { Search, Package, Truck, MapPin, CheckCircle, Clock, AlertTriangle, RefreshCw } from 'lucide-react'
import { getOrderByTracking, getOrdersByPhone } from '../api'

// Map order status to stepper step index
const STATUS_STEP = {
  PLACED:            0,
  IN_TRANSIT:        1,
  OUT_FOR_DELIVERY:  2,
  DELIVERED:         3,
  DELAYED:           1, // stays at IN_TRANSIT but shows warning
  RESCHEDULED:       1,
  RETURNED:          0,
}

const STEPS = [
  { label: 'Order Placed',       icon: Package,   desc: 'Your order has been confirmed' },
  { label: 'In Transit',         icon: Truck,     desc: 'On the way to your city' },
  { label: 'Out for Delivery',   icon: MapPin,    desc: 'Your driver is nearby' },
  { label: 'Delivered',          icon: CheckCircle, desc: 'Package delivered successfully' },
]

function StatusBadge({ status }) {
  const map = {
    IN_TRANSIT:        { cls: 'badge-transit',   label: 'In Transit' },
    OUT_FOR_DELIVERY:  { cls: 'badge-outfor',    label: 'Out for Delivery' },
    DELIVERED:         { cls: 'badge-delivered', label: 'Delivered' },
    DELAYED:           { cls: 'badge-delayed',   label: 'Delayed' },
    PLACED:            { cls: 'badge-placed',    label: 'Placed' },
    RESCHEDULED:       { cls: 'badge-transit',   label: 'Rescheduled' },
  }
  const { cls, label } = map[status] || { cls: 'badge-placed', label: status }
  return <span className={`badge ${cls}`}>{label}</span>
}

function StepBar({ currentStep, isDelayed }) {
  return (
    <div className="relative flex items-start justify-between mt-6 mb-2">
      {/* connecting line */}
      <div className="absolute top-5 left-0 right-0 h-0.5 bg-slate-700" />
      <div
        className="absolute top-5 left-0 h-0.5 bg-gradient-to-r from-sky-500 to-indigo-500
                   transition-all duration-700"
        style={{ width: `${(currentStep / (STEPS.length - 1)) * 100}%` }}
      />

      {STEPS.map((step, idx) => {
        const Icon     = step.icon
        const done     = idx < currentStep
        const active   = idx === currentStep
        const delayHere = isDelayed && active

        return (
          <div key={step.label} className="relative flex flex-col items-center gap-2 z-10"
               style={{ width: `${100 / STEPS.length}%` }}>

            {/* Circle */}
            <div className={`w-10 h-10 rounded-full flex items-center justify-center
                             transition-all duration-500 border-2
                             ${done
                               ? 'bg-indigo-600 border-indigo-600'
                               : active && !delayHere
                               ? 'bg-sky-500 border-sky-400 shadow-lg shadow-sky-500/30'
                               : delayHere
                               ? 'bg-red-500/20 border-red-500 shadow-lg shadow-red-500/30'
                               : 'bg-slate-800 border-slate-600'}`}>
              {delayHere
                ? <AlertTriangle size={16} className="text-red-400" />
                : <Icon size={16} className={done || active ? 'text-white' : 'text-slate-500'} />
              }
            </div>

            {/* Label */}
            <div className="text-center px-1">
              <p className={`text-xs font-medium leading-tight
                             ${done || active ? 'text-slate-200' : 'text-slate-500'}`}>
                {step.label}
              </p>
              {active && (
                <p className="text-xs text-slate-500 mt-0.5 leading-tight hidden sm:block">
                  {step.desc}
                </p>
              )}
            </div>
          </div>
        )
      })}
    </div>
  )
}

export default function OrderTracker() {
  const [query,   setQuery]   = useState('')
  const [order,   setOrder]   = useState(null)
  const [loading, setLoading] = useState(false)
  const [error,   setError]   = useState('')

  const search = async () => {
    if (!query.trim()) return
    setLoading(true)
    setError('')
    setOrder(null)

    try {
      // Try tracking ID first (starts with TRK), then phone number
      let result
      if (query.toUpperCase().startsWith('TRK')) {
        result = await getOrderByTracking(query.trim().toUpperCase())
        setOrder(result)
      } else {
        const list = await getOrdersByPhone(query.trim())
        if (list.length === 0) throw new Error('No orders found')
        setOrder(list[0]) // show first order; user can chat to pick a specific one
      }
    } catch (e) {
      setError('No order found. Check your tracking ID or phone number.')
    } finally {
      setLoading(false)
    }
  }

  const currentStep = order ? (STATUS_STEP[order.status] ?? 0) : 0
  const isDelayed   = order?.status === 'DELAYED'

  return (
    <div className="flex flex-col gap-5">

      {/* ── Search bar ── */}
      <div className="glass p-5">
        <p className="text-sm text-slate-400 mb-3 font-medium">
          Track by Tracking ID or Phone Number
        </p>
        <div className="flex gap-3">
          <input
            value={query}
            onChange={e => setQuery(e.target.value)}
            onKeyDown={e => e.key === 'Enter' && search()}
            placeholder="TRK00001234 or 9999999999"
            className="input-field font-mono text-sm"
          />
          <button
            onClick={search}
            disabled={loading}
            className="btn-primary flex-shrink-0 px-4"
          >
            {loading
              ? <RefreshCw size={16} className="animate-spin" />
              : <Search size={16} />}
          </button>
        </div>
        {error && (
          <p className="text-xs text-red-400 mt-2 flex items-center gap-1">
            <AlertTriangle size={12} /> {error}
          </p>
        )}
      </div>

      {/* ── Order card ── */}
      {order && (
        <div className="glass p-6 space-y-5">

          {/* Top row */}
          <div className="flex items-start justify-between gap-4">
            <div>
              <p className="text-xs text-slate-500 font-mono mb-1">{order.trackingId}</p>
              <p className="font-semibold text-slate-100 text-base leading-snug">{order.item}</p>
            </div>
            <StatusBadge status={order.status} />
          </div>

          {/* Delay warning banner */}
          {isDelayed && (
            <div className="flex items-center gap-3 px-4 py-3 rounded-xl
                            bg-red-500/10 border border-red-500/25">
              <AlertTriangle size={16} className="text-red-400 flex-shrink-0" />
              <p className="text-xs text-red-300">
                Delayed by approximately {order.delayMinutes} minutes.
                Our team has been notified. Check the chat assistant for details.
              </p>
            </div>
          )}

          {/* Stepper */}
          <StepBar currentStep={currentStep} isDelayed={isDelayed} />

          {/* Details grid */}
          <div className="grid grid-cols-2 gap-3 pt-2">
            {[
              { label: 'From',    value: order.sourceHub },
              { label: 'To',      value: order.destHub },
              { label: 'Driver',  value: order.assignedDriver || '—' },
              { label: 'Est. Delivery', value: order.estimatedDelivery || '—',
                highlight: isDelayed },
            ].map(({ label, value, highlight }) => (
              <div key={label} className="bg-slate-800/50 rounded-xl px-4 py-3">
                <p className="text-xs text-slate-500 mb-1">{label}</p>
                <p className={`text-sm font-medium ${highlight ? 'text-red-400' : 'text-slate-200'}`}>
                  {highlight && <Clock size={11} className="inline mr-1" />}
                  {value}
                </p>
              </div>
            ))}
          </div>
        </div>
      )}
    </div>
  )
}
