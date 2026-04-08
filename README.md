# 🚚 TrackMind AI

**Last-Mile Delivery Tracking & ETA Intelligence System**

> An AI-powered delivery support platform built with Java Spring Boot, LangChain4j, Milvus, and MongoDB. Features real-time SSE streaming, RAG-based policy consultation, multi-phase HITL workflows, and external API integrations.

---

## ✨ Features

| Feature | Description |
|---|---|
| 🤖 **AI Agent** | LangChain4j + Groq (Llama 3.3 70B) for intelligent delivery support |
| 📋 **RAG** | Policy docs vectorized in Milvus — semantic search via Ollama embeddings |
| 🔄 **HITL** | Human-in-the-Loop escalation for delayed orders, stored in MongoDB |
| ⚡ **SSE Streaming** | Token-by-token response streaming via Spring WebFlux |
| 🌦️ **Weather API** | Open-Meteo integration for delay risk assessment |
| 🚦 **Traffic API** | TomTom integration for route congestion data |
| 📧 **Email Alerts** | SendGrid notifications for delay escalations |
| 🗺️ **Order Tracker** | Visual delivery stepper with live status |

---

## 🏗️ Architecture

```
React Frontend (Vite + Tailwind)
        │
        ├── POST  /api/chat          → AI agent chat
        ├── GET   /api/chat/stream   → SSE token streaming
        ├── GET   /api/orders/:id    → order lookup
        └── POST  /api/hitl/resolve  → ops team resolution

Spring Boot Backend
        │
        ├── DeliveryAgent (LangChain4j AiService)
        ├── Tools: OrderLookup | ETA Prediction | Weather | Traffic | Policy RAG | Email
        ├── HITLService  → MongoDB-backed phase state
        └── SSEService   → Flux<String> streaming

MongoDB          → orders, customers, trips, chat history, HITL sessions
Milvus           → policy document embeddings
Ollama           → local embeddings (nomic-embed-text)
Groq API         → LLM (Llama 3.3 70B)
```

---

## 🛠️ Tech Stack

**Backend**
- Java 21 + Spring Boot 3.3
- LangChain4j 0.36
- Spring Data MongoDB
- Spring WebFlux (SSE)

**AI / Vector**
- Groq API (Llama 3.3 70B via OpenAI-compatible endpoint)
- Milvus (vector database)
- Ollama (nomic-embed-text embeddings)

**External APIs**
- Open-Meteo (weather — free, no key needed)
- TomTom (traffic — free tier)
- SendGrid (email — free tier)

**Frontend**
- React 18 + Vite
- Tailwind CSS
- SSE via EventSource API

---

## 🚀 Quick Start

### Prerequisites
- Java 21+
- Node.js 18+
- Docker

### 1. Start infrastructure
```bash
# Milvus vector database
docker run -d --name milvus -p 19530:19530 milvusdb/milvus:latest standalone

# MongoDB
docker run -d --name mongodb -p 27017:27017 mongo:latest

# Ollama + embedding model
ollama pull nomic-embed-text
```

### 2. Configure API keys
Edit `backend/src/main/resources/application.yml`:
```yaml
groq:
  api-key: YOUR_GROQ_KEY        # https://console.groq.com (free)

sendgrid:
  api-key: YOUR_SENDGRID_KEY    # https://sendgrid.com (free tier)
  from-email: you@yourdomain.com

tomtom:
  api-key: YOUR_TOMTOM_KEY      # https://developer.tomtom.com (free tier)
```

### 3. Run backend
```bash
cd backend
mvn spring-boot:run
```
On first run, the app will:
- Seed MongoDB with sample customers and orders
- Vectorize `policy.txt` into Milvus automatically

### 4. Run frontend
```bash
cd frontend
npm install
npm run dev
```

Open **http://localhost:5173**

---

## 🎮 Demo

### Test data (seeded automatically)

| Customer | Phone | Tracking IDs |
|---|---|---|
| Rahul Sharma | `9999999999` | `TRK00001234` (In Transit), `TRK00005678` (Delayed) |
| Priya Patel  | `8888888888` | `TRK00009012` (Out for Delivery) |
| Arjun Mehta  | `7777777777` | `TRK00003456` (Delivered) |

### Try these chat prompts
```
"Where is my package?"                    → triggers phone lookup (HITL Phase 1)
"Track TRK00001234"                       → fast track (Phase 0)
"9999999999"                              → multiple orders → disambiguation (Phase 2)
"Will my order be delayed?"              → ETA + weather + traffic analysis
"What is your refund policy?"            → RAG policy lookup
"I want to reschedule my delivery"       → RAG + agent guidance
```

---

## 📁 Project Structure

```
trackmind-ai/
├── backend/
│   └── src/main/java/com/trackmind/
│       ├── agent/          DeliveryAgent.java, AgentService.java
│       ├── tools/          Tools.java (6 tools)
│       ├── rag/            PolicyVectorizer.java
│       ├── model/          MongoDB documents
│       ├── repository/     Spring Data repos
│       ├── controller/     REST + SSE endpoints
│       ├── config/         LangChain4j + Milvus config
│       └── seeder/         Demo data seeder
└── frontend/
    └── src/
        ├── components/     ChatPanel, OrderTracker, HITLPanel
        ├── hooks/          useStreamingChat (SSE hook)
        ├── api/            Backend API calls
        └── App.jsx         Main layout + routing
```

---

## 🔌 API Reference

Full Swagger UI available at: `http://localhost:8080/swagger-ui.html`

| Endpoint | Method | Description |
|---|---|---|
| `/api/chat` | POST | Send chat message |
| `/api/chat/stream` | GET | SSE token stream |
| `/api/orders/{trackingId}` | GET | Get order by tracking ID |
| `/api/orders/phone/{phone}` | GET | Get orders by phone |
| `/api/orders/delayed` | GET | Get all delayed orders |
| `/api/hitl/pending` | GET | Get pending escalation flags |
| `/api/hitl/flag` | POST | Create delay flag |
| `/api/hitl/resolve` | POST | Resolve a flag (ops team) |

---

## 🧠 How the AI Works

The agent follows a 4-phase workflow:

```
Phase 0 → Tracking ID provided → Fast track lookup
Phase 1 → No tracking ID → Collect phone number (HITL)
Phase 2 → Multiple orders found → User picks one (HITL)
Phase 3 → Order identified → Run ETA + Weather + Traffic + RAG tools
```

Delay risk levels follow the same algorithm as the Delhivery dataset analysis:
- `factor > 1.3` → HIGH risk 🔴
- `factor > 1.1` → MODERATE risk 🟡
- `factor ≤ 1.1` → LOW risk 🟢

---

## 📄 License

MIT License — free to use for portfolio and learning purposes.
