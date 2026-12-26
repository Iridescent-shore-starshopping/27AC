package ac27.core;

/** A point in the world, in blocks. */
public record Position(double x, double y, double z) {

    boolean isFinite() {
        return Double.isFinite(x) && Double.isFinite(y) && Double.isFinite(z);
    }
}
