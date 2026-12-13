package com.joel4848.visibleghosts.command;

import com.joel4848.visibleghosts.config.ModConfig;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;

public class VisibleGhostsCommand {

    public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
        // Build the sub-command tree once and register it under both aliases.
        registerUnder(dispatcher, "visibleghosts");
        registerUnder(dispatcher, "vg");
    }

    private static void registerUnder(CommandDispatcher<FabricClientCommandSource> dispatcher,
                                      String root) {
        dispatcher.register(
                literal(root)
                        .then(literal("renderInvisiblePlayers")
                                .executes(VisibleGhostsCommand::getRenderInvisiblePlayers)
                                .then(argument("true|false", BoolArgumentType.bool())
                                        .executes(VisibleGhostsCommand::setRenderInvisiblePlayers)))
                        .then(literal("ghostTransparency")
                                .executes(VisibleGhostsCommand::getGhostTransparency)
                                .then(argument("0-255", IntegerArgumentType.integer(0, 255))
                                        .executes(VisibleGhostsCommand::setGhostTransparency)))
        );
    }

    // ── renderInvisiblePlayers ────────────────────────────────────────────────

    private static int getRenderInvisiblePlayers(CommandContext<FabricClientCommandSource> context) {
        boolean enabled = ModConfig.getInstance().isRenderInvisiblePlayers();

        Component message = Component.literal("[Visible Ghosts] ").withStyle(ChatFormatting.LIGHT_PURPLE)
                .append(Component.literal("Render invisible players is ").withStyle(ChatFormatting.AQUA))
                .append(Component.literal(enabled ? "enabled" : "disabled")
                        .withStyle(enabled ? ChatFormatting.GREEN : ChatFormatting.RED));

        context.getSource().sendFeedback(message);
        return 1;
    }

    private static int setRenderInvisiblePlayers(CommandContext<FabricClientCommandSource> context) {
        boolean enabled = BoolArgumentType.getBool(context, "true|false");
        ModConfig.getInstance().setRenderInvisiblePlayers(enabled);

        Component message = Component.literal("[Visible Ghosts] ").withStyle(ChatFormatting.LIGHT_PURPLE)
                .append(Component.literal("Render invisible players is now ").withStyle(ChatFormatting.AQUA))
                .append(Component.literal(enabled ? "enabled" : "disabled")
                        .withStyle(enabled ? ChatFormatting.GREEN : ChatFormatting.RED));

        context.getSource().sendFeedback(message);
        return 1;
    }

    // ── ghostTransparency ─────────────────────────────────────────────────────

    private static int getGhostTransparency(CommandContext<FabricClientCommandSource> context) {
        int value = ModConfig.getInstance().getGhostTransparency();

        Component message = Component.literal("[Visible Ghosts] ").withStyle(ChatFormatting.LIGHT_PURPLE)
                .append(Component.literal("Ghost transparency is ").withStyle(ChatFormatting.AQUA))
                .append(Component.literal(String.valueOf(value)).withStyle(ChatFormatting.GOLD));

        context.getSource().sendFeedback(message);
        return 1;
    }

    private static int setGhostTransparency(CommandContext<FabricClientCommandSource> context) {
        int value = IntegerArgumentType.getInteger(context, "0-255");
        ModConfig.getInstance().setGhostTransparency(value);

        Component message = Component.literal("[Visible Ghosts] ").withStyle(ChatFormatting.LIGHT_PURPLE)
                .append(Component.literal("Ghost transparency is now ").withStyle(ChatFormatting.AQUA))
                .append(Component.literal(String.valueOf(value)).withStyle(ChatFormatting.GOLD));

        context.getSource().sendFeedback(message);
        return 1;
    }
}