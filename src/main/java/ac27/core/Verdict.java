package ac27.core;

/** What a check thinks of one event: {@link #ok()} or a {@link Flag}. */
public sealed interface Verdict {

    static Verdict ok() {
        return Ok.INSTANCE;
    }

    /**
     * @param score how suspicious this is, above 0
     * @param reason a short sentence that staff can understand
     */
    static Verdict flag(double score, String reason) {
        return new Flag(score, reason);
    }

    enum Ok implements Verdict {
        INSTANCE
    }

    record Flag(double score, String reason) implements Verdict {
        public Flag {
            if (!(score > 0)) {
                throw new IllegalArgumentException("score must be above 0, was " + score);
            }
        }
    }
}
