package campus;

import dev.langchain4j.model.openai.LogProb;
import java.util.*;

record Decision(Map<Team, Double> shares, double mass) {
    enum Team {
        EXAMINATIONS(" A"), SCHOLARSHIPS(" B"), PLACEMENTS(" C");
        final String token;
        Team(String token) { this.token = token; }
    }

    static Decision from(List<LogProb> alternatives) {
        var weights = new EnumMap<Team, Double>(Team.class);
        for (Team team : Team.values()) {
            double logp = alternatives.stream().filter(t -> team.token.equals(t.token()))
                    .map(LogProb::logprob).filter(Objects::nonNull).findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Missing token '" + team.token + "'"));
            if (!Double.isFinite(logp) || logp > 0) throw new IllegalArgumentException("Invalid log probability");
            weights.put(team, Math.exp(logp));
        }
        double mass = weights.values().stream().mapToDouble(Double::doubleValue).sum();
        if (mass == 0) throw new IllegalArgumentException("No option mass");
        weights.replaceAll((team, weight) -> weight / mass);
        return new Decision(Collections.unmodifiableMap(weights), mass);
    }

    String route(double threshold) {
        var best = Collections.max(shares.entrySet(), Map.Entry.comparingByValue());
        return mass >= 0.5 && best.getValue() >= threshold ? best.getKey().name() : "CLARIFY";
    }
}
