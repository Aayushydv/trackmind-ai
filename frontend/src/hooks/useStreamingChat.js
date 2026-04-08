// src/hooks/useStreamingChat.js
import { useState, useCallback, useRef } from 'react'
import { streamMessage } from '../api'

/**
 * Custom hook for SSE streaming chat
 * Manages message history, streaming state, and session ID
 */
export function useStreamingChat() {
  const [messages, setMessages]   = useState([])
  const [streaming, setStreaming] = useState(false)
  const [sessionId, setSessionId] = useState(() => crypto.randomUUID())
  const sourceRef = useRef(null)

  const send = useCallback((userText) => {
    if (!userText.trim() || streaming) return

    // Add user message immediately
    setMessages(prev => [...prev, { role: 'user', text: userText, id: Date.now() }])

    // Create empty agent message that will fill in via SSE
    const agentId = Date.now() + 1
    setMessages(prev => [...prev, { role: 'agent', text: '', id: agentId, streaming: true }])
    setStreaming(true)

    // Open SSE connection
    sourceRef.current = streamMessage(
      sessionId,
      userText,
      // onToken — append each word/token to the agent bubble
      (token) => {
        setMessages(prev => prev.map(m =>
          m.id === agentId ? { ...m, text: m.text + token } : m
        ))
      },
      // onDone
      () => {
        setMessages(prev => prev.map(m =>
          m.id === agentId ? { ...m, streaming: false } : m
        ))
        setStreaming(false)
      },
      // onError
      (err) => {
        setMessages(prev => prev.map(m =>
          m.id === agentId
            ? { ...m, text: m.text || 'Sorry, something went wrong. Please try again.', streaming: false }
            : m
        ))
        setStreaming(false)
      }
    )
  }, [sessionId, streaming])

  const clearChat = useCallback(() => {
    if (sourceRef.current) sourceRef.current.close()
    setMessages([])
    setSessionId(crypto.randomUUID()) // new session = new conversation
    setStreaming(false)
  }, [])

  return { messages, streaming, sessionId, send, clearChat }
}
