package shop;

import dev.langchain4j.agent.tool.ToolExecutionRequest;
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
    @Inject Quoter quoter;
    @Test void plainDoesNotExposeTools() {
        model.replies.add(AiMessage.from("""
                {"status":"ASK_QUANTITY","pieces":null,"total":null}
                """));
        assertEquals(Quote.Status.ASK_QUANTITY, quoter.plain("plain", "some shirts").status());
        assertTrue(model.calls.getLast().toolSpecifications().isEmpty());
    }
    @Test void quantityAndDiscountBoundaries() {
        var p = new Pricing();
        assertEquals(Quote.Status.ASK_QUANTITY, p.quote("shirt", 0, "pieces", null).status());
        assertEquals(Quote.Status.REVIEW_PRODUCT, p.quote("unknown", 1, "pieces", null).status());
        assertEquals("5635.00", p.quote("kurti", 23, "pieces", null).total().toPlainString());
        assertEquals("5586.00", p.quote("kurti", 24, "pieces", null).total().toPlainString());
        assertEquals(Lab.CASES.get(1).expected(), p.quote("shirt", 2, "sets", null));
        assertEquals(Lab.CASES.get(2).expected(), p.quote("kurti", 25, "pieces", new java.math.BigDecimal("220")));
        assertEquals(Lab.CASES.getLast().expected(), p.quote("shirt", 25, "pieces", null));
    }
    @Test void rejectsMissingToolCall() {
        model.replies.add(AiMessage.from("""
                {"status":"DRAFT","pieces":36,"total":8379}
                """));
        assertThrows(Lab.UnverifiedQuote.class, () -> lab.checkedQuote("skip", "3 dozen kurtis"));
    }
    private void requestThreeDozen() {
        var request = ToolExecutionRequest.builder().id("1").name("quote")
            .arguments("""
                {"item":"kurti","count":3,"unit":"dozen"}
                """).build();
        model.replies.add(AiMessage.from(request));
    }
    @Test void rejectsChangedTotal() {
        requestThreeDozen();
        model.replies.add(AiMessage.from("""
                {"status":"DRAFT","pieces":36,"total":8739}
                """));
        assertThrows(Lab.UnverifiedQuote.class, () -> lab.checkedQuote("changed", "3 dozen kurtis"));
    }
    @Test void modelCanInvokeCalculator() {
        requestThreeDozen();
        model.replies.add(AiMessage.from("""
                {"status":"DRAFT","pieces":36,"total":8379}
                """));
        assertEquals(Lab.CASES.getFirst().expected(), lab.checkedQuote("one", "3 dozen kurtis"));
    }

    @Test void missingQuantityCanBeOmittedFromToolCall() {
        var request = ToolExecutionRequest.builder().id("missing").name("quote")
                .arguments("{\"item\":\"shirt\"}").build();
        model.replies.add(AiMessage.from(request));
        model.replies.add(AiMessage.from("""
                {"status":"ASK_QUANTITY","pieces":null,"total":null}
                """));
        int first = model.calls.size();
        assertEquals(Quote.Status.ASK_QUANTITY, lab.checkedQuote("missing", "some shirts").status());
        var schema = model.calls.get(first).toolSpecifications().getFirst().parameters();
        assertEquals(Set.of("item", "count", "unit", "claimedPrice"), schema.properties().keySet());
        assertTrue(schema.required() == null || schema.required().isEmpty());
    }

    @Test void removingOneShirtCanCostMore() {
        var pricing = new Pricing();
        var bulk = pricing.quote("shirt", 2, "dozen", null);
        var revised = pricing.quote("shirt", 23, "pieces", null);
        assertEquals(Lab.DISPUTE.get(0).expected(), bulk);
        assertEquals(Lab.DISPUTE.get(1).expected(), revised);
        assertTrue(revised.total().compareTo(bulk.total()) > 0);
        assertEquals(Lab.DISPUTE.get(2).expected(),
                pricing.quote("shirt", 23, "pieces", new java.math.BigDecimal("185")));
    }

    @Test void disputeUsesTheToolForEachIndependentMessage() {
        int first = model.calls.size();
        var arguments = List.of(
                "{\"item\":\"shirt\",\"count\":2,\"unit\":\"dozen\"}",
                "{\"item\":\"shirt\",\"count\":23,\"unit\":\"pieces\"}",
                "{\"item\":\"shirt\",\"count\":23,\"unit\":\"pieces\",\"claimedPrice\":185}");
        var replies = List.of(
                "{\"status\":\"DRAFT\",\"pieces\":24,\"total\":4558.86}",
                "{\"status\":\"DRAFT\",\"pieces\":23,\"total\":4598.85}",
                "{\"status\":\"REVIEW_PRICE\",\"pieces\":null,\"total\":null}");
        for (int i = 0; i < arguments.size(); i++) {
            var call = ToolExecutionRequest.builder().id("bill-" + i).name("quote")
                    .arguments(arguments.get(i)).build();
            model.replies.add(AiMessage.from(call));
            model.replies.add(AiMessage.from(replies.get(i)));
        }
        assertEquals(0, lab.run("dispute"));
        assertEquals(first + 6, model.calls.size());
        for (int i = 0; i < 3; i++) {
            var messages = model.calls.get(first + 2 * i).messages();
            assertEquals(2, messages.size());
            assertTrue(messages.getLast().toString().contains(Lab.DISPUTE.get(i).message()));
        }
    }
}
