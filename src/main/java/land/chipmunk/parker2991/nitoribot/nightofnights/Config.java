package land.chipmunk.parker2991.nitoribot.nightofnights;

import java.util.List;

public final class Config {
    public final Colors colors = new Colors();
    public final Core core = new Core();
    public final Console console = new Console();
    public final Options[] bots = new Options[]{};
    public List<String> prefixes;
    public final Keys keys = new Keys();
    public final Discord discord = new Discord();
    public final Fluxer fluxer = new Fluxer();
    public String weatherApiToken;

    public static class Fluxer {
        public String token;
        public boolean enabled;
        public String prefix;
        public int reconnectDelay;
        public boolean rateLimitEnabled;
        public String invite;
        public final FluxerRoles roles = new FluxerRoles();
    }

    public static class FluxerRoles {
        public long trusted;
        public long admin;
        public long owner;
    }

    public static class DiscordRoles {
        public String trusted;
        public String admin;
        public String owner;
    }

    public static class Discord {
        public String token;
        public boolean enabled;
        public String prefix;
        public String invite;
        public final DiscordRoles roles = new DiscordRoles();
    }

    public static class Keys {
        public String trusted;
        public String admin;
        public String owner;
    }

    public static class Core {
        public boolean itemRefill;
        public final Area area = new Area();
        public String coreName;
    }

    public static class Area {
        public final Position start = new Position();
        public final Position end = new Position();
    }

    public static class Position {
        public int x;
        public int y;
        public int z;
    }

    public static class CommandColors {
        public String primary;
        public String secondary;
        public String tertiary;
    }

    public static class HelpCommandColors {
        public String Public;
        public String trusted;
        public String admin;
        public String owner;
        public String console;
    }

    public static class Console {
        public String prefix;
    }

    public static class Colors {
        public final CommandColors commands = new CommandColors();
        public final HelpCommandColors help = new HelpCommandColors();
        public String integer;
    }

    public static class Options {
        public String host;
        public int port;
        public boolean useProxy;
        public String serverName;
        public boolean isPrivate;
        public String username;
        public String discordChannelId;
        public long fluxerChannelId;
        public int reconnectDelay;
        public int selfcareInterval;
        public String mode;
        public boolean useMiniMessage;
    }
}
