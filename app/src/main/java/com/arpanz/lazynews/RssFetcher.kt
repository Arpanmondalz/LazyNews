package com.arpanz.lazynews

import android.util.Xml
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.xmlpull.v1.XmlPullParser
import java.io.InputStream

object RssFetcher {
    // We reuse OkHttp to download the XML files
    private val client = OkHttpClient()

    // Our mix of Global and Indian news
    private val feedUrls = listOf(
        "http://feeds.bbci.co.uk/news/world/rss.xml", // World News
        "https://timesofindia.indiatimes.com/rssfeedstopstories.cms" // India Top Stories
    )

    // This runs on a background thread (Dispatchers.IO) so it doesn't freeze the app
    suspend fun fetchNewsForAI(): String = withContext(Dispatchers.IO) {
        val cleanNewsText = StringBuilder()

        for (url in feedUrls) {
            try {
                // 1. Download the RSS feed
                val request = Request.Builder().url(url).build()
                val response = client.newCall(request).execute()
                val inputStream: InputStream? = response.body?.byteStream()

                if (inputStream != null) {
                    // 2. Set up Android's built-in XML scanner
                    val parser = Xml.newPullParser()
                    parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
                    parser.setInput(inputStream, null)

                    var eventType = parser.eventType
                    var currentTitle = ""
                    var currentDesc = ""
                    var insideItem = false
                    var storyCount = 0

                    // 3. Scan through the XML line by line
                    while (eventType != XmlPullParser.END_DOCUMENT && storyCount < 15) {
                        when (eventType) {
                            XmlPullParser.START_TAG -> {
                                if (parser.name == "item") {
                                    insideItem = true
                                    currentTitle = ""
                                    currentDesc = ""
                                } else if (insideItem) {
                                    when (parser.name) {
                                        "title" -> currentTitle = parser.nextText()
                                        "description" -> {
                                            // Some descriptions have messy HTML tags, so we strip them out
                                            currentDesc = parser.nextText().replace(Regex("<.*?>"), "").trim()
                                        }
                                    }
                                }
                            }
                            XmlPullParser.END_TAG -> {
                                if (parser.name == "item" && currentTitle.isNotEmpty()) {
                                    // 4. Combine the title and description into a clean text block
                                    cleanNewsText.append("Headline: $currentTitle\nSummary: $currentDesc\n\n")
                                    storyCount++ // Only grab the top 15 stories per feed to save tokens
                                    insideItem = false
                                }
                            }
                        }
                        eventType = parser.next()
                    }
                    inputStream.close()
                }
            } catch (e: Exception) {
                e.printStackTrace() // If one feed fails (e.g., website down), it just prints the error and moves to the next feed
            }
        }

        return@withContext cleanNewsText.toString()
    }
}