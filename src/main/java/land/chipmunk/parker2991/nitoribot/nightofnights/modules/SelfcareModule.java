package land.chipmunk.parker2991.nitoribot.nightofnights.modules;

import land.chipmunk.parker2991.nitoribot.nightofnights.NitoriBot;
import land.chipmunk.parker2991.nitoribot.nightofnights.listeners.Listener;
import land.chipmunk.parker2991.nitoribot.nightofnights.selfcare.entity.DisplayNameSelfcare;
import land.chipmunk.parker2991.nitoribot.nightofnights.selfcare.entity.GamemodeSelfcare;
import land.chipmunk.parker2991.nitoribot.nightofnights.selfcare.entity.PermissionSelfcare;
import land.chipmunk.parker2991.nitoribot.nightofnights.selfcare.essentials.GodSelfcare;
import land.chipmunk.parker2991.nitoribot.nightofnights.selfcare.essentials.MuteSelfcare;
import land.chipmunk.parker2991.nitoribot.nightofnights.selfcare.extras.CommandSpySelfcare;
import land.chipmunk.parker2991.nitoribot.nightofnights.selfcare.extras.UsernameSelfcare;
import org.geysermc.mcprotocollib.network.packet.Packet;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.GameMode;
import org.geysermc.mcprotocollib.protocol.packet.common.clientbound.ClientboundDisconnectPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.player.ServerboundChangeGameModePacket;
import org.geysermc.mcprotocollib.protocol.packet.login.clientbound.ClientboundLoginFinishedPacket;

import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

public class SelfcareModule implements Listener {
    private final NitoriBot bot;
    public ScheduledFuture<?> timer;
    private PermissionSelfcare permission;
    private GamemodeSelfcare gamemode;
    private MuteSelfcare mute;
    private CommandSpySelfcare commandSpy;
    private UsernameSelfcare username;
    private DisplayNameSelfcare displayName;
    private GodSelfcare god;
    public int entityId;

    public SelfcareModule (NitoriBot bot) {
        this.bot = bot;
        bot.listenerManager.addListener(this);
        loadSelfcare();
    }

    public void loadSelfcare () {
        this.permission = new PermissionSelfcare(bot);
        this.gamemode = new GamemodeSelfcare(bot);
        this.mute = new MuteSelfcare(bot);
        this.commandSpy = new CommandSpySelfcare(bot);
        this.username = new UsernameSelfcare(bot);
        this.displayName = new DisplayNameSelfcare(bot);
        //this.god = new GodSelfcare(bot);
    }

    @Override
    public void packetReceived (Packet packet) {
        switch (packet) {
            case ClientboundLoginFinishedPacket p -> login(p);
            case ClientboundDisconnectPacket p -> disconnect(p);
            default -> {
            }
        }
    }

    public void login (ClientboundLoginFinishedPacket packet) {
        if (bot.options.mode.equals("totalfreedom"))
            return;
        timer = bot.scheduler.scheduleAtFixedRate(
            () -> {
                if (permission.permLevel < 2 && bot.loggedIn)
                    bot.chat.command("minecraft:op @s[type=player]");
                else if (gamemode.gamemode != 1)
                    bot.session.send(new ServerboundChangeGameModePacket(GameMode.CREATIVE));

                else if (mute.muted) bot.core.run("essentials:unmute " + bot.profile.getIdAsString());
                else if (!commandSpy.enabled) bot.core.run(String.format("commandspy %s on", bot.profile.getIdAsString()));
                else if (username.usernameChanged) bot.chat.command("username " + bot.profile.getName());
                else if (displayName.rankChanged) bot.chat.command("prefix off");
                else if (displayName.displayNameChanged) bot.core.run(String.format("essentials:nick %s off", bot.profile.getIdAsString()));
               // else if (!god.enabled) bot.core.run(String.format("essentials:god %s on", bot.profile.getName()));
            },
            0,
            bot.options.selfcareInterval,
            TimeUnit.MILLISECONDS
        );
    }

    public void disconnect (ClientboundDisconnectPacket event) {
        timer.cancel(true);
    }
}