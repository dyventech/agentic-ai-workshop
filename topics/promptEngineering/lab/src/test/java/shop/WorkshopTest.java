package shop;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.enterprise.inject.Alternative;
import jakarta.annotation.Priority;
import dev.langchain4j.model.chat.response.ChatResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
class WorkshopTest {
    @Inject OrderAssistant assistant;
    @Inject FakeModel fake;

    @Alternative @Priority(1) @Singleton
    public static class FakeModel implements ChatModel {
        final List<ChatRequest> calls = new ArrayList<>();
        String reply;
        public ChatResponse doChat(ChatRequest request) {
            calls.add(request);
            return ChatResponse.builder().aiMessage(AiMessage.from(reply)).build();
        }
    }

    private final ObjectMapper json = new ObjectMapper();

    @Test
    void everyPublicCaseHasOneConsistentAnswer() throws Exception {
        Set<String> ids = new HashSet<>();
        for (String line : Files.readAllLines(Path.of("data/orders.jsonl"))) {
            assertTrue(ids.add(json.readTree(line).required("id").asText()));
        }
        assertEquals(20, ids.size());
        for (String line : Files.readAllLines(Path.of("data/answers.jsonl"))) {
            ObjectNode key = (ObjectNode) json.readTree(line);
            assertTrue(ids.remove(key.remove("id").asText()));
            ObjectNode reply = key.deepCopy();
            var questions = reply.putArray("needs_clarification");
            if (key.get("needs_clarification").asBoolean()) questions.add("Which detail?");
            assertEquals(List.of(), Check.differences(reply.toString(), key));
        }
        assertTrue(ids.isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"20.9", "true", "\"20\"", "[]"})
    void rejectsQuantityCoercion(String value) {
        assertThrows(Exception.class, () -> Check.differences("""
                {"customer":null,"item":"shirt","unit":"pieces","colour":"red",
                 "deadline":null,"needs_clarification":[],"qty":%s}
                """.formatted(value), json.createObjectNode()));
    }

    @Test
    void checkContractBeforeValues() throws Exception {
        String raw = json.readTree(Files.readAllLines(Path.of("src/test/resources/replies.jsonl")).getFirst())
                .get("reply").toString();
        assertEquals(20, json.readValue(raw, Order.class).qty());
        for (String bad : List.of(raw + " extra", raw.replace("[]", "false"),
                raw.replace("[]", "[\" \"]"), raw.replace("pieces", "boxes"),
                raw.replace("customer", "rate"), raw.replaceFirst("\\{", "{\"other\":0,"))) {
            assertThrows(Exception.class, () -> Check.differences(bad, json.createObjectNode()));
        }
    }

    @Test
    void typedServiceMapsNullableFieldsWithoutSharingHistory() throws Exception {
        var calls = fake.calls;
        calls.clear();
        var reply = json.readTree(Files.readAllLines(Path.of("src/test/resources/replies.jsonl")).getLast()).get("reply");
        fake.reply = reply.toString();
        String input = "same as last order, but red";
        assertEquals(Lab.prompt("examples"), Lab.prompt("structured"));
        assertEquals(fake.reply, assistant.plain(Lab.prompt("examples"), input).content());
        var result = assistant.structured(Lab.prompt("structured"), input);
        assertEquals(SystemMessage.from(Lab.prompt("structured")), calls.getLast().messages().getFirst());
        assertEquals(UserMessage.from(input), calls.getFirst().messages().getLast());
        assertEquals(2, calls.getLast().messages().size());
        assertNull(result.content().qty());
        assertEquals("red", result.content().colour());
        assertEquals(List.of("Which item and how many?"), result.content().needs_clarification());
        var key = json.readTree(Files.readAllLines(Path.of("data/answers.jsonl")).get(3));
        assertEquals(List.of(), Check.differences(result.content(), key));
    }

    @Test
    void typedServiceRejectsUnusableOutput() {
        fake.reply = "this is not an order";
        assertThrows(dev.langchain4j.service.output.OutputParsingException.class,
                () -> assistant.structured("Extract an order", "hello"));
    }

    @Test
    void batchWritesAllOrdersAndKeepsRepeatedRuns(@org.junit.jupiter.api.io.TempDir Path out) throws Exception {
        fake.reply = json.readTree(Files.readAllLines(Path.of("src/test/resources/replies.jsonl")).getFirst())
                .get("reply").toString();
        var lab = new Lab();
        lab.assistant = assistant;
        lab.json = json;
        lab.model = "test-double";
        lab.outputDirectory = out;
        assertEquals(0, lab.run("clarify", "all"));
        assertEquals(0, lab.run("clarify", "o01"));
        try (var logs = Files.list(out)) {
            var paths = logs.toList();
            assertEquals(2, paths.size());
            var lengths = new HashSet<Integer>();
            for (var path : paths) {
                var lines = Files.readAllLines(path);
                lengths.add(lines.size());
                var first = json.readTree(lines.getFirst());
                assertEquals(20, first.required("mapped").required("qty").asInt());
                assertTrue(first.required("different").isEmpty());
                if (lines.size() > 1) assertFalse(json.readTree(lines.get(1)).required("different").isEmpty());
            }
            assertEquals(Set.of(1, 20), lengths);
        }
    }

    @Test void punctuationIsNotAClarification() {
        var reply = new Order(null, null, null, null, null, null, List.of("?"));
        assertThrows(IllegalArgumentException.class, () -> Check.differences(reply, json.createObjectNode()));
    }

    @Test void questionReviewUsesTheDraftAndOriginalMessageOnly() {
        fake.reply = """
                {"verdict":"REVISE","reason":"The quantity is also missing."}
                """;
        var order = new Order(null, null, null, null, "red", null, List.of("Which item?"));
        var review = assistant.review("same as last order, but red", order);
        assertEquals(OrderAssistant.Verdict.REVISE, review.verdict());
        var messages = fake.calls.getLast().messages();
        assertEquals(2, messages.size());
        assertTrue(messages.getFirst().toString().contains("Review the clarification"));
        assertTrue(messages.getLast().toString().contains("Which item?"));
        assertTrue(messages.getLast().toString().contains("same as last order"));
    }
}
