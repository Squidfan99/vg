package com.joel4848.visibleghosts.command;

import com.joel4848.visibleghosts.network.ServerNetworking;
import com.joel4848.visibleghosts.network.VisibleGhostsPackets.OverrideState;
import com.joel4848.visibleghosts.server.OverrideManager;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;

import java.util.Collection;

public final class ServerVisibleGhostsCommand {

    public static void register() {
        CommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess, environment) -> {
                    registerUnder(dispatcher, "visibleghostsadmin");
                    registerUnder(dispatcher, "vga");
                });
    }

    private static void registerUnder(CommandDispatcher<CommandSourceStack> dispatcher,
                                      String root) {
        dispatcher.register(
                Commands.literal(root)
                        .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_MODERATOR))
                        .then(Commands.literal("overrideVisibility")
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .then(Commands.literal("visible")
                                                .executes(ctx -> applyOverride(ctx, OverrideState.VISIBLE)))
                                        .then(Commands.literal("invisible")
                                                .executes(ctx -> applyOverride(ctx, OverrideState.INVISIBLE)))
                                        .then(Commands.literal("none")
                                                .executes(ctx -> applyOverride(ctx, OverrideState.NONE)))
                                )
                        )
        );
    }

    private static int applyOverride(CommandContext<CommandSourceStack> ctx, OverrideState state)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {

        Collection<ServerPlayer> targets =
                EntityArgument.getPlayers(ctx, "targets");

        for (ServerPlayer player : targets) {
            OverrideManager.setOverride(player.getUUID(), state);
            ServerNetworking.sendOverrideTo(player, state);
        }

        String stateLabel = switch (state) {
            case VISIBLE   -> "visible (transparent)";
            case INVISIBLE -> "invisible (fully hidden)";
            case NONE      -> "none (player's own setting)";
        };

        Component feedback;
        if (targets.size() == 1) {
            ServerPlayer only = targets.iterator().next();
            feedback = Component.literal("[Visible Ghosts] ").withStyle(ChatFormatting.LIGHT_PURPLE)
                    .append(Component.literal("Set override for ").withStyle(ChatFormatting.AQUA))
                    .append(Component.literal(only.getPlainTextName()).withStyle(ChatFormatting.YELLOW))
                    .append(Component.literal(" to ").withStyle(ChatFormatting.AQUA))
                    .append(Component.literal(stateLabel).withStyle(ChatFormatting.GOLD));
        } else {
            feedback = Component.literal("[Visible Ghosts] ").withStyle(ChatFormatting.LIGHT_PURPLE)
                    .append(Component.literal("Set override for ").withStyle(ChatFormatting.AQUA))
                    .append(Component.literal(targets.size() + " players").withStyle(ChatFormatting.YELLOW))
                    .append(Component.literal(" to ").withStyle(ChatFormatting.AQUA))
                    .append(Component.literal(stateLabel).withStyle(ChatFormatting.GOLD));
        }

        ctx.getSource().sendSuccess(() -> feedback, true);
        return targets.size();
    }

    private ServerVisibleGhostsCommand() {}
}