package edu.softwarearch.add.io;

public record LogEntry(
        String timestamp,
        String stage,
        String model,
        String userPrompt,
        String assistantResponse,
        long latencyMillis,
        int estimatedInputTokens,
        int estimatedOutputTokens
) {
}
