package com.joel4848.visibleghosts.config;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class ConfigScreen extends Screen {
    private final Screen parent;
    private HeaderAndFooterLayout layout;

    public ConfigScreen(Screen parent) {
        super(Component.literal("Visible Ghosts Configuration"));
        this.parent = parent;
    }

    private static Component toggleLabel(boolean enabled) {
        return Component.literal("Render Invisible Players: ")
                .append(Component.literal(enabled ? "Enabled" : "Disabled")
                        .withStyle(enabled ? ChatFormatting.GREEN : ChatFormatting.RED));
    }

    @Override
    protected void init() {
        this.layout = new HeaderAndFooterLayout(this);

        // Title
        this.layout.addToHeader(new StringWidget(this.title, this.font));

        LinearLayout body = LinearLayout.vertical().spacing(4);
        body.defaultCellSetting().alignHorizontallyCenter();

        // Toggle button for render invisible players
        body.addChild(Button.builder(
                        toggleLabel(ModConfig.getInstance().isRenderInvisiblePlayers()),
                        button -> {
                            boolean newValue = !ModConfig.getInstance().isRenderInvisiblePlayers();
                            ModConfig.getInstance().setRenderInvisiblePlayers(newValue);
                            button.setMessage(toggleLabel(newValue));
                        })
                .width(200)
                .build());

        // Slider for ghost transparency
        body.addChild(new TransparencySlider(200, 20, ModConfig.getInstance().getGhostTransparency()));

        this.layout.addToContents(body);

        // Done button
        this.layout.addToFooter(Button.builder(CommonComponents.GUI_DONE, button -> this.onClose())
                .width(200)
                .build());

        this.layout.visitWidgets(this::addRenderableWidget);
        this.repositionElements();
    }

    @Override
    protected void repositionElements() {
        this.layout.arrangeElements();
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(this.parent);
    }

    private static class TransparencySlider extends AbstractSliderButton {
        public TransparencySlider(int width, int height, int initialValue) {
            super(0, 0, width, height, Component.empty(), initialValue / 255.0);
            this.updateMessage();
        }

        @Override
        protected void updateMessage() {
            int value = (int) (this.value * 255);
            this.setMessage(Component.literal("Ghost Transparency: ")
                    .append(Component.literal(String.valueOf(value)).withStyle(ChatFormatting.GOLD)));
        }

        @Override
        protected void applyValue() {
            int value = (int) (this.value * 255);
            ModConfig.getInstance().setGhostTransparency(value);
        }
    }
}
