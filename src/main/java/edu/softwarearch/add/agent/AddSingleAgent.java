package edu.softwarearch.add.agent;

import edu.softwarearch.add.io.ConversationLogger;
import edu.softwarearch.add.io.LogEntry;
import edu.softwarearch.add.io.PromptResources;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class AddSingleAgent {

    private static final List<IterationPlan> ITERATIONS = List.of(
            new IterationPlan(1, "Establishing an Overall System Structure",
                    "Establish the initial overall structure for the greenfield Hotel Pricing System."),
            new IterationPlan(2, "Identifying Structures to Support Primary Functionality",
                    "Refine structures for HPS-1 through HPS-6."),
            new IterationPlan(3, "Addressing Reliability and Availability Quality Attributes",
                    "Refine structures for reliability, availability, performance, and scalability drivers."),
            new IterationPlan(4, "Addressing Development and Operations",
                    "Refine structures for deployability, monitorability, testability, team allocation, and CI/CD concerns.")
    );

    private final ChatClient chatClient;
    private final ConversationLogger conversationLogger;
    private final String modelName;
    private final Path outputDir;

    public AddSingleAgent(
            ChatClient.Builder chatClientBuilder,
            ConversationLogger conversationLogger,
            PromptResources promptResources,
            @Value("${spring.ai.dashscope.chat.options.model:qwen3-max}") String modelName,
            @Value("${add.output-dir:outputs}") String outputDir) {
        String systemPrompt = promptResources.load("prompts/system-prompt.md")
                + "\n\n"
                + promptResources.load("knowledge/prior-knowledge.md");
        this.chatClient = chatClientBuilder.defaultSystem(systemPrompt).build();
        this.conversationLogger = conversationLogger;
        this.modelName = modelName;
        this.outputDir = Path.of(outputDir);
    }

    public void run() {
        try {
            Files.createDirectories(outputDir);
            List<String> reportSections = new ArrayList<>();

            String step1 = callModel("ADD Step 1 - Review Inputs", buildStep1Prompt());
            reportSections.add("# Output Results of ADD\n\n## ADD Step 1\n\n" + step1);

            String designSoFar = step1;
            for (IterationPlan iteration : ITERATIONS) {
                String draft = callModel(stage(iteration, "Draft"), buildDraftPrompt(iteration, designSoFar));
                String reflection = callModel(stage(iteration, "Self Reflection"),
                        buildReflectionPrompt(iteration, draft));
                String finalAnswer = callModel(stage(iteration, "Final Revision"),
                        buildRevisionPrompt(iteration, draft, reflection));
                reportSections.add("## Iteration " + iteration.number() + ": " + iteration.title() + "\n\n"
                        + finalAnswer);
                designSoFar = designSoFar + "\n\n" + finalAnswer;
            }

            Files.writeString(outputDir.resolve("add_results.md"), String.join("\n\n", reportSections));
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    private String buildStep1Prompt() {
        return """
                Perform ADD Step 1: Review Inputs for the Hotel Pricing System.

                Output only the reviewed architectural inputs and drivers derived from the provided prior knowledge.
                Include:
                - design purpose
                - primary functionality
                - quality attribute drivers
                - architectural concerns
                - constraints
                - the fixed four-iteration plan

                Do not perform ADD Step 2 yet.
                """;
    }

    private String buildDraftPrompt(IterationPlan iteration, String designSoFar) {
        return """
                Perform a draft for the current ADD iteration.

                Current iteration:
                - Number: %d
                - Goal: %s
                - Scope: %s

                Design so far:
                %s

                Required output:
                - ADD Step 2: Establish the iteration goal by selecting drivers.
                - ADD Step 3: Choose one or more elements to refine.
                - ADD Step 4: Choose one or more design concepts that satisfy the selected drivers.
                - ADD Step 5: Instantiate architectural elements, allocate responsibilities, and define interfaces.
                - ADD Step 6: Sketch views and record design decisions. Use Mermaid or PlantUML code for every view.
                - ADD Step 7: Analyze current design and review whether the iteration goal has been achieved.

                Keep the answer concise and report-ready.
                """.formatted(iteration.number(), iteration.title(), iteration.scope(), designSoFar);
    }

    private String buildReflectionPrompt(IterationPlan iteration, String draft) {
        return """
                Perform self-reflection for the current ADD iteration draft.

                Current iteration:
                - Number: %d
                - Goal: %s

                Draft to inspect:
                %s

                Check the draft against these criteria:
                - It follows ADD Step 2 through ADD Step 7.
                - It uses only the provided prior knowledge.
                - It does not add external domain knowledge, few-shot examples, or augmented requirements.
                - It explicitly derives decisions from drivers, concerns, or constraints in the prior knowledge.
                - It includes Mermaid or PlantUML code for views.
                - It records decisions and rationale.
                - It states whether the iteration goal is achieved.

                Output:
                - Issues found
                - Required corrections
                - A short compliance verdict
                """.formatted(iteration.number(), iteration.title(), draft);
    }

    private String buildRevisionPrompt(IterationPlan iteration, String draft, String reflection) {
        return """
                Revise the current ADD iteration output using the self-reflection result.

                Current iteration:
                - Number: %d
                - Goal: %s

                Draft:
                %s

                Self-reflection:
                %s

                Output the final report-ready result for this iteration only.
                Use these headings exactly:
                ADD Step 2:
                ADD Step 3:
                ADD Step 4:
                ADD Step 5:
                ADD Step 6:
                ADD Step 7:
                """.formatted(iteration.number(), iteration.title(), draft, reflection);
    }

    private String callModel(String stage, String userPrompt) {
        Instant startedAt = Instant.now();
        String assistantResponse = chatClient.prompt()
                .user(userPrompt)
                .call()
                .content();
        long latencyMillis = Duration.between(startedAt, Instant.now()).toMillis();

        conversationLogger.log(new LogEntry(
                Instant.now().toString(),
                stage,
                modelName,
                userPrompt,
                assistantResponse,
                latencyMillis,
                estimateTokens(userPrompt),
                estimateTokens(assistantResponse)
        ));

        return assistantResponse == null ? "" : assistantResponse.strip();
    }

    private String stage(IterationPlan iteration, String phase) {
        return "Iteration " + iteration.number() + " - " + phase;
    }

    private int estimateTokens(String text) {
        if (text == null || text.isBlank()) {
            return 0;
        }
        return Math.max(1, (int) Math.ceil(text.length() / 4.0));
    }
}
