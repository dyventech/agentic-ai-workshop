package shop;

import dev.langchain4j.data.message.*;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.response.ChatResponse;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.enterprise.inject.Alternative;
import jakarta.annotation.Priority;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
class WorkshopTest {
    @Inject FakeModel model;

    @Alternative @Priority(1) @Singleton
    public static class FakeModel implements ChatModel {
        final List<ChatRequest> calls = new ArrayList<>();
        final Queue<AiMessage> replies = new ArrayDeque<>();
        public ChatResponse doChat(ChatRequest request) {
            calls.add(request);
            return ChatResponse.builder().aiMessage(replies.remove()).build();
        }
    }

    @Inject Lab lab;
    @Test void separatesChatsAndStartsFreshAfterReset() {
        model.calls.clear();
        Lab.TURNS.forEach(t -> model.replies.add(AiMessage.from("""
                {"item":null,"pieces":24,"colour":null,"deadline":null,"question":"Which product?"}
                """)));
        assertEquals(0, lab.run("chat"));
        assertEquals(6, model.calls.size());
        var a = model.calls.get(3).messages().toString();
        assertTrue(a.contains("10 red shirts"));
        assertFalse(a.contains("blue towels"));
        assertFalse(model.calls.get(4).messages().toString().contains("red shirts"));
        assertEquals(2, model.calls.getLast().messages().size());
    }

    @Test void separateLanguageTrialsAndAttachImage() {
        model.calls.clear();
        for (int i=0; i<3; i++) model.replies.add(AiMessage.from("""
                {"item":"shirt","pieces":20,"colour":"white","deadline":"tomorrow","question":null}
                """));
        model.replies.add(AiMessage.from("""
                {"sku":"KT-204","size":"L","pieces":24}
                """));
        assertEquals(0, lab.run("languages"));
        assertTrue(model.calls.stream().allMatch(c -> c.messages().size() == 2));
        assertEquals(0, lab.run("vision"));
        var user = (UserMessage) model.calls.getLast().messages().getLast();
        assertTrue(user.contents().stream().anyMatch(ImageContent.class::isInstance));
    }

    @Test void emptyRecordsFailButPartialEvidenceIsAllowed() {
        assertThrows(IllegalArgumentException.class, () -> new Counter.Draft(null, null, null, null, null));
        assertThrows(IllegalArgumentException.class, () -> new Counter.Label(null, null, null));
        assertThrows(IllegalArgumentException.class, () -> new Counter.Label("KT-204", "L", -1));
        assertNull(new Counter.Label("KT-204", null, 24).size());
        assertEquals(24, new Counter.Draft(null, 24, null, null, "Which product and colour?").pieces());
    }

    @Test void handoverDoesNotShareTheOldCounterHistory() {
        model.calls.clear();
        Lab.HANDOVER.forEach(t -> model.replies.add(AiMessage.from("""
                {"item":null,"pieces":24,"colour":null,"deadline":null,"question":"Which item?"}
                """)));
        assertEquals(0, lab.run("handover"));
        assertEquals(4, model.calls.size());
        assertTrue(model.calls.get(1).messages().toString().contains("18 navy shirts"));
        assertFalse(model.calls.get(2).messages().toString().contains("navy"));
        assertTrue(model.calls.get(3).messages().toString().contains("Make that 24"));
    }
}
