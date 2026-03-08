# 📰 LazyNews: The AI-Powered Daily Brief



*LazyNews* is a minimalist Android application designed for busy professionals who want the "signal" without the "noise." Instead of scrolling through endless feeds, LazyNews uses an LLM (Large Language Model) to curate and analyze the top 6 most impactful stories of the day.



## ✨ Key Features



* **Editorial Curation**: Acts as a virtual news editor, selecting exactly 6 stories based on global significance and long-term impact.

* **Deep Dive Analysis**: Each story includes a 2-3 sentence "Deep Dive" explaining *why* the event matters, moving beyond simple summaries.

* **Glance Home Screen Widget**: A deep-matte-blue themed widget that provides your briefing at a glance without opening the app.

* **Privacy-First**: Your Groq API key is stored securely in local `SharedPreferences` and is never bundled with the source code.

* **Robust JSON Parsing**: Features custom cleaning logic to handle varied AI responses, ensuring high stability.



## 🛠️ Tech Stack



* **Language**: Kotlin.

* **UI**: Jetpack Compose (App) and Jetpack Glance (Widget).

* **Networking**: Retrofit 2 with OkHttp for API communication.

* **Serialization**: Kotlinx Serialization for structured data handling.

* **AI Engine**: Powered by Groq (LLM Inference).



## 🚀 Getting Started



### Prerequisites



1. An Android device or emulator running API 26 (Oreo) or higher.

2. A **Groq API Key**. You can obtain one for free (or via tier) at [console.groq.com](https://console.groq.com).



### Installation



1. Clone this repository:

```bash

git clone https://github.com/your-username/LazyNews.git



```





2. Open the project in **Android Studio (Ladybug or newer)**.

3. Build and run the app on your device.

4. On the first launch, paste your Groq API key into the setup screen.



## 📝 Configuration



The app targets the `openai/gpt-oss-120b` model (or similar) to balance reasoning capability with speed. The system prompt is specifically tuned to output raw JSON in a strict schema:



```json

{
  "date": "YYYY-MM-DD",
  "top_stories": [
    {
      "headlineSummary": "Pithy Headline",
      "deepDive": "Contextual analysis of the event."
    }
  ]
}




