package land.chipmunk.parker2991.nitoribot.nightofnights;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import land.chipmunk.parker2991.nitoribot.nightofnights.boot.GetBotBuildInfo;
import land.chipmunk.parker2991.nitoribot.nightofnights.boot.LoadConfig;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandInfo;
import land.chipmunk.parker2991.nitoribot.nightofnights.console.CreateConsole;
import land.chipmunk.parker2991.nitoribot.nightofnights.data.blocks.BlockRegistries;
import land.chipmunk.parker2991.nitoribot.nightofnights.data.buildstring.BotBuildInfo;
import land.chipmunk.parker2991.nitoribot.nightofnights.data.buildstring.RepoCommitInfo;
import land.chipmunk.parker2991.nitoribot.nightofnights.discord.MessageLogger;
import land.chipmunk.parker2991.nitoribot.nightofnights.discord.SlashCommandEvent;
import land.chipmunk.parker2991.nitoribot.nightofnights.util.ComponentUtil;

import static land.chipmunk.parker2991.nitoribot.nightofnights.console.FileLogging.compress;

import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.events.GenericEvent;
import net.dv8tion.jda.api.events.session.ReadyEvent;
import net.dv8tion.jda.api.interactions.IntegrationType;
import net.dv8tion.jda.api.interactions.InteractionContextType;
import net.dv8tion.jda.api.interactions.commands.ICommandReference;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.CommandData;
import net.dv8tion.jda.api.interactions.commands.build.Commands;
import net.dv8tion.jda.api.requests.GatewayIntent;
import net.dv8tion.jda.api.requests.restaction.CommandListUpdateAction;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStreamReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.EventListener;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import java.util.stream.Collectors;

public final class Main implements EventListener {
    private static final Gson GSON = new Gson();
    public static final ExecutorService executorService = Executors.newSingleThreadExecutor();
    public static final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    public static final List<NitoriBot> Bots = new ArrayList<>();
    public static RepoCommitInfo repoCommitInfo = null;
    public static BotBuildInfo botBuildInfo = null;
    public static CreateConsole console;
    public static Config config;
    private static final Logger LOGGER = LoggerFactory.getLogger(Main.class);
    public static final List<BlockRegistries> blocks = new ArrayList<>();

    public static JDA discordClient;

    static {
        final List<BlockRegistries> registries = new ArrayList<>();
        final List<BlockRegistries> blockRegistries = new ArrayList<>();
        final Reader blockRegistryReader = new InputStreamReader(Main.class.getResourceAsStream("/blocks" + ".json"));
        final Reader registriesReader = new InputStreamReader(Main.class.getResourceAsStream("/registries" + ".json"));
        final Map<?, ?> map = GSON.fromJson(
            blockRegistryReader,
            Map.class
        );

        for (Map.Entry<?, ?> entry : map.entrySet()) {
            String json = GSON.toJson(entry.getValue());
            final BlockRegistries parsed = GSON.fromJson(
                json,
                BlockRegistries.class
            );
            parsed.block = entry
                .getKey()
                .toString();
            registries.add(parsed);
        }
        final JsonElement parseRegistries = JsonParser.parseReader(registriesReader);
        final JsonElement itemArray = parseRegistries
            .getAsJsonObject()
            .get("minecraft:item")
            .getAsJsonObject()
            .get("entries");
        final JsonElement blockArray = parseRegistries
            .getAsJsonObject()
            .get("minecraft:block")
            .getAsJsonObject()
            .get("entries");
        final Map<?, ?> blockEntrySet = GSON.fromJson(
            blockArray,
            Map.class
        );
        final Map<?, ?> itemEntrySet = GSON.fromJson(
            itemArray,
            Map.class
        );

        for (Map.Entry<?, ?> entry : blockEntrySet.entrySet()) {
            String key = entry
                .getKey()
                .toString();
            for (BlockRegistries block : registries) {
                if (block.block.equals(key)) {
                    final JsonObject json = JsonParser
                        .parseString(entry
                            .getValue()
                            .toString())
                        .getAsJsonObject();
                    block.blockId = (int) Float.parseFloat(json
                        .get("protocol_id")
                        .getAsString());
                    blockRegistries.add(block);
                }
            }
        }

        for (Map.Entry<?, ?> entry : itemEntrySet.entrySet()) {
            final String key = entry
                .getKey()
                .toString();
            for (BlockRegistries block : blockRegistries) {
                final JsonObject json = JsonParser
                    .parseString(entry
                        .getValue()
                        .toString())
                    .getAsJsonObject();

                if (block.block.equals(key)) {
                    block.itemId = (int) Float.parseFloat(json
                        .get("protocol_id")
                        .getAsString());
                    blocks.add(block);
                }
            }
        }
    }

    public static void stop () {
        for (final NitoriBot eachBot : Bots) {
            eachBot.stop();
        }

        if (config.discord.enabled) {
            discordClient.shutdown();
        }

        executorService.shutdown();
        scheduler.shutdown();

        compress();
        System.exit(1);
    }

    void main () {
        try {
            System.setProperty(
                "io.netty.eventLoopThreads",
                "4"
            );

            botBuildInfo = new GetBotBuildInfo().getBuildInfo();
            config = new LoadConfig().loadConfig();
            Config.Options[] bots = config.bots;
            console = new CreateConsole();
            System.out.println("Starting NitoriBot " + ComponentUtil.componentToAnsi(GsonComponentSerializer
                .gson()
                .deserialize(botBuildInfo.buildstring.codename.toString())));

            if (config.discord.enabled) {
                JDABuilder builder = JDABuilder.createDefault(config.discord.token);
                builder.enableIntents(
                    GatewayIntent.MESSAGE_CONTENT,
                    GatewayIntent.DIRECT_MESSAGES,
                    GatewayIntent.GUILD_MEMBERS
                );

                discordClient = builder.build();
                discordClient.addEventListener(new MessageLogger(discordClient));
                discordClient.awaitReady();
            }

            for (Config.Options options : bots) {
                final NitoriBot bot = new Client(
                    options,
                    Bots,
                    config
                );
                Bots.add(bot);
                bot.connect();
            }

            final NitoriBot bot = Bots.getFirst();

            /*
            yeah yeah bitch at me for this hce, but for whatever reason it was acting like not all commands was
            registered even though they were
             */

            if (discordClient.retrieveCommands().complete().isEmpty()) {
                LOGGER.warn("No Slash command are registered! registering them now...");
                List<CommandData> commands = new ArrayList<>();

                for (CommandInfo command : bot.commandManager.commands) {
                    scheduler.schedule(
                        () -> {
                            commands.add(Commands
                                .slash(
                                    command
                                        .getAliases()
                                        .getFirst(),
                                    command.getDescription()
                                )
                                .addOption(
                                    OptionType.STRING,
                                    "content",
                                    "arguments"
                                )
                                .setContexts(
                                    InteractionContextType.BOT_DM,
                                    InteractionContextType.GUILD,
                                    InteractionContextType.PRIVATE_CHANNEL
                                )
                                .setIntegrationTypes(
                                    IntegrationType.GUILD_INSTALL,
                                    IntegrationType.USER_INSTALL
                                )

                            );
                        },
                        2500,
                        TimeUnit.MILLISECONDS
                    );
                }

                scheduler.schedule(
                    () -> {
                        discordClient
                            .updateCommands()
                            .addCommands(commands)
                            .queue();
                    },
                    3000,
                    TimeUnit.MILLISECONDS
                );
            }
            discordClient.addEventListener(new SlashCommandEvent(bot));
        } catch (Exception e) {
            LOGGER.error(
                "{}",
                Main.class,
                e
            );
        }
    }
}