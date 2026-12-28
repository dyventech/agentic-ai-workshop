package shop;

import java.math.BigDecimal;

public record Quote(Status status, Integer pieces, BigDecimal total) {
    public enum Status { DRAFT, ASK_QUANTITY, ASK_UNIT, REVIEW_PRICE, REVIEW_PRODUCT }

    public Quote {
        if (status == null) throw new IllegalArgumentException("Missing status");
        if (status == Status.DRAFT) {
            if (pieces == null || pieces < 1 || total == null || total.signum() <= 0)
                throw new IllegalArgumentException("A draft needs pieces and a positive INR total");
            total = total.setScale(2);
        } else if (pieces != null || total != null) {
            throw new IllegalArgumentException("Unresolved quotes must leave pieces and total null");
        }
    }

    static Quote unresolved(Status status) { return new Quote(status, null, null); }
}
