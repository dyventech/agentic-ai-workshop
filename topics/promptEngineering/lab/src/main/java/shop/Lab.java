package shop;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.runtime.QuarkusApplication;
import io.quarkus.runtime.annotations.QuarkusMain;
import jakarta.inject.Inject;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import org.eclipse.microprofile.config.inject.ConfigProperty;

@QuarkusMain
public class Lab implements QuarkusApplication {
    @Inject OrderAssistant assistant;
    @ConfigProperty(name = "quarkus.langchain4j.openai.chat-model.temperature")
    double temperature;
    @Inject ObjectMapper json;
    @ConfigProperty(name = "quarkus.langchain4j.openai.chat-model.model-name")
    String model;

    Path outputDirectory = Path.of("outputs");

    private Map<String, JsonNode> rows(String file) throws Exception {
        var rows = new LinkedHashMap<String, JsonNode>();
        for (var line : Files.readAllLines(Path.of("data", file + ".jsonl"))) {
            var row = json.readTree(line);
            String id = row.required("id").asText();
            if (rows.put(id, row) != null) throw new IllegalArgumentException("Duplicate " + id);
        }
        return rows;
    }

    static String prompt(String mode) throws java.io.IOException {
        if (mode.equals("baseline")) return Files.readString(Path.of("prompts/baseline.txt")).strip();
        String text = Files.readString(Path.of("prompts/rules.txt"));
        if (!mode.equals("rules")) text += "\n" + Files.readString(Path.of("prompts/examples.txt"));
        if (mode.equals("clarify") || mode.equals("review")) text += "\n" + Files.readString(Path.of("prompts/clarify.txt"));
        return text.strip();
    }

    @Override
    public int run(String... args) throws Exception {
        String mode = args.length == 0 ? "structured" : args[0];
        String pick = args.length > 1 ? args[1] : "o02";
        boolean structured = Set.of("structured", "clarify", "review").contains(mode);
        var orders = rows("orders");
        var answers = rows("answers");
        if (!orders.keySet().equals(answers.keySet())) throw new IllegalStateException("Order and answer IDs differ");
        if (!Set.of("baseline","rules","examples","structured","clarify","review").contains(mode)
                || (!pick.equals("all") && !orders.containsKey(pick)) || args.length > 2
                || !(temperature >= 0 && temperature <= 2)) {
            System.err.println("Usage: [baseline|rules|examples|structured|clarify|review] [order ID|all]");
            return 2;
        }

        String prompt = prompt(mode);
        Files.createDirectories(outputDirectory);
        var log = Files.createTempFile(outputDirectory, mode + "-", ".jsonl");
        System.out.println(model + " · " + mode + " → " + log);
        int matches = 0, valid = 0, total = 0;
        try (var output = Files.newBufferedWriter(log)) {
            for (String id : orders.keySet()) {
                if (!pick.equals("all") && !pick.equals(id)) continue;
                total++;
                String message = orders.get(id).required("message").asText();
                var row = json.createObjectNode().put("id", id).put("message", message).put("mode", mode);
                System.out.println("\n" + id + "  " + message);
                Object response;
                try {
                    row.put("model", model).put("prompt", prompt).put("temperature", temperature);
                    long start = System.nanoTime();
                    var reply = structured
                            ? assistant.structured(prompt, message)
                            : assistant.plain(prompt, message);
                    response = reply.content();
                    row.put("ms", (System.nanoTime() - start) / 1_000_000);
                    var usage = reply.tokenUsage();
                    if (usage != null) {
                        row.put("tokens_in", usage.inputTokenCount()).put("tokens_out", usage.outputTokenCount());
                    }
                    System.out.printf("%d ms · input tokens %s%n", row.get("ms").asLong(),
                            row.path("tokens_in").asText("unknown"));
                } catch (dev.langchain4j.service.output.OutputParsingException e) {
                    row.put("invalid", true).put("error", "Could not map reply to Order");
                    output.write(json.writeValueAsString(row) + "\n");
                    System.out.println("Invalid structured reply. Inspect plain output in examples mode.");
                    continue;
                } catch (RuntimeException e) {
                    row.put("error", e.getClass().getSimpleName());
                    output.write(json.writeValueAsString(row) + "\n");
                    System.err.println("Model call failed (" + e.getClass().getSimpleName()
                            + "). Check llama.app and LLM_MODEL.");
                    return 1;
                }
                row.set(structured ? "mapped" : "raw", json.valueToTree(response));
                System.out.println(structured ? json.writeValueAsString(response) : response);
                try {
                    var differences = Check.differences(response, answers.get(id));
                    valid++;
                    if (differences.isEmpty()) matches++;
                    row.set("different", json.valueToTree(differences));
                    System.out.println(differences.isEmpty() ? "Matches the key" : "Check " + differences);
                } catch (JsonProcessingException | IllegalArgumentException e) {
                    row.put("invalid", true);
                    System.out.println("Invalid order. Check the result against Order.java.");
                }
                if (mode.equals("review") && row.has("different") && response instanceof Order order) {
                    try {
                        var review = assistant.review(message, order);
                        row.set("review", json.valueToTree(review));
                        System.out.println("Question review: " + review);
                    } catch (RuntimeException failure) {
                        row.put("reviewError", failure.getClass().getSimpleName());
                        output.write(json.writeValueAsString(row) + "\n");
                        System.err.println("Question review failed. Extraction saved.");
                        return 1;
                    }
                }
                output.write(json.writeValueAsString(row) + "\n");
            }
        }
        System.out.printf("%nValid records %d/%d   Matches %d/%d%n", valid, total, matches, total);
        return 0;
    }
}
