package land.chipmunk.parker2991.nitoribot.nightofnights.discord;

import land.chipmunk.parker2991.nitoribot.nightofnights.NitoriBot;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandInfo;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandMessageSource;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandSource;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.interactions.commands.OptionMapping;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NonNull;

import static land.chipmunk.parker2991.nitoribot.nightofnights.util.ComponentUtil.componentToAnsi;

public final class SlashCommandEvent extends ListenerAdapter {
    private final NitoriBot bot;

    @Override
    public void onSlashCommandInteraction (@NonNull SlashCommandInteractionEvent event) {
        for (CommandInfo commands : bot.commandManager.commands) {
            if (event
                .getName()
                .equals(commands
                    .getAliases()
                    .getFirst())) {
                final String content = event.getOption(
                    "content",
                    OptionMapping::getAsString
                );
                String command;
                if (content == null)
                    command = event.getName();
                else
                    command = event.getName() + " " + content;
                final CommandSource source = new CommandSource(
                    null,
                    event,
                    CommandMessageSource.DISCORD,
                    null,
                    null
                );
                final Component output = bot.commandManager.executeString(
                    source,
                    command
                );

                final String message = "```ansi\n" + componentToAnsi(output) + "\n```";
                event
                    .reply(message)
                    .queue();
            }
        }
    }

    public SlashCommandEvent (NitoriBot bot) {
        this.bot = bot;
    }
}