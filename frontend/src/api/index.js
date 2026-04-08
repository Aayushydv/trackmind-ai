// src/api/index.js
// ================================================================
// CHANGE THIS: Update BASE_URL if your backend runs on a different port
// ================================================================
const BASE_URL = '/api' // proxied to http://localhost:8081 via vite.config.js

// ── Chat (non-streaming) ──────────────────────────────────────────
export async function sendMessage(sessionId, message) {
  const res = await fetch(`${BASE_URL}/chat`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ sessionId, message }),
  })
  if (!res.ok) throw new Error('Chat request failed')
  return res.json() // { sessionId, response }
}

// ── SSE Streaming ─────────────────────────────────────────────────
// Returns an EventSource — caller is responsible for closing it
export function streamMessage(sessionId, message, onToken, onDone, onError) {
  const params = new URLSearchParams({ sessionId, message })
  const source = new EventSource(`${BASE_URL}/chat/stream?${params}`)

  source.onmessage = (e) => onToken(e.data)
  source.onerror   = (e) => {
    source.close()
    if (onDone) onDone()
  }
  return source
}

// ── Orders ────────────────────────────────────────────────────────
export async function getOrderByTracking(trackingId) {
  const res = await fetch(`${BASE_URL}/orders/${trackingId}`)
  if (!res.ok) throw new Error('Order not found')
  return res.json()
}

export async function getOrdersByPhone(phone) {
  const res = await fetch(`${BASE_URL}/orders/phone/${phone}`)
  if (!res.ok) throw new Error('Failed to fetch orders')
  return res.json()
}

export async function getDelayedOrders() {
  const res = await fetch(`${BASE_URL}/orders/delayed`)
  if (!res.ok) throw new Error('Failed to fetch delayed orders')
  return res.json()
}

// ── HITL ──────────────────────────────────────────────────────────
export async function getPendingFlags() {
  const res = await fetch(`${BASE_URL}/hitl/pending`)
  if (!res.ok) throw new Error('Failed to fetch flags')
  return res.json()
}

export async function resolveFlag(flagId, action, resolvedBy) {
  const res = await fetch(`${BASE_URL}/hitl/resolve`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ flagId, action, resolvedBy }),
  })
  if (!res.ok) throw new Error('Resolve failed')
  return res.json()
}
