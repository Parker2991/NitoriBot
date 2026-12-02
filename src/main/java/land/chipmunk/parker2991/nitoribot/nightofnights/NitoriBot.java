package land.chipmunk.parker2991.nitoribot.nightofnights;

import jdk.jshell.JShell;
import land.chipmunk.code.kaboomstandardsorganization.messaginglib.mcprotocollib.Injector;
import land.chipmunk.code.kaboomstandardsorganization.messaginglib.mcprotocollib.MCProtocolLibMessagingEntrypoint;
import land.chipmunk.code.kaboomstandardsorganization.messaginglib.mcprotocollib.MCProtocolLibMessenger;
import land.chipmunk.parker2991.nitoribot.nightofnights.boot.GetProxiesList;
import land.chipmunk.parker2991.nitoribot.nightofnights.chatattestation.ChatAttestation;
import land.chipmunk.parker2991.nitoribot.nightofnights.console.CreateConsole;
import land.chipmunk.parker2991.nitoribot.nightofnights.console.logger.LoggerManager;
import land.chipmunk.parker2991.nitoribot.nightofnights.data.buildstring.BotBuildInfo;
import land.chipmunk.parker2991.nitoribot.nightofnights.data.buildstring.RepoCommitInfo;
import land.chipmunk.parker2991.nitoribot.nightofnights.listeners.Listener;
import land.chipmunk.parker2991.nitoribot.nightofnights.listeners.ListenerManager;
import land.chipmunk.parker2991.nitoribot.nightofnights.modules.*;
import static land.chipmunk.parker2991.nitoribot.nightofnights.util.UsernameGenUtil.generateUsername;
import net.dv8tion.jda.api.JDA;
import net.lenni0451.lambdaevents.AHandler;
import net.lenni0451.lambdaevents.EventHandler;
import net.lenni0451.lambdaevents.IGenerator;
import net.lenni0451.lambdaevents.LambdaManager;
import net.lenni0451.lambdaevents.generator.LambdaMetaFactoryGenerator;
import net.lenni0451.lambdaevents.generator.ReflectionGenerator;
import org.geysermc.mcprotocollib.auth.GameProfile;
import org.geysermc.mcprotocollib.network.BuiltinFlags;
import org.geysermc.mcprotocollib.network.event.session.SessionAdapter;
import org.geysermc.mcprotocollib.network.factory.ClientNetworkSessionFactory;
import org.geysermc.mcprotocollib.network.netty.DefaultPacketHandlerExecutor;
import org.geysermc.mcprotocollib.network.session.ClientNetworkSession;
import org.geysermc.mcprotocollib.protocol.MinecraftConstants;
import org.geysermc.mcprotocollib.protocol.MinecraftProtocol;
import org.geysermc.mcprotocollib.protocol.data.game.PlayerListEntry;
import org.geysermc.mcprotocollib.protocol.data.game.PlayerListEntryAction;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundPlayerInfoUpdatePacket;

import java.io.IOException;
import java.lang.reflect.Method;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;

public class NitoriBot extends SessionAdapter implements MCProtocolLibMessagingEntrypoint {
    public final LoggerManager logger = new LoggerManager();
    public final CreateConsole console = Main.console;
    public final ListenerManager listenerManager = new ListenerManager();
    public final ScheduledExecutorService scheduler = Main.scheduler;
    public final BotBuildInfo botBuildInfo = Main.botBuildInfo;
    public final RepoCommitInfo repoCommitInfo = Main.repoCommitInfo;
    public Config config;
    public Config.Options options;
    public List<NitoriBot> bots;
    public ChatModule chat;
    public PositionModule position;
    public CommandCoreModule core;
    public PlayerListModule players;
    public RegistryModule registry;
    public ValidationModule validation;
    public String username;
    public boolean loggedIn = false;
    public int entityId;
    public ClientNetworkSession session;
    public GameProfile profile;
    public CommandManagerModule commandManager;
    public MCServerModule mcServer;
    public WorldModule world;
    public TabCompleteModule tabComplete;
    public CloopModule cloop;
    public ExtrasMessagingModule extrasMessaging;
    public List<?> modules;
    public DiscordModule discord;
    public final Map<Object, JShell> evalStorage = new HashMap<>();

    public void addServer (String host, int port, String discordChannelId, String username, boolean useProxy) {
        // this function is here for shits and giggles
        Config.Options botOptions = new Config.Options();
        botOptions.host = host;
        botOptions.port = port;
        botOptions.username = username;
        botOptions.discordChannelId = discordChannelId;
        botOptions.isPrivate = false;
        botOptions.reconnectDelay = 6000;
        botOptions.serverName = "test";
        botOptions.useProxy = useProxy;
        botOptions.useMiniMessage = false;

        try {
            NitoriBot client = new Client(
                botOptions,
                bots,
                config
            );

           // Main.Bots.add(client);

            client.connect();
        } catch (Exception ignore) {}
    }

    public void stop () {
        session.removeListener(this);
        listenerManager.clearListener();
        session.disconnect("Killing Bot Process");
    }

    public void getBotProfileChanges(ClientboundPlayerInfoUpdatePacket packet) {
        EnumSet<PlayerListEntryAction> actions = packet.getActions();

        for (PlayerListEntryAction action : actions) {
            for (PlayerListEntry entry : packet.getEntries()) {
                switch (action) {
                    case PlayerListEntryAction.UPDATE_LISTED -> {
                        if (entry.getProfileId().equals(profile.getId())) {
                            for (Listener listener : listenerManager.listeners) {
                                listener.botUsernameUpdated(entry.getProfile().getName());
                            }
                        }
                    }
                    case PlayerListEntryAction.UPDATE_DISPLAY_NAME -> {
                        if (entry.getProfileId().equals(profile.getId())) {
                            for (Listener listener : listenerManager.listeners) {
                                listener.botDisplayUpdated(entry.getDisplayName());
                            }
                        }
                    }
                }
            }
        }
    }

    public void connect () throws IOException {
        if (options.username == null) username = generateUsername();
        else username = options.username;
        final MinecraftProtocol protocol = new MinecraftProtocol(username);
        DefaultPacketHandlerExecutor.USE_EVENT_LOOP_FOR_PACKETS = false;

        if (options.useProxy)
            session = ClientNetworkSessionFactory
                .factory()
                .setAddress(
                    options.host,
                    options.port
                )
                .setProxy(new GetProxiesList().randomProxyIp())
                .setProtocol(protocol)
                .create();

        else
            session = ClientNetworkSessionFactory
                .factory()
                .setAddress(
                    options.host,
                    options.port
                )
                .setProtocol(protocol)
                .create();
        Injector.inject(
            session,
            this
        );
        ChatAttestation.inject(session);
        session.addListener(this);
        session.connect(false);
    }

    @Override
    public void onRegistrationAvailable (MCProtocolLibMessenger messenger) {
        // stub
    }

    public NitoriBot () {
    }
}
