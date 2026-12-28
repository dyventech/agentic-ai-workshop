package shop;

import java.util.List;

public record Order(String customer, String item, Integer qty, String unit,
                    String colour, String deadline, List<String> needs_clarification) {}
