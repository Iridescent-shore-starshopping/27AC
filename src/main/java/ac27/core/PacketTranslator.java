package ac27.core;

import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.github.retrooper.packetevents.event.SimplePacketListenerAbstract;
import com.github.retrooper.packetevents.event.simple.PacketPlayReceiveEvent;
import com.github.retrooper.packetevents.event.simple.PacketPlaySendEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.player.InteractionHand;
import com.github.retrooper.packetevents.util.Vector3d;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientAttack;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientClickWindow;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientHeldItemChange;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerBlockPlacement;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerDigging;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerFlying;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPong;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientTeleportConfirm;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityVelocity;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerExplosion;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPing;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

/** Turns raw packets into normalized events. Runs on network threads. */
final class PacketTranslator extends SimplePacketListenerAbstract {

    /** Keeps our ping numbers away from the small ones other plugins use. */
    private static final int FIRST_PING = 0x27AC0000;

    private final Function<UUID, PacketInbox> inboxes;
    private final AtomicInteger nextPing = new AtomicInteger(FIRST_PING);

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
        switch (event.getPacketType()) {
            case CLIENT_TICK_END -> inbox.tickEnded();
            case PLAYER_FLYING, PLAYER_POSITION, PLAYER_ROTATION, PLAYER_POSITION_AND_ROTATION ->
                    readMovement(new WrapperPlayClientPlayerFlying(event), inbox);
            case TELEPORT_CONFIRM -> {
                // Since Minecraft 26.3 this packet also says where the client ended up.
                var packet = new WrapperPlayClientTeleportConfirm(event);
                inbox.moved(new Position(packet.getX(), packet.getY(), packet.getZ()));
                inbox.looked(packet.getYaw(), packet.getPitch());
            }
            // Since Minecraft 26.3 the client sends this for hits, misses and digging, but not for using items.
            case PUNCH -> inbox.add(new Incoming.Swung());
            case ATTACK -> inbox.attacked(new WrapperPlayClientAttack(event).getEntityId());
            case PLAYER_DIGGING -> readDigging(new WrapperPlayClientPlayerDigging(event), inbox);
            case PLAYER_BLOCK_PLACEMENT -> {
                var packet = new WrapperPlayClientPlayerBlockPlacement(event);
                var block = packet.getBlockPosition();
                inbox.usedOnBlock(
                        packet.getHand() == InteractionHand.MAIN_HAND, block.getX(), block.getY(), block.getZ());
            }
            case HELD_ITEM_CHANGE -> inbox.add(new Incoming.Ready(
                    new SlotChange(new WrapperPlayClientHeldItemChange(event).getSlot())));
            case CLICK_WINDOW -> inbox.add(new Incoming.Ready(
                    new InventoryClick(new WrapperPlayClientClickWindow(event).getWindowId() == 0)));
            case PONG -> inbox.answeredPing(new WrapperPlayClientPong(event).getId());
            default -> {
            }
        }
    }

    private static void readMovement(WrapperPlayClientPlayerFlying packet, PacketInbox inbox) {
        var location = packet.getLocation();
        if (packet.hasPositionChanged()) {
            inbox.moved(new Position(location.getX(), location.getY(), location.getZ()));
        }
        if (packet.hasRotationChanged()) {
            inbox.looked(location.getYaw(), location.getPitch());
        }
        inbox.claimedOnGround(packet.isOnGround());
    }

    private static void readDigging(WrapperPlayClientPlayerDigging packet, PacketInbox inbox) {
        var block = packet.getBlockPosition();
        switch (packet.getAction()) {
            case START_DIGGING -> inbox.add(new Incoming.DigStarted(block.getX(), block.getY(), block.getZ()));
            case FINISHED_DIGGING -> inbox.add(new Incoming.DigFinished(block.getX(), block.getY(), block.getZ()));
            case CANCELLED_DIGGING -> inbox.add(new Incoming.DigCancelled());
            default -> {
            }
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
                pushed(event, inbox, packet.getVelocity(), false);
            }
        } else if (event.getPacketType() == PacketType.Play.Server.EXPLOSION) {
            var push = new WrapperPlayServerExplosion(event).getKnockback();
            if (push != null) {
                pushed(event, inbox, push, true);
            }
        }
    }

    /** Puts one ping right before the push and one right after it. */
    private void pushed(PacketPlaySendEvent event, PacketInbox inbox, Vector3d speed, boolean addsToCurrentSpeed) {
        int before = nextPing.getAndAdd(2);
        int after = before + 1;
        inbox.pushed(new Knockback(speed.getX(), speed.getY(), speed.getZ(), addsToCurrentSpeed,
                Knockback.Stage.SENT), before, after);
        var user = event.getUser();
        user.sendPacketSilently(new WrapperPlayServerPing(before));
        event.getTasksAfterSend().add(() -> user.sendPacketSilently(new WrapperPlayServerPing(after)));
    }

    private PacketInbox inboxOf(UUID player) {
        return player == null ? null : inboxes.apply(player);
    }
}
