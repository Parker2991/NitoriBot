package land.chipmunk.parker2991.nitoribot.nightofnights.commands.Public;

import land.chipmunk.parker2991.nitoribot.nightofnights.NitoriBot;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandContext;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandInfo;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandSource;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandTrustLevels;
import land.chipmunk.parker2991.nitoribot.nightofnights.data.PlayerProfileData;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.object.ObjectContents;
import net.kyori.adventure.text.object.PlayerHeadObjectContents;

import java.util.ArrayList;
import java.util.List;

import static land.chipmunk.parker2991.nitoribot.nightofnights.util.ComponentUtil.convertColorString;

public final class ListCommand implements CommandInfo {

    @Override
    public CommandTrustLevels getTrustLevel () {
        return CommandTrustLevels.PUBLIC;
    }

    @Override
    public List<String> getAliases () {
        return List.of(
            "list",
            "pl",
            "playerlist"
        );
    }

    @Override
    public String getDescription () {
        return "see the list of players";
    }

    @Override
    public List<String> getUsages () {
        return null;
    }

    @Override
    public boolean getPlayerChatOnly () {
        return false;
    }


    @Override
    public Component execute (CommandContext context) {
        NitoriBot bot = context.bot();
        CommandSource source = context.source();
        Component component = null;
        Component playerComponent = null;
        List<Component> playersComponent = new ArrayList<>();

        playerComponent = Component
            .translatable(
                "%s: (%s)\n",
                Component
                    .text("Players")
                    .color(convertColorString(bot.config.colors.commands.primary)),
                Component
                    .text(bot.players.list.size())
                    .color(convertColorString(bot.config.colors.integer))
            )
            .color(convertColorString(bot.config.colors.commands.tertiary));


        for (PlayerProfileData player : bot.players.list) {
            //TranslatableComponent displayName = (TranslatableComponent) player.displayName();
            playersComponent.add(Component
                .translatable(
                    "%s %s › %s",
                    Component
                        .object(ObjectContents.playerHead(player.profile.getName()))
                        .color(NamedTextColor.WHITE),
                    player.displayName.color(NamedTextColor.WHITE),
                    Component
                        .text(player.uuid.toString())
                        .color(convertColorString(bot.config.colors.commands.secondary))
                )
                .color(convertColorString(bot.config.colors.commands.tertiary)));
        }

        component = Component
            .empty()
            .append(playerComponent)
            .append(Component.join(
                JoinConfiguration.newlines(),
                playersComponent
            ));

        return Component
            .empty()
            .append(component);
    }
}
