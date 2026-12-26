package ac27.core.check;

/**
 * What a check thinks of one packet.
 *
 * @param suspicion 0 when fine; otherwise how sure the check is, where 1 is an ordinary flag
 * @param reason shown to the player when flagged, so write it for a human
 */
public record Verdict(double suspicion, String reason) {
    private static final Verdict OK = new Verdict(0, "");

    public static Verdict ok() {
        return OK;
    }

    public static Verdict flag(double suspicion, String humanReadableReason) {
        if (!(suspicion > 0) || Double.isInfinite(suspicion)) {
            throw new IllegalArgumentException("suspicion must be a positive number, got " + suspicion);
        }
        if (humanReadableReason == null || humanReadableReason.isBlank()) {
            throw new IllegalArgumentException("a flag needs a reason the player can read");
        }
        return new Verdict(suspicion, humanReadableReason);
    }

    public boolean isFlag() {
        return suspicion > 0;
    }
}
