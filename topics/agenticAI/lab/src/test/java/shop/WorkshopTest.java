package shop;

import static shop.Dispatcher.Action.*;
import static shop.Desk.*;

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

    @Inject Dispatcher planner;

    @Test void liveDecisionsUseOnlyObservedState() {
        for (String action : List.of("QUOTE", "FORECAST", "FORECAST", "STOP"))
            model.replies.add(AiMessage.from("{\"action\":\"" + action + "\"}"));
        var report = Desk.run(Case.RECOVER, s -> planner.next(s).action());
        assertEquals(Status.DRAFT, report.status());
        assertEquals(4, report.trace().size());
        assertEquals(Weather.DRY_PLAN, report.weather());
    }

    static Dispatcher.Action policy(State state) {
        if (state.quote() == null) return QUOTE;
        return state.canCheckWeather() ? FORECAST : STOP;
    }

    @Test void thresholdAndFreshness() {
        assertEquals(Weather.COVER, new Forecast(6, 40).advice());
        assertEquals(Weather.DRY_PLAN, new Forecast(6, 39).advice());
        assertEquals(Weather.REVIEW, new Forecast(7, 39).advice());
    }

    @Test void boundedAndRecoverable() {
        assertEquals(Status.DRAFT, Desk.run(Case.PICKUP, WorkshopTest::policy).status());
        assertEquals(Weather.COVER, Desk.run(Case.RAIN, WorkshopTest::policy).weather());
        assertEquals(Status.HANDOFF, Desk.run(Case.STALE, WorkshopTest::policy).status());
        var outage = Desk.run(Case.OUTAGE, WorkshopTest::policy);
        assertEquals(Status.HANDOFF, outage.status());
        assertEquals("INR 8379.00", outage.quote());
        assertEquals(4, outage.trace().size());
        assertEquals(Status.HANDOFF, Desk.run(Case.RAIN, s -> STOP).status());
        assertEquals("BLOCKED QUOTE", Desk.run(Case.RAIN, s -> QUOTE).trace().getLast());
        var down = Desk.run(Case.RAIN, s -> {
            if (s.quote() == null) return QUOTE;
            throw new IllegalStateException();
        });
        assertEquals("INR 8379.00", down.quote());
        assertEquals(Status.UNAVAILABLE, down.status());
    }

    @Test void emptyDecisionCannotBecomeAnAction() {
        model.replies.add(AiMessage.from("{}"));
        var report = Desk.run(Case.RAIN, state -> planner.next(state).action());
        assertEquals(Status.UNAVAILABLE, report.status());
        assertNull(report.quote());
        assertEquals(1, report.trace().size());
    }

    @Test void staleEvidenceAndFailedCallsNeedDifferentResponses() {
        var stale = Desk.run(Case.STALE, WorkshopTest::policy);
        var outage = Desk.run(Case.OUTAGE, WorkshopTest::policy);
        assertEquals(stale.quote(), outage.quote());
        assertEquals(Weather.REVIEW, stale.weather());
        assertEquals(Weather.TIMEOUT, outage.weather());
        assertEquals(1, stale.trace().stream().filter(s -> s.startsWith("FORECAST")).count());
        assertEquals(2, outage.trace().stream().filter(s -> s.startsWith("FORECAST")).count());
    }

    @Inject Lab lab;

    @Test void incidentReplaysOnlyTheThreeInterruptedDeliveries() {
        int first = model.calls.size();
        for (var action : List.of(QUOTE, FORECAST, STOP,
                QUOTE, FORECAST, FORECAST, STOP,
                QUOTE, FORECAST, FORECAST, STOP)) {
            model.replies.add(AiMessage.from("{\"action\":\"" + action + "\"}"));
        }
        assertEquals(0, lab.run("incident"));
        var calls = model.calls.subList(first, model.calls.size());
        assertEquals(11, calls.size());
        assertTrue(calls.get(2).messages().toString().contains("REVIEW"));
        assertTrue(calls.get(6).messages().toString().contains("DRY_PLAN"));
        assertTrue(calls.get(10).messages().toString().contains("TIMEOUT"));
    }
}
