package com.sentencesprint.app;

/**
 * Pure-Java typing round state and metrics engine.
 */
public class TypingEngine {

    private String targetSentence = "";
    private String currentInput = "";
    private long startTimeMs = 0L;
    private long endTimeMs = 0L;
    private int totalTypedEvents = 0;
    private int mistakeEvents = 0;
    private boolean completed = false;

    public void startRound(String sentence) {
        this.targetSentence = sentence == null ? "" : sentence;
        this.currentInput = "";
        this.startTimeMs = 0L;
        this.endTimeMs = 0L;
        this.totalTypedEvents = 0;
        this.mistakeEvents = 0;
        this.completed = false;
    }

    public void onInputChanged(String newInput, long nowMs) {
        if (completed) {
            return;
        }
        String safeInput = newInput == null ? "" : newInput;
        if (startTimeMs == 0L && !safeInput.isEmpty()) {
            startTimeMs = nowMs;
        }

        // Track newly added characters for accuracy calculation
        if (safeInput.length() > currentInput.length()) {
            for (int i = currentInput.length(); i < safeInput.length(); i++) {
                totalTypedEvents++;
                if (i >= targetSentence.length() || safeInput.charAt(i) != targetSentence.charAt(i)) {
                    mistakeEvents++;
                }
            }
        }

        currentInput = safeInput;

        if (!targetSentence.isEmpty() && currentInput.equals(targetSentence)) {
            completed = true;
            endTimeMs = nowMs;
        }
    }

    public String getTargetSentence() {
        return targetSentence;
    }

    public String getCurrentInput() {
        return currentInput;
    }

    public boolean isCompleted() {
        return completed;
    }

    public int getCorrectPrefixLength() {
        int limit = Math.min(currentInput.length(), targetSentence.length());
        int correct = 0;
        for (int i = 0; i < limit; i++) {
            if (currentInput.charAt(i) == targetSentence.charAt(i)) {
                correct++;
            } else {
                break;
            }
        }
        return correct;
    }

    public int getProgressPercent() {
        if (targetSentence.isEmpty()) {
            return 0;
        }
        return Math.min(100, (getCorrectPrefixLength() * 100) / targetSentence.length());
    }

    public int getAccuracyPercent() {
        if (totalTypedEvents == 0) {
            return 100;
        }
        int correctEvents = Math.max(0, totalTypedEvents - mistakeEvents);
        return Math.round((correctEvents * 100f) / totalTypedEvents);
    }

    public int getWpm(long nowMs) {
        if (startTimeMs == 0L) {
            return 0;
        }
        long refTime = completed ? endTimeMs : nowMs;
        long elapsedMs = Math.max(500L, refTime - startTimeMs);
        double minutes = elapsedMs / 60000.0;
        double words = getCorrectPrefixLength() / 5.0;
        return (int) Math.round(words / minutes);
    }

    public double getElapsedSeconds(long nowMs) {
        if (startTimeMs == 0L) {
            return 0.0;
        }
        long refTime = completed ? endTimeMs : nowMs;
        return Math.max(0L, refTime - startTimeMs) / 1000.0;
    }
}
