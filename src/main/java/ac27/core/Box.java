package ac27.core;

/** A hitbox in the world. */
record Box(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {

    /** Blocks from the point to the nearest part of the box, or 0 if it is inside. */
    double distance(double x, double y, double z) {
        double dx = x - clamp(x, minX, maxX);
        double dy = y - clamp(y, minY, maxY);
        double dz = z - clamp(z, minZ, maxZ);
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    /** Degrees between a look direction and the nearest part of the box, or 0 if inside. */
    double angle(double x, double y, double z, float yaw, float pitch) {
        double dx = clamp(x, minX, maxX) - x;
        double dy = clamp(y, minY, maxY) - y;
        double dz = clamp(z, minZ, maxZ) - z;
        double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (length < 1e-6) {
            return 0;
        }
        double yawRadians = Math.toRadians(yaw);
        double pitchRadians = Math.toRadians(pitch);
        double lookX = -Math.sin(yawRadians) * Math.cos(pitchRadians);
        double lookY = -Math.sin(pitchRadians);
        double lookZ = Math.cos(yawRadians) * Math.cos(pitchRadians);
        double cosine = (dx * lookX + dy * lookY + dz * lookZ) / length;
        return Math.toDegrees(Math.acos(clamp(cosine, -1, 1)));
    }

    private static double clamp(double value, double min, double max) {
        return Math.min(Math.max(value, min), max);
    }
}
