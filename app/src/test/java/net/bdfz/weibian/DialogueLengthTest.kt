package net.bdfz.weibian

import net.bdfz.weibian.content.Annotation
import net.bdfz.weibian.content.Chapter
import net.bdfz.weibian.content.GaokaoItem
import net.bdfz.weibian.content.GaokaoQuestion
import net.bdfz.weibian.domain.ChapterTurn
import net.bdfz.weibian.domain.chapterPrompt
import net.bdfz.weibian.domain.gaokaoFeedbackPrompt
import net.bdfz.weibian.network.ApiException
import net.bdfz.weibian.network.aiBody
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class DialogueLengthTest {
    private val longText = "問\n\"答\"🌙".repeat(350) + "終"
    private val chapter = Chapter(1, "1.1", 1, "学而", 1, "题", "文", "文", "译",
        listOf(Annotation(1, "⑴", "学", longText)), 1, emptyList(), emptyList(), emptyList(), 1)

    @Test fun longTranscriptRoundTrips() {
        val turns = List(4) { ChapterTurn("問$it$longText", "答$it$longText") }
        val payload = JSONObject(aiBody(chapterPrompt(chapter, turns, longText))).getString("prompt")
        assertTrue(payload.contains("【注释】学：$longText"))
        assertTrue(payload.endsWith("【学生的问题】$longText\n"))
        val history = JSONArray(payload.substringAfter("【本章对话】").substringAfter('\n').substringBeforeLast("\n【学生的问题】"))
        assertEquals(8, history.length())
        turns.forEachIndexed { index, turn ->
            assertEquals("user", history.getJSONObject(2 * index).getString("role"))
            assertEquals("assistant", history.getJSONObject(2 * index + 1).getString("role"))
            assertEquals(turn.question, history.getJSONObject(2 * index).getString("content"))
            assertEquals(turn.answer, history.getJSONObject(2 * index + 1).getString("content"))
        }
        assertFalse(chapterPrompt(chapter, emptyList(), "新问").contains("【本章对话】"))
    }

    @Test fun gradingIncludesAllEvidence() {
        val q = GaokaoQuestion("q", longText, 5, longText, "", emptyList())
        val item = GaokaoItem("a", 2026, "北京", "", "", "", longText, listOf(q), "", "", "", emptyList())
        val text = JSONObject(aiBody(gaokaoFeedbackPrompt(item, q, longText))).getString("prompt")
        for (label in listOf("材料", "题目", "参考答案", "学生作答")) {
            assertTrue(text.contains("【$label】$longText\n"))
        }
    }

    @Test fun proxyCountsEscapesAndUtf8Bytes() {
        val prefix = "中🌙\n\""
        val room = 128 * 1024 - aiBody(prefix).toByteArray().size
        val msg = prefix + "a".repeat(room)
        assertEquals(128 * 1024, aiBody(msg).toByteArray().size)
        assertThrows(ApiException::class.java) { aiBody(msg + "a") }
        assertThrows(ApiException::class.java) { aiBody("字".repeat(44000)) }
    }
}
