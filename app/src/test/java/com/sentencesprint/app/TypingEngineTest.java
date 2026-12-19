package com.sentencesprint.app;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class TypingEngineTest {

    @Test
    public void roundCompletesWithExactMatchAndCalculatesMetrics() {
        TypingEngine engine = new TypingEngine();
        String sentence = "Fast fingers win the race.";
        engine.startRound(sentence);

        assertEquals(0, engine.getProgressPercent());
        assertEquals(100, engine.getAccuracyPercent());
        assertFalse(engine.isCompleted());

        engine.onInputChanged("Fast fingers", 1000L);
        assertFalse(engine.isCompleted());
        assertTrue(engine.getProgressPercent() > 0);

        // 26 chars (~5.2 words) in 6 seconds (0.1 min) -> ~52 WPM
        engine.onInputChanged(sentence, 7000L);
        assertTrue(engine.isCompleted());
        assertEquals(100, engine.getProgressPercent());
        assertEquals(100, engine.getAccuracyPercent());
        assertEquals(52, engine.getWpm(7000L));
    }

    @Test
    public void mistakesReduceAccuracy() {
        TypingEngine engine = new TypingEngine();
        engine.startRound("hello");
        engine.onInputChanged("hx", 1000L); // 1 correct, 1 wrong
        assertEquals(50, engine.getAccuracyPercent());
        assertEquals(1, engine.getCorrectPrefixLength());
    }

    @Test
    public void sentenceBankReturnsNonEmptySentencesForAllModes() {
        SentenceBank bank = new SentenceBank();
        for (SentenceBank.Mode mode : SentenceBank.Mode.values()) {
            String s = bank.nextSentence(mode);
            assertNotNull(s);
            assertFalse(s.trim().isEmpty());
        }
    }
}
