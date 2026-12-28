package shop;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.*;

// Evaluation only. Plain replies must match the record shape without coercion.
final class Check {
    private static final ObjectMapper JSON = JsonMapper.builder()
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS,
                    DeserializationFeature.FAIL_ON_READING_DUP_TREE_KEY)
            .build();

    static List<String> differences(Object response, JsonNode expected) throws JsonProcessingException {
        Order order;
        if (response instanceof Order mapped) {
            order = mapped;
        } else {
            if (!(response instanceof String raw)) throw new IllegalArgumentException("Missing order");
            var original = JSON.readTree(raw);
            order = JSON.treeToValue(original, Order.class);
            if (order == null || !original.equals(JSON.valueToTree(order)))
                throw new IllegalArgumentException("Wrong fields or types");
        }
        ObjectNode fields = JSON.valueToTree(order);
        if (order.unit() != null && !Set.of("pieces", "sets", "metres").contains(order.unit()))
            throw new IllegalArgumentException("Invalid unit");
        var questions = order.needs_clarification();
        if (questions == null || questions.stream().anyMatch(q -> q == null || q.codePoints().noneMatch(Character::isLetter)))
            throw new IllegalArgumentException("Invalid clarification list");
        fields.put("needs_clarification", !questions.isEmpty());
        return fields.properties().stream()
                .filter(field -> !field.getValue().equals(expected.get(field.getKey())))
                .map(Map.Entry::getKey).toList();
    }
}
