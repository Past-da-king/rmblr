package io.github.pastdaking.rmblr.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Two model ids in this app look alike and mean completely different things, so they are
 * pinned here rather than left to a careful reader.
 *
 * [TranscriptionEngine.GEMINI_TRANSCRIBE_LIVE] is what turns speech into words. It answers
 * in text, refuses audio, and is the default.
 *
 * [TranscriptionEngine.GEMINI_LIVE] is the live conversation model: speech to speech, it
 * makes a spoken reply for every dictation, and that reply is thrown away. It is the one
 * that gets moved forward when a newer live model ships, which is exactly the edit that
 * must never touch the transcription id above it.
 */
class LiveModelTest {

    @Test
    fun `the live conversation model is Gemini 4 Live`() {
        assertEquals("gemini-4-live", TranscriptionEngine.GEMINI_LIVE.id)
    }

    @Test
    fun `the live model is named once, in GeminiLiveModel`() {
        assertEquals(GeminiLiveModel.CURRENT, TranscriptionEngine.GEMINI_LIVE.id)
        // If either of these moves, it moves here and nowhere else.
        assertEquals("gemini-4-live", GeminiLiveModel.CURRENT)
        assertEquals("gemini-3.1-flash-live-preview", GeminiLiveModel.PREVIOUS)
    }

    @Test
    fun `the transcription model is left alone`() {
        assertEquals("gemini-3.5-transcribe-live", TranscriptionEngine.GEMINI_TRANSCRIBE_LIVE.id)
        assertSame(TranscriptionEngine.GEMINI_TRANSCRIBE_LIVE, TranscriptionEngine.DEFAULT)
    }

    @Test
    fun `the old live id still lands on the live engine`() {
        // Somebody who picked Gemini Live in an older version must keep it, not be reset.
        assertSame(TranscriptionEngine.GEMINI_LIVE, TranscriptionEngine.from("gemini-3.1-flash-live-preview"))
        assertSame(TranscriptionEngine.GEMINI_LIVE, TranscriptionEngine.from("GEMINI_LIVE"))
    }

    @Test
    fun `the live engine speaks and the transcribe engine does not`() {
        assertTrue(TranscriptionEngine.GEMINI_LIVE.streams)
        assertFalse(TranscriptionEngine.GEMINI_LIVE.textOnly)
        assertTrue(TranscriptionEngine.GEMINI_TRANSCRIBE_LIVE.streams)
        assertTrue(TranscriptionEngine.GEMINI_TRANSCRIBE_LIVE.textOnly)
    }
}
