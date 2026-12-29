package campus;

import dev.langchain4j.model.openai.*;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DecisionTest {
    static LogProb token(String text, double p) {
        return LogProb.builder().token(text).logprob(Math.log(p)).build();
    }

    @Test void relativeSharesAndThreshold() {
        var d = Decision.from(List.of(token(" B", .6), token(" A", .1), token(" C", .1), token(" X", .2)));
        assertEquals(.8, d.mass(), 1e-8);
        assertEquals(.75, d.shares().get(Decision.Team.SCHOLARSHIPS), 1e-8);
        assertEquals("CLARIFY", d.route(.8));
        assertEquals("SCHOLARSHIPS", d.route(.7));
    }

    @Test void weakOptionMass() {
        var d = Decision.from(List.of(token(" A", .01), token(" B", .001), token(" C", .001)));
        assertEquals("CLARIFY", d.route(.8));
    }

    @Test void missingOrWrongToken() {
        assertThrows(IllegalArgumentException.class, () ->
                Decision.from(List.of(token("A", .8), token(" B", .1), token(" C", .1))));
    }

    @Test void firstTokenRequest() {
        var request = Lab.request("Can someone help me?");
        var params = (OpenAiChatRequestParameters) request.parameters();
        assertEquals(1, params.maxOutputTokens());
        assertTrue(params.logprobs());
        assertEquals(20, params.topLogprobs());
        assertTrue(((dev.langchain4j.data.message.UserMessage)request.messages().getFirst()).singleText().endsWith("Answer:"));
    }

    @Test void twoCutoffsReuseEachScore() {
        class Trial extends Lab {
            int calls;
            @Override Decision score(String state) {
                calls++;
                return Decision.from(List.of(token(" A", .1), token(" B", .6), token(" C", .1)));
            }
        }
        var trial = new Trial();
        assertEquals(0, trial.run("0.80", "0.70"));
        assertEquals(Lab.CASES.size(), trial.calls);
        assertEquals(1, trial.run("0.80", "NaN"));
        assertEquals(Lab.CASES.size(), trial.calls);
    }
}
