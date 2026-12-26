package ac27.testing;

import ac27.core.Check;
import ac27.core.CheckType;
import ac27.core.ClientTick;
import ac27.core.Contact;
import ac27.core.Exemption;
import ac27.core.Knockback;
import ac27.core.Movement;
import ac27.core.PlayerEvent;
import ac27.core.PlayerSession;
import ac27.core.Position;
import ac27.core.Snapshot;
import ac27.core.Step;
import ac27.core.Surroundings;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * A pretend player for testing one check without Minecraft. Starts on flat ground at height 0,
 * after the join exemption has ended.
 */
public final class FakePlayer {

    private static final double GROUND_REACH = 0.55;

    private final PlayerSession session;
    private final List<String> flags = new ArrayList<>();
    private Position position = new Position(0, 0, 0);
    private Movement movement = Movement.WALKING;
    private Set<Exemption> causes = Set.of();
    private long clock;
    private long millisPerTick = 50;
    private float pitch;
    private boolean claimsOnGround;

    public FakePlayer(Class<? extends Check> check) {
        session = new PlayerSession(List.of(CheckType.of(check)), (type, error) -> {
            throw error;
        });
        stand(80);
    }

    /** The reasons of all flags so far. */
    public List<String> flags() {
        return List.copyOf(flags);
    }

    public Position position() {
        return position;
    }

    /** Sprinting, sneaking, using an item and so on, from now on. */
    public void setMovement(Movement movement) {
        this.movement = movement;
    }

    /** Things that are true from now on, such as being in a vehicle. Pass nothing to stop. */
    public void setExemptionCauses(Exemption... causes) {
        this.causes = Set.of(causes);
    }

    public void stand(int ticks) {
        for (int i = 0; i < ticks; i++) {
            move(0, 0, 0);
        }
    }

    /** One tick over flat ground: touches the ground at height 0, and nothing above it. */
    public void move(double x, double y, double z) {
        boolean ground = position.y() + y <= GROUND_REACH;
        moveTouching(x, y, z, ground ? new Contact[] {Contact.GROUND} : new Contact[0]);
    }

    /** One tick in which the player touches exactly these things. */
    public void moveTouching(double x, double y, double z, Contact... contacts) {
        position = new Position(position.x() + x, position.y() + y, position.z() + z);
        clock += millisPerTick;
        boolean touchesGround = List.of(contacts).contains(Contact.GROUND);
        var tick = new ClientTick(position, 0, pitch, claimsOnGround || touchesGround, clock);
        feed(new Step.Tick(tick, new Snapshot(Surroundings.of(contacts), movement, causes)));
    }

    /** A normal jump, until landing. */
    public void jump() {
        fall(0.42);
    }

    /** Moves with vanilla gravity until landing at height 0. */
    public void fall(double upwardSpeed) {
        double speed = upwardSpeed;
        do {
            move(0, Math.max(speed, -position.y()), 0);
            speed = (speed - 0.08) * 0.98;
        } while (position.y() > 0);
    }

    /** The server teleports the player. */
    public void teleport(double x, double y, double z) {
        feed(new Step.Teleported());
        position = new Position(x, y, z);
    }

    /** The server pushes the player, and the client has it at once. Move the player yourself afterwards. */
    public void knockback(double x, double y, double z) {
        for (Knockback.Stage stage : Knockback.Stage.values()) {
            event(new Knockback(x, y, z, false, stage));
        }
    }

    /** Anything else the player does, such as {@code new Swing(true)}. Follow it with a tick. */
    public void event(PlayerEvent event) {
        feed(new Step.Happened(event));
    }

    /** From now on, the client always says that it stands on the ground. */
    public void claimGround(boolean claim) {
        claimsOnGround = claim;
    }

    public void look(float newPitch) {
        pitch = newPitch;
    }

    /** How often ticks arrive from now on. 50 is normal. */
    public void setMillisPerTick(long millis) {
        millisPerTick = millis;
    }

    /** The connection stalls before the next tick arrives. */
    public void lag(long millis) {
        clock += millis;
    }

    private void feed(Step step) {
        session.handle(step).forEach(result -> flags.add(result.flag().reason()));
    }
}
