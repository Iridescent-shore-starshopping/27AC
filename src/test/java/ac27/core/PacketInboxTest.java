package ac27.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class PacketInboxTest {

    private final PacketInbox inbox = new PacketInbox(new Position(0, 0, 0));

    @Test
    void pingAnswersShowWhenAPushArrives() {
        var push = new Knockback(0.4, 0.4, 0, false, Knockback.Stage.SENT);
        inbox.pushed(push, 10, 11);
        inbox.answeredPing(99);
        inbox.answeredPing(10);
        inbox.answeredPing(11);
        inbox.answeredPing(11);
        assertEquals(List.of(
                new Incoming.Ready(push),
                new Incoming.Ready(push.at(Knockback.Stage.ARRIVING)),
                new Incoming.Ready(push.at(Knockback.Stage.ARRIVED))), drain());
    }

    @Test
    void brokenNumbersAreDropped() {
        inbox.moved(new Position(Double.NaN, 0, 0));
        inbox.looked(Float.POSITIVE_INFINITY, 0);
        inbox.tickEnded();
        var tick = ((Incoming.TickEnded) inbox.poll()).tick();
        assertEquals(new Position(0, 0, 0), tick.position());
        assertEquals(0, tick.yaw());
    }

    @Test
    void floodsAreLimited() {
        for (int i = 0; i < 100_000; i++) {
            inbox.tickEnded();
            inbox.pushed(new Knockback(0, 1, 0, false, Knockback.Stage.SENT), i * 2, i * 2 + 1);
        }
        assertTrue(drain().size() <= 2000);
    }

    private List<Incoming> drain() {
        var items = new ArrayList<Incoming>();
        for (var item = inbox.poll(); item != null; item = inbox.poll()) {
            items.add(item);
        }
        return items;
    }
}
