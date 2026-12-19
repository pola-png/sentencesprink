package com.sentencesprint.app;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Offline curated bank of sentences grouped by difficulty mode.
 */
public final class SentenceBank {

    public enum Mode {
        QUICK,
        STANDARD,
        CHALLENGE
    }

    private static final String[] QUICK_SENTENCES = {
        "Fast fingers win the race.",
        "Keep your eyes on the next word.",
        "Practice every day to type faster.",
        "Small steps lead to big results.",
        "Focus on accuracy before speed.",
        "Clean code is easy to read.",
        "Stay calm and keep typing.",
        "Great habits build lasting skill.",
        "Every keystroke counts toward mastery.",
        "Simple words flow with rhythm.",
        "Sharp focus beats pure haste.",
        "Smooth typing feels like music."
    };

    private static final String[] STANDARD_SENTENCES = {
        "A steady rhythm helps your hands glide smoothly across the keyboard.",
        "Typing without looking down trains muscle memory faster than you think.",
        "Good posture and relaxed wrists prevent fatigue during long sessions.",
        "When you make a mistake, pause briefly and regain your natural pace.",
        "Consistent daily practice turns slow effort into effortless speed.",
        "Clear thinking often starts with writing down a single honest sentence.",
        "Patience and precision always outperform frantic bursts of guesswork.",
        "Reading ahead by two words keeps your typing flow uninterrupted.",
        "Short breaks between rounds help your mind stay fresh and alert.",
        "True speed comes naturally once your accuracy reaches ninety-eight percent."
    };

    private static final String[] CHALLENGE_SENTENCES = {
        "Quick zephyrs blow, vexing daft Jim; meanwhile, forty-two crisp pages await!",
        "Success isn't always about raw speed—it's about precision, rhythm, and focus.",
        "In 2026, mobile keyboards reward light taps, steady timing, and zero panic.",
        "\"Measure twice, cut once,\" she reminded the team before deploying version 1.0.",
        "Complex punctuation—colons, hyphens, and quotes—tests every typist's control!",
        "Five-minute sprints at 75+ WPM build endurance without straining your hands.",
        "Did you know? Mastering common letter pairs (th, er, in, an) boosts flow.",
        "Whether coding Java or drafting notes, clean input saves hours every week."
    };

    private final Map<Mode, List<String>> decks = new EnumMap<>(Mode.class);
    private final Map<Mode, Integer> indices = new EnumMap<>(Mode.class);

    public SentenceBank() {
        for (Mode mode : Mode.values()) {
            decks.put(mode, buildShuffledDeck(mode));
            indices.put(mode, 0);
        }
    }

    public String nextSentence(Mode mode) {
        List<String> deck = decks.get(mode);
        int idx = indices.get(mode);
        if (idx >= deck.size()) {
            Collections.shuffle(deck);
            idx = 0;
        }
        String sentence = deck.get(idx);
        indices.put(mode, idx + 1);
        return sentence;
    }

    private List<String> buildShuffledDeck(Mode mode) {
        String[] source;
        switch (mode) {
            case QUICK:
                source = QUICK_SENTENCES;
                break;
            case CHALLENGE:
                source = CHALLENGE_SENTENCES;
                break;
            case STANDARD:
            default:
                source = STANDARD_SENTENCES;
                break;
        }
        List<String> list = new ArrayList<>(source.length);
        Collections.addAll(list, source);
        Collections.shuffle(list);
        return list;
    }
}
