// src/App.jsx
import { useState } from 'react'
import { Truck, MessageSquare, Search, AlertTriangle, LayoutDashboard } from 'lucide-react'
import ChatPanel    from './components/ChatPanel'
import OrderTracker from './components/OrderTracker'
import HITLPanel    from './components/HITLPanel'

// ── Sidebar nav items ────────────────────────────────────────────
const CUSTOMER_TABS = [
  { id: 'chat',   label: 'AI Assistant',    icon: MessageSquare },
  { id: 'track',  label: 'Track Order',     icon: Search },
]
const OPS_TABS = [
  { id: 'hitl',   label: 'Escalations',     icon: AlertTriangle },
]

// ── Background grid decoration ───────────────────────────────────
function GridBg() {
  return (
    <div className="fixed inset-0 pointer-events-none overflow-hidden" style={{ zIndex: 0 }}>
      {/* Radial glow */}
      <div className="absolute top-0 left-1/3 w-[600px] h-[600px] rounded-full opacity-10"
           style={{ background: 'radial-gradient(circle, #0ea5e9 0%, transparent 70%)' }} />
      <div className="absolute bottom-0 right-1/4 w-[400px] h-[400px] rounded-full opacity-8"
           style={{ background: 'radial-gradient(circle, #6366f1 0%, transparent 70%)' }} />
      {/* Dot grid */}
      <div className="absolute inset-0 opacity-[0.03]"
           style={{
             backgroundImage: 'radial-gradient(circle, #94a3b8 1px, transparent 1px)',
             backgroundSize: '32px 32px',
           }} />
    </div>
  )
}

// ── Sidebar ───────────────────────────────────────────────────────
function Sidebar({ mode, setMode, activeTab, setActiveTab }) {
  const tabs = mode === 'customer' ? CUSTOMER_TABS : OPS_TABS

  return (
    <aside className="w-60 flex-shrink-0 flex flex-col gap-2 p-4"
           style={{ position: 'relative', zIndex: 1 }}>

      {/* Logo */}
      <div className="flex items-center gap-3 px-3 py-4 mb-2">
        <div className="w-9 h-9 rounded-xl bg-gradient-to-br from-sky-500 to-indigo-600
                        flex items-center justify-center shadow-lg shadow-sky-500/20">
          <Truck size={18} className="text-white" />
        </div>
        <div>
          <p className="font-bold text-slate-100 text-sm tracking-tight">TrackMind</p>
          <p className="text-xs text-slate-500">AI Delivery Intelligence</p>
        </div>
      </div>

      {/* Mode toggle */}
      <div className="flex rounded-xl overflow-hidden border border-slate-700/60 mb-3">
        {['customer', 'ops'].map(m => (
          <button
            key={m}
            onClick={() => { setMode(m); setActiveTab(m === 'customer' ? 'chat' : 'hitl') }}
            className={`flex-1 py-2 text-xs font-medium transition-all capitalize
                        ${mode === m
                          ? 'bg-sky-600 text-white'
                          : 'bg-slate-800/60 text-slate-400 hover:text-slate-200'}`}
          >
            {m === 'customer' ? 'Customer' : 'Ops Team'}
          </button>
        ))}
      </div>

      {/* Nav */}
      <nav className="flex flex-col gap-1">
        {tabs.map(({ id, label, icon: Icon }) => (
          <button
            key={id}
            onClick={() => setActiveTab(id)}
            className={`flex items-center gap-3 px-4 py-3 rounded-xl text-sm font-medium
                        transition-all duration-200 text-left
                        ${activeTab === id
                          ? 'bg-sky-500/15 text-sky-400 border border-sky-500/25'
                          : 'text-slate-400 hover:bg-slate-800/60 hover:text-slate-200'}`}
          >
            <Icon size={16} />
            {label}
          </button>
        ))}
      </nav>

      {/* Footer */}
      <div className="mt-auto px-3">
        <div className="glass px-4 py-3 text-xs text-slate-500 space-y-1">
          <p className="flex items-center gap-1.5">
            <span className="pulse-dot" /> AI engine online
          </p>
          <p>Groq · LangChain4j</p>
          <p>Milvus · MongoDB</p>
        </div>
      </div>
    </aside>
  )
}

// ── Main ──────────────────────────────────────────────────────────
export default function App() {
  const [mode,      setMode]      = useState('customer')
  const [activeTab, setActiveTab] = useState('chat')

  const renderContent = () => {
    switch (activeTab) {
      case 'chat':  return <ChatPanel />
      case 'track': return (
        <div className="p-6 overflow-y-auto h-full">
          <h1 className="text-xl font-bold text-slate-100 mb-1">Track Your Order</h1>
          <p className="text-sm text-slate-500 mb-6">
            Enter your tracking ID or phone number to see live delivery status
          </p>
          <OrderTracker />
        </div>
      )
      case 'hitl': return (
        <div className="p-6 overflow-y-auto h-full">
          <div className="flex items-center gap-3 mb-6">
            <div className="w-9 h-9 rounded-xl bg-red-500/15 border border-red-500/25
                            flex items-center justify-center">
              <LayoutDashboard size={16} className="text-red-400" />
            </div>
            <div>
              <h1 className="text-xl font-bold text-slate-100">Ops Dashboard</h1>
              <p className="text-sm text-slate-500">
                Review and resolve AI-flagged delivery escalations
              </p>
            </div>
          </div>
          <HITLPanel />
        </div>
      )
      default: return null
    }
  }

  return (
    <div className="flex h-screen overflow-hidden" style={{ position: 'relative' }}>
      <GridBg />

      <Sidebar
        mode={mode}
        setMode={setMode}
        activeTab={activeTab}
        setActiveTab={setActiveTab}
      />

      {/* Main content */}
      <main className="flex-1 overflow-hidden" style={{ position: 'relative', zIndex: 1 }}>
        <div className="h-full glass m-3 ml-0 overflow-hidden flex flex-col">
          {renderContent()}
        </div>
      </main>
    </div>
  )
}
