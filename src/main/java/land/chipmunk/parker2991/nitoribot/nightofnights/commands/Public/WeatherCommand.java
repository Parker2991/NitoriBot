package land.chipmunk.parker2991.nitoribot.nightofnights.commands.Public;

import com.google.gson.Gson;
import land.chipmunk.parker2991.nitoribot.nightofnights.Config;
import land.chipmunk.parker2991.nitoribot.nightofnights.NitoriBot;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandContext;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandError;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandInfo;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandTrustLevels;
import land.chipmunk.parker2991.nitoribot.nightofnights.data.https.WeatherData;

import static land.chipmunk.parker2991.nitoribot.nightofnights.util.ComponentUtil.convertColorString;

import net.kyori.adventure.text.Component;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static land.chipmunk.parker2991.nitoribot.nightofnights.util.HttpsClientUtil.getRequest;

public final class WeatherCommand implements CommandInfo {
    @Override
    public CommandTrustLevels getTrustLevel () {
        return CommandTrustLevels.PUBLIC;
    }

    @Override
    public boolean getPlayerChatOnly () {
        return false;
    }


    @Override
    public List<String> getAliases () {
        return List.of("weather");
    }

    @Override
    public String getDescription () {
        return "check the weather in a area";
    }

    @Override
    public List<String> getUsages () {
        return List.of("<location>");
    }

    private final Gson gson = new Gson();

    @Override
    public Component execute (CommandContext context) throws CommandError {
        final NitoriBot bot = context.bot();
        final Config config = bot.config;
        final String args = String.join(
            " ",
            context.args()
        );
        Component component = null;

        try {
            final String response = getRequest(String.format(
                "https://api.weatherapi.com/v1/current.json?key=%s&q=%s",
                config.weatherApiToken,
                args.replace(
                    " ",
                    "%20"
                )
            ));
            final WeatherData parseResponse = gson.fromJson(
                response,
                WeatherData.class
            );
            final var zoneDate = ZonedDateTime.now(ZoneId.of(parseResponse.location.tz_id));
            final var formatTime = DateTimeFormatter.ofPattern("MMMM dd, yyyy hh:mm:ss a");
            final var time = formatTime.format(zoneDate);

            component = Component
                .empty()
                .append(Component.translatable(
                    "%s: %s %s, %s\n",
                    Component
                        .text("Location")
                        .color(convertColorString(config.colors.commands.primary)),
                    Component
                        .text(parseResponse.location.name)
                        .color(convertColorString(config.colors.commands.primary)),
                    Component
                        .text(parseResponse.location.region)
                        .color(convertColorString(config.colors.commands.primary)),
                    Component
                        .text(parseResponse.location.country)
                        .color(convertColorString(config.colors.commands.primary))
                ))
                .append(Component.translatable(
                        "%s: %s, %s\n",
                        Component
                            .text("Coords")
                            .color(convertColorString(config.colors.commands.secondary)),
                        Component
                            .text(parseResponse.location.lat)
                            .color(convertColorString(config.colors.integer)),
                        Component
                            .text(parseResponse.location.lon)
                            .color(convertColorString(config.colors.integer))
                    )

                )
                .append(Component.translatable(
                    "%s: %s (%s)\n",
                    Component
                        .text("Time")
                        .color(convertColorString(config.colors.commands.primary)),
                    Component
                        .text(time)
                        .color(convertColorString(config.colors.commands.primary)),
                    Component
                        .text(parseResponse.location.tz_id)
                        .color(convertColorString(config.colors.commands.primary))
                ))
                .append(Component.translatable(
                    "%s: %s°C, %s°F\n",
                    Component
                        .text("Temp")
                        .color(convertColorString(config.colors.commands.primary)),
                    Component
                        .text(parseResponse.current.temp_c)
                        .color(convertColorString(config.colors.integer)),
                    Component
                        .text(parseResponse.current.temp_f)
                        .color(convertColorString(config.colors.integer))
                ))
                .append(Component.translatable(
                        "%s: %s (kph, %s), %s (mph, %s)\n",
                        Component
                            .text("Wind Speed")
                            .color(convertColorString(config.colors.commands.primary)),
                        Component
                            .text(Math.floor(Double.parseDouble(parseResponse.current.wind_kph)))
                            .color(convertColorString(config.colors.integer)),
                        Component
                            .text(parseResponse.current.wind_dir)
                            .color(convertColorString(config.colors.commands.primary)),
                        Component
                            .text(Math.floor(Double.parseDouble(parseResponse.current.wind_mph)))
                            .color(convertColorString(config.colors.integer)),
                        Component
                            .text(parseResponse.current.wind_dir)
                            .color(convertColorString(config.colors.commands.primary))
                    )

                )
                .append(Component.translatable(
                    "%s: %s\n",
                    Component
                        .text("Condition")
                        .color(convertColorString(config.colors.commands.primary)),
                    Component
                        .text(parseResponse.current.condition.text)
                        .color(convertColorString(config.colors.commands.primary))
                ))
                .append(Component.translatable(
                    "%s: %s",
                    Component
                        .text("Humidity")
                        .color(convertColorString(config.colors.commands.primary)),
                    Component
                        .text(Math.floor(Double.parseDouble(parseResponse.current.humidity)))
                        .color(convertColorString(config.colors.commands.primary))
                ))
                .color(convertColorString(config.colors.commands.tertiary));
        } catch (Exception e) {
            throw new CommandError(Component.text(e.getMessage()));
        }

        return component;
    }
}