package land.chipmunk.parker2991.nitoribot.nightofnights;

import fluxer4j.Fluxer4JBot;
import fluxer4j.FluxerConfig;
import land.chipmunk.parker2991.nitoribot.nightofnights.boot.GetBotBuildInfo;
import land.chipmunk.parker2991.nitoribot.nightofnights.boot.LoadConfig;
import land.chipmunk.parker2991.nitoribot.nightofnights.boot.LoadRegistries;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandInfo;
import land.chipmunk.parker2991.nitoribot.nightofnights.console.CreateConsole;
import land.chipmunk.parker2991.nitoribot.nightofnights.data.blocks.BlockRegistries;
import land.chipmunk.parker2991.nitoribot.nightofnights.data.buildstring.BotBuildInfo;
import land.chipmunk.parker2991.nitoribot.nightofnights.data.buildstring.RepoCommitInfo;
import land.chipmunk.parker2991.nitoribot.nightofnights.discord.MessageLogger;
import land.chipmunk.parker2991.nitoribot.nightofnights.discord.SlashCommandEvent;
import land.chipmunk.parker2991.nitoribot.nightofnights.fluxer.Messages;
import land.chipmunk.parker2991.nitoribot.nightofnights.util.ComponentUtil;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.interactions.IntegrationType;
import net.dv8tion.jda.api.interactions.InteractionContextType;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.CommandData;
import net.dv8tion.jda.api.interactions.commands.build.Commands;
import net.dv8tion.jda.api.requests.GatewayIntent;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URL;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.EventListener;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.jar.Attributes;
import java.util.jar.Manifest;

import static land.chipmunk.parker2991.nitoribot.nightofnights.console.FileLogging.compress;

public final class Main implements EventListener {
    public static final ExecutorService executorService = Executors.newSingleThreadExecutor();
    public static final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    public static final List<NitoriBot> Bots = new ArrayList<>();
    public static boolean devModeEnabled = false;
    public static RepoCommitInfo repoCommitInfo = null;
    public static BotBuildInfo botBuildInfo = null;
    public static CreateConsole console;
    public static Config config;
    private static final Logger LOGGER = LoggerFactory.getLogger(Main.class);
    public static final List<BlockRegistries> blocks = new LoadRegistries().load();
    public static JDA discordClient;
    public static Fluxer4JBot fluxerClient;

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

    public static String getAttribute (String attribute) {
        String attributeText = null;
        try {
            final Enumeration<URL> resources = Main.class
                .getClassLoader()
                .getResources("META-INF/MANIFEST.MF");
            final Manifest manifest = new Manifest(resources
                .nextElement()
                .openStream());
            final Attributes attributes = manifest.getMainAttributes();
            attributeText = attributes.getValue(attribute);
        } catch (Exception e) {
            LOGGER.error(
                "{}",
                e.getClass(),
                e
            );
        }
        return attributeText;
    }

    void main () {
        try {
            System.setProperty(
                "io.netty.eventLoopThreads",
                "4"
            );

            if (getAttribute("Dev-Mode") != null)
                devModeEnabled = true;

            botBuildInfo = new GetBotBuildInfo().getBuildInfo();
            config = new LoadConfig().loadConfig();
            Config.Options[] bots = config.bots;
            console = new CreateConsole();

            final String codename = ComponentUtil.componentToAnsi(GsonComponentSerializer
                .gson()
                .deserialize(botBuildInfo.buildstring.codename.toString()));

            if (devModeEnabled) {
                botBuildInfo.buildstring.version = botBuildInfo.buildstring.version + "-Dev";
                final String devMessage = String.format(
                    "Starting NitoriBot %s-%s-%s",
                    botBuildInfo.buildstring.version,
                    codename,
                    botBuildInfo.buildstring.build
                );

                LOGGER.info(devMessage);

                LOGGER.warn("Developer mode is enabled! there will be a LOT of verbose output in the console");
                Thread.sleep(4000);
            } else {
                System.out.println("Starting NitoriBot");
            }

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

                if (devModeEnabled)
                    LOGGER.info("Logged into discord with the user " + discordClient
                        .getSelfUser()
                        .getAsTag());
            }

            if (config.fluxer.enabled) {

                FluxerConfig fluxerConfig = FluxerConfig
                    .builder()
                    .fluxerApiBaseUrl("https://fluxer.optmstc.dev/api/v1")
                    .fluxerGatewayUrl("wss://fluxer.optmstc.dev/gateway?v=1&encoding=json")
                    .reconnectAttemptDelay(config.fluxer.reconnectDelay)
                    .enableRateLimiting(config.fluxer.rateLimitEnabled)
                    .build();

                fluxerClient = Fluxer4JBot
                    .builder("Bot " + config.fluxer.token)
                    .config(fluxerConfig)
                    .commandPrefix(config.fluxer.prefix)
                    .build();

                fluxerClient.onMessageCreate(Messages::listener);
                fluxerClient
                    .start()
                    .join();


            }

            for (Config.Options options : bots) {
                final NitoriBot bot = new Client(
                    options,
                    Bots,
                    config
                );
                Bots.add(bot);

                if (devModeEnabled)
                    LOGGER.info(
                        "added {}:{} to the list of bots",
                        bot.options.host,
                        bot.options.port
                    );

                bot.connect();
            }

            final NitoriBot bot = Bots.getFirst();

            /*
            yeah yeah bitch at me for this hce, but for whatever reason it was acting like not all commands was
            registered even though they were
             */

            if (discordClient != null) {

                if (discordClient
                    .retrieveCommands()
                    .complete()
                    .isEmpty()) {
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
            }
        } catch (Exception e) {
            LOGGER.error(
                "{}",
                Main.class,
                e
            );
        }
    }
}