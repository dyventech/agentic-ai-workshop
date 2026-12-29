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

    @Inject Buyer buyer;
    @Test void requiresEvidenceForEveryChoice() {
        assertThrows(IllegalArgumentException.class, () -> new Buyer.Decision(Buyer.Choice.HOLD, " "));
        assertThrows(IllegalArgumentException.class, () -> new Buyer.Decision(null, "Both are late"));
    }
    @Test void allKeysMatchThePolicy() {
        for (var pair : Offers.CASES) assertEquals(pair.key(), pair.rule());
    }
    @Test void reviewArmsGetTheSamePacketWithoutTheKey() {
        model.calls.clear();
        for (String c : List.of("A","A","B")) {
            model.replies.add(AiMessage.from("{\"choice\":\"" + c + "\",\"evidence\":\"example\"}"));
        }
        var results = Lab.compare(Offers.CASES.getFirst(), buyer);
        assertEquals(Buyer.Choice.B, results.getLast().choice());
        assertEquals(3, model.calls.size());
        var second = model.calls.get(1).messages();
        var third = model.calls.get(2).messages();
        assertEquals(second.getLast(), third.getLast());
        assertTrue(third.getLast().toString().contains("unconfirmed"));
        assertTrue(third.getLast().toString().contains("example"));
        assertNotEquals(second.getFirst(), third.getFirst());
        assertEquals(2, third.size());
        assertFalse(third.getLast().toString().contains("key="));
    }

    @Test void changeRunsBothWednesdayBoundariesThroughAllRoles() {
        model.calls.clear();
        for (int i = 0; i < 6; i++)
            model.replies.add(AiMessage.from("""
                    {"choice":"B","evidence":"Confirmed Friday"}
                    """));
        var app = new Lab();
        app.buyer = buyer;
        assertEquals(0, app.run("change"));
        assertEquals(6, model.calls.size());
        assertTrue(model.calls.getFirst().messages().toString().contains("metres=500, rupees=95, arrival=Wednesday"));
        assertTrue(model.calls.getLast().messages().toString().contains("metres=499, rupees=95, arrival=Wednesday"));
        assertEquals(6, Offers.CASES.size());
    }

    @Test void changingAChoiceIsNotAlwaysAnImprovement() {
        var a = Buyer.Choice.A;
        var b = Buyer.Choice.B;
        assertEquals("correction", Lab.effect(b, a, b));
        assertEquals("regression", Lab.effect(b, b, a));
        assertEquals("changed but still wrong", Lab.effect(b, a, Buyer.Choice.HOLD));
        assertEquals("still correct", Lab.effect(b, b, b));
        assertEquals("still wrong", Lab.effect(b, a, a));
    }
}
