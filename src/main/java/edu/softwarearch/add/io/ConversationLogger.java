package edu.softwarearch.add.io;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ConversationLogger {

    private final Path logFile;
    private final ObjectMapper objectMapper;

    public ConversationLogger(
            ObjectMapper objectMapper,
            @Value("${add.log-file:logs/conversation_log.jsonl}") String logFile) {
        this.objectMapper = objectMapper;
        this.logFile = Path.of(logFile);
    }

    public synchronized void log(LogEntry entry) {
        try {
            Path parent = logFile.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(
                    logFile,
                    serialize(entry) + System.lineSeparator(),
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    private String serialize(LogEntry entry) throws JsonProcessingException {
        return objectMapper.writeValueAsString(entry);
    }
}
