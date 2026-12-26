package ac27.core;

import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.github.retrooper.packetevents.event.SimplePacketListenerAbstract;
import com.github.retrooper.packetevents.event.simple.PacketPlayReceiveEvent;
import com.github.retrooper.packetevents.event.simple.PacketPlaySendEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.util.Vector3d;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerFlying;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientTeleportConfirm;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityVelocity;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerExplosion;
import java.util.UUID;
import java.util.function.Function;

/** Turns raw packets into normalized events. Runs on network threads. */
final class PacketTranslator extends SimplePacketListenerAbstract {

    private final Function<UUID, PacketInbox> inboxes;

    PacketTranslator(Function<UUID, PacketInbox> inboxes) {
        super(PacketListenerPriority.MONITOR);
        this.inboxes = inboxes;
    }

    @Override
    public void onPacketPlayReceive(PacketPlayReceiveEvent event) {
        var inbox = inboxOf(event.getUser().getUUID());
        if (inbox == null) {
            return;
        }
        if (event.getPacketType() == PacketType.Play.Client.CLIENT_TICK_END) {
            inbox.tickEnded();
        } else if (event.getPacketType() == PacketType.Play.Client.TELEPORT_CONFIRM) {
            // Since Minecraft 26.3 this packet also says where the client ended up.
            var packet = new WrapperPlayClientTeleportConfirm(event);
            inbox.moved(new Position(packet.getX(), packet.getY(), packet.getZ()));
        } else if (WrapperPlayClientPlayerFlying.isFlying(event.getPacketType())) {
            var packet = new WrapperPlayClientPlayerFlying(event);
            if (packet.hasPositionChanged()) {
                var location = packet.getLocation();
                inbox.moved(new Position(location.getX(), location.getY(), location.getZ()));
            }
            inbox.claimedOnGround(packet.isOnGround());
        }
    }

    @Override
    public void onPacketPlaySend(PacketPlaySendEvent event) {
        var inbox = inboxOf(event.getUser().getUUID());
        if (inbox == null) {
            return;
        }
        if (event.getPacketType() == PacketType.Play.Server.ENTITY_VELOCITY) {
            var packet = new WrapperPlayServerEntityVelocity(event);
            if (packet.getEntityId() == event.getUser().getEntityId()) {
                inbox.knockedBack(knockback(packet.getVelocity(), false));
            }
        } else if (event.getPacketType() == PacketType.Play.Server.EXPLOSION) {
            var push = new WrapperPlayServerExplosion(event).getKnockback();
            if (push != null) {
                inbox.knockedBack(knockback(push, true));
            }
        }
    }

    private static Knockback knockback(Vector3d speed, boolean addsToCurrentSpeed) {
        return new Knockback(speed.getX(), speed.getY(), speed.getZ(), addsToCurrentSpeed);
    }

    private PacketInbox inboxOf(UUID player) {
        return player == null ? null : inboxes.apply(player);
    }
}
