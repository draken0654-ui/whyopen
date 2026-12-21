# WhyOpen Developer Backend Server

Centrally managed AI backend service for the WhyOpen Android application.

## 🔒 Security Architecture
- The Gemini API key is securely stored in environment variables on this backend server (`GEMINI_API_KEY`).
- Endpoints are protected by IP rate limiting (30 requests / 60 seconds) and payload size limits (64 KB).
- Input validation and length bounds prevent prompt injection and DoS attacks.
- Optional server-side token authentication (`APP_AUTH_TOKEN`) is available for private/admin deployments.
- The Gemini API key is **never** exposed in the Android app source code, APK, or repository.

## 🚀 Running the Server Locally

### Prerequisites
- Python 3.8+

### Setup
1. Copy `.env.example` to `.env`:
   ```bash
   cp .env.example .env
   ```
2. Edit `.env` and set your `GEMINI_API_KEY`:
   ```env
   GEMINI_API_KEY=AIzaSy...
   ```
3. Start the server:
   ```bash
   python app.py
   ```

The server will listen on `http://localhost:8080`.
Android Emulators can connect to `http://10.0.2.2:8080`.

## 📡 API Endpoints

- `GET /api/status` - Checks service health and Gemini API availability.
- `POST /api/generate-question` - Generates personalized quiz question based on user profile topics.
- `POST /api/verify-answer` - Verifies answer factual accuracy.
