package uk.firedev.daisylib.plugin;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import org.jetbrains.annotations.ApiStatus;
import uk.firedev.daisylib.DaisyLibPlugin;

@ApiStatus.Internal
public class MainCommand {

    public static LiteralCommandNode<CommandSourceStack> get() {
        return Commands.literal("daisylib")
            .requires(stack -> stack.getSender().hasPermission("daisylib.command"))
            .then(reload())
            .build();
    }

    private static LiteralArgumentBuilder<CommandSourceStack> reload() {
        return Commands.literal("reload")
            .executes(ctx -> {
                DaisyLibPlugin.get().reload();
                ctx.getSource().getSender().sendRichMessage("<aqua>[DaisyLib] <white>Successfully reloaded the plugin.");
                return 1;
            });
    }

}
