package campus;

import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.openai.*;
import io.quarkus.runtime.*;
import io.quarkus.runtime.annotations.QuarkusMain;
import jakarta.inject.Inject;
import java.util.*;
import org.eclipse.microprofile.config.inject.ConfigProperty;

@QuarkusMain
public class Lab implements QuarkusApplication {
    @Inject ChatModel model;
    @ConfigProperty(name = "quarkus.langchain4j.openai.chat-model.model-name")
    String modelName;

    record Case(String id, String state, String expected) {}
    static final List<Case> CASES = List.of(
        new Case("s1", "How do I apply for a scholarship?", "SCHOLARSHIPS"),
        new Case("s2", "When will the exam timetable be published?", "EXAMINATIONS"),
        new Case("s3", "Which companies are hiring on campus this week?", "PLACEMENTS"),
        new Case("s4", "My scholarship is delayed and I cannot pay my exam fees.", "CLARIFY"),
        new Case("s5", "Can someone help me?", "CLARIFY"),
        new Case("s6", "My hostel key is missing.", "CLARIFY"));

    static ChatRequest request(String state) {
        String prompt = """
                You are a decision function. Read the state, then answer the question by choosing exactly one option.

                [State]
                %s

                [Question]
                Which team should handle this request?

                [Options]
                A. Examinations
                B. Scholarships
                C. Placements

                Answer:""".formatted(state);
        var params = OpenAiChatRequestParameters.builder()
                .logprobs(true).topLogprobs(20)
                .customParameters(Map.of("top_k", 0, "min_p", 0.0,
                        "chat_template_kwargs", Map.of("enable_thinking", false)))
                .maxOutputTokens(1).temperature(1.0).topP(1.0).build();
        return ChatRequest.builder().messages(UserMessage.from(prompt)).parameters(params).build();
    }

    Decision score(String state) {
        var response = model.chat(request(state));
        if (!(response.metadata() instanceof OpenAiChatResponseMetadata meta)
                || meta.logProbs() == null || meta.logProbs().isEmpty()
                || meta.logProbs().getFirst().topLogprobs() == null)
            throw new IllegalArgumentException("No first-token alternatives");
        return Decision.from(meta.logProbs().getFirst().topLogprobs());
    }

    public int run(String... args) {
        double[] thresholds = args.length == 0 ? new double[]{0.80}
                : Arrays.stream(args).mapToDouble(Lab::parse).toArray();
        if (thresholds.length > 2 || Arrays.stream(thresholds).anyMatch(t -> !(t > 0.5 && t <= 1))) {
            System.err.println("Use one or two thresholds above 0.50 and at most 1.00");
            return 1;
        }
        System.out.println("Model " + modelName + " | temperature 1 | top 20");
        int[] correct = new int[thresholds.length];
        int scored = 0;
        for (Case c : CASES) {
            System.out.println(c.id + " " + c.state);
            try {
                Decision decision = score(c.state);
                scored++;
                decision.shares().forEach((team, share) ->
                        System.out.printf(Locale.ROOT, "%s %.1f%% ", team, share * 100));
                System.out.printf(Locale.ROOT, "mass %.3f (expected %s)%n", decision.mass(), c.expected);
                for (int i = 0; i < thresholds.length; i++) {
                    String route = decision.route(thresholds[i]);
                    if (route.equals(c.expected)) correct[i]++;
                    System.out.println("  " + thresholds[i] + " -> " + route);
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Unscored. Check model template and logprobs. " + e.getMessage());
            } catch (RuntimeException e) {
                System.err.println("Model call failed. Check llama.app, LLM_MODEL and logprobs. "
                        + e.getClass().getSimpleName());
                break;
            }
        }
        for (int i = 0; i < thresholds.length; i++)
            System.out.printf("Cutoff %s | matched %d/%d | unscored %d%n",
                    thresholds[i], correct[i], CASES.size(), CASES.size() - scored);
        return scored == CASES.size() ? 0 : 1;
    }

    private static double parse(String value) {
        try { return Double.parseDouble(value); }
        catch (NumberFormatException e) { return Double.NaN; }
    }
}
