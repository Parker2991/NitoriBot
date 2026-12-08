package land.chipmunk.parker2991.nitoribot.nightofnights.modules;

import land.chipmunk.parker2991.nitoribot.nightofnights.Main;
import land.chipmunk.parker2991.nitoribot.nightofnights.NitoriBot;
import land.chipmunk.parker2991.nitoribot.nightofnights.listeners.Listener;
import org.cloudburstmc.math.vector.Vector3d;
import org.geysermc.mcprotocollib.network.packet.Packet;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.entity.player.ClientboundPlayerPositionPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.level.ServerboundAcceptTeleportationPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.player.ServerboundMovePlayerPosPacket;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

public final class PositionModule implements Listener {
    private static final Logger LOGGER = LoggerFactory.getLogger(PositionModule.class);
    private final NitoriBot bot;

    public ScheduledFuture<?> timer;
    public Vector3d positionData;
    private int i = 0;
    private int x;
    private int z;

    public PositionModule (NitoriBot bot) {
        this.bot = bot;

        bot.listenerManager.addListener(this);
    }

    @Override
    public void packetReceived (Packet packet) {
        if (packet instanceof ClientboundPlayerPositionPacket)
            packetReceived((ClientboundPlayerPositionPacket) packet);
    }

    public void packetReceived (ClientboundPlayerPositionPacket packet) {
        Vector3d getPosition = packet.getPosition();

        x = (int) Math.round(getPosition.getX());
        int y = (int) Math.round(getPosition.getY());
        z = (int) Math.round(getPosition.getZ());

        positionData = Vector3d.from(packet.getPosition());

        if (Main.devModeEnabled)
            LOGGER.info(positionData.toString());

        if (bot.options.mode.equals("totalfreedom")) {
            if (i < 5)
                timer = bot.scheduler.scheduleAtFixedRate(
                    () -> {
                        System.out.println(i);
                        x += 1;
                        z += 1;

                        bot.session.send(new ServerboundMovePlayerPosPacket(
                            false,
                            false,
                            x,
                            y,
                            z
                        ));
                        System.out.println("moved");
                        System.out.println(x);
                        i++;
                        if (i > 5)
                            timer.cancel(true);
                    },
                    5000,
                    5000,
                    TimeUnit.MILLISECONDS
                );
        }

        bot.session.send(new ServerboundAcceptTeleportationPacket(
            packet.getId(),
            packet
                .getPosition()
                .getX(),
            packet
                .getPosition()
                .getY(),
            packet
                .getPosition()
                .getZ(),
            packet.getXRot(),
            packet.getYRot()
        ));

        for (Listener listener : bot.listenerManager.listeners()) {
            if (!Objects.equals(
                bot.options.mode,
                "kaboom"
            ))
                return;
            listener.botMoved();
        }
    }
}