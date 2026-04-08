// src/components/ChatPanel.jsx
import { useState, useRef, useEffect } from 'react'
import { Send, Trash2, Bot, User, Zap } from 'lucide-react'
import { useStreamingChat } from '../hooks/useStreamingChat'

const QUICK_PROMPTS = [
  'Where is my package?',
  'Will my order be delayed?',
  'What is your refund policy?',
  'Reschedule my delivery',
]

export default function ChatPanel() {
  const { messages, streaming, send, clearChat } = useStreamingChat()
  const [input, setInput]     = useState('')
  const bottomRef             = useRef(null)
  const inputRef              = useRef(null)

  // Auto-scroll to bottom when messages update
  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: 'smooth' })
  }, [messages])

  const handleSend = () => {
    if (!input.trim()) return
    send(input.trim())
    setInput('')
    inputRef.current?.focus()
  }

  const handleKey = (e) => {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault()
      handleSend()
    }
  }

  return (
    <div className="flex flex-col h-full">

      {/* ── Header ── */}
      <div className="flex items-center justify-between px-6 py-4 border-b border-slate-700/50">
        <div className="flex items-center gap-3">
          <div className="w-9 h-9 rounded-xl bg-gradient-to-br from-sky-500 to-indigo-600
                          flex items-center justify-center shadow-lg shadow-sky-500/20">
            <Bot size={18} className="text-white" />
          </div>
          <div>
            <p className="font-semibold text-slate-100 text-sm">TrackMind AI</p>
            <div className="flex items-center gap-1.5">
              <div className="pulse-dot" />
              <span className="text-xs text-slate-400">Online</span>
            </div>
          </div>
        </div>
        <button
          onClick={clearChat}
          className="p-2 rounded-lg hover:bg-slate-700/50 text-slate-500
                     hover:text-slate-300 transition-all"
          title="Clear conversation"
        >
          <Trash2 size={16} />
        </button>
      </div>

      {/* ── Messages ── */}
      <div className="flex-1 overflow-y-auto px-6 py-4 space-y-4">

        {/* Welcome state */}
        {messages.length === 0 && (
          <div className="flex flex-col items-center justify-center h-full gap-6 py-10">
            <div className="w-16 h-16 rounded-2xl bg-gradient-to-br from-sky-500/20 to-indigo-600/20
                            border border-sky-500/20 flex items-center justify-center">
              <Bot size={32} className="text-sky-400" />
            </div>
            <div className="text-center">
              <p className="text-slate-200 font-semibold text-lg">How can I help you today?</p>
              <p className="text-slate-500 text-sm mt-1">Ask about your delivery, ETA, or policies</p>
            </div>

            {/* Quick prompts */}
            <div className="grid grid-cols-2 gap-2 w-full max-w-sm">
              {QUICK_PROMPTS.map((p) => (
                <button
                  key={p}
                  onClick={() => { send(p); }}
                  className="px-3 py-2.5 rounded-xl text-xs text-slate-300 text-left
                             bg-slate-800/60 border border-slate-700/50
                             hover:border-sky-500/40 hover:bg-slate-700/50
                             transition-all duration-200"
                >
                  <Zap size={10} className="inline mr-1 text-sky-400" />
                  {p}
                </button>
              ))}
            </div>
          </div>
        )}

        {/* Message list */}
        {messages.map((msg) => (
          <div
            key={msg.id}
            className={`flex gap-2.5 ${msg.role === 'user' ? 'flex-row-reverse' : 'flex-row'}`}
          >
            {/* Avatar */}
            <div className={`w-7 h-7 rounded-full flex-shrink-0 flex items-center justify-center
                             ${msg.role === 'user'
                               ? 'bg-indigo-600'
                               : 'bg-gradient-to-br from-sky-500 to-indigo-600'}`}>
              {msg.role === 'user'
                ? <User size={13} className="text-white" />
                : <Bot  size={13} className="text-white" />}
            </div>

            {/* Bubble */}
            <div className={msg.role === 'user' ? 'bubble-user' : 'bubble-agent'}>
              {msg.text
                ? <p className="whitespace-pre-wrap leading-relaxed">
                    {msg.text}
                    {msg.streaming && <span className="typing-cursor" />}
                  </p>
                : <span className="typing-cursor text-sky-400" />
              }
            </div>
          </div>
        ))}

        <div ref={bottomRef} />
      </div>

      {/* ── Input ── */}
      <div className="px-6 py-4 border-t border-slate-700/50">
        <div className="flex gap-3 items-end">
          <textarea
            ref={inputRef}
            rows={1}
            value={input}
            onChange={(e) => setInput(e.target.value)}
            onKeyDown={handleKey}
            placeholder="Ask about your delivery…"
            disabled={streaming}
            className="input-field resize-none leading-relaxed disabled:opacity-50"
            style={{ maxHeight: '120px' }}
          />
          <button
            onClick={handleSend}
            disabled={!input.trim() || streaming}
            className="btn-primary flex-shrink-0 p-3 disabled:opacity-40
                       disabled:cursor-not-allowed disabled:transform-none"
          >
            <Send size={16} />
          </button>
        </div>
        <p className="text-xs text-slate-600 mt-2 text-center">
          Press Enter to send · Shift+Enter for new line
        </p>
      </div>
    </div>
  )
}
