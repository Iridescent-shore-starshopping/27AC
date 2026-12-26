package ac27.core;

/** Follows what a player's hands are doing, so that a swing can be told apart from a click. */
final class Hands {

    /** After digging, the client keeps swinging for a few ticks while the button is held. */
    private static final int BUSY_AFTER_DIGGING = 8;

    private boolean digging;
    private double progress;
    private double lastSpeed;
    private int digTicks;
    private int busyTicks;

    /** @param speed how much of the block breaks per tick; 1 or more breaks it at once */
    void startDigging(double speed) {
        digging = speed < 1;
        progress = 0;
        digTicks = 0;
        lastSpeed = speed;
        busyTicks = BUSY_AFTER_DIGGING;
    }

    boolean isDigging() {
        return digging;
    }

    /** Returns null if the player wasn't digging. */
    BlockBroken finishDigging() {
        if (!digging) {
            return null;
        }
        stopDigging();
        return new BlockBroken(progress, digTicks);
    }

    void stopDigging() {
        digging = false;
        busyTicks = BUSY_AFTER_DIGGING;
    }

    Swing swing() {
        return new Swing(!digging && busyTicks == 0);
    }

    /** @param speed the current digging speed; ignored if the player isn't digging */
    void tick(double speed) {
        if (digging) {
            // The faster of two samples, because landing or a new effect may have come in between.
            progress += Math.max(speed, lastSpeed);
            lastSpeed = speed;
            digTicks++;
        }
        if (busyTicks > 0) {
            busyTicks--;
        }
    }
}
