package Kyo.afkfish.gui;

import Kyo.afkfish.AFKFishCore;
import Kyo.afkfish.config.Config;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class AFKFishConfigScreen extends OptionsSubScreen {

    private static final int FULL_WIDTH = 310;
    private static final int WIDGET_HEIGHT = 20;
    private static final long MIN_RECAST_DELAY = 500L;
    private static final long MAX_RECAST_DELAY = 5000L;
    private static final int VALID_TEXT_COLOR = 0xFFE0E0E0;
    private static final int INVALID_REGEX_COLOR = 0xFFFF5555;

    private static final Component ON_TEXT = Component.translatable("options.afkfish.toggle.on");
    private static final Component OFF_TEXT = Component.translatable("options.afkfish.toggle.off");

    private final AFKFishCore core;

    private boolean afkFishEnabled;
    private boolean multiRod;
    private boolean noBreak;
    private boolean persistentMode;
    private boolean useSoundDetection;
    private boolean forceMPDetection;
    private long recastDelay;
    private String clearLagRegex;

    private CycleButton<Boolean> enableButton;
    private CycleButton<Boolean> multiRodButton;
    private CycleButton<Boolean> breakProtectionButton;
    private CycleButton<Boolean> persistentButton;
    private CycleButton<Boolean> soundDetectionButton;
    private CycleButton<Boolean> forceMPButton;
    private RecastDelaySlider recastDelaySlider;
    private EditBox clearLagInput;

    public AFKFishConfigScreen(AFKFishCore core, Screen parentScreen) {
        super(parentScreen, Minecraft.getInstance().options, Component.translatable("options.afkfish.title"));
        this.core = core;
        loadFromConfig(core.getConfig());
    }

    private void loadFromConfig(Config source) {
        this.afkFishEnabled = source.isAFKFishEnabled();
        this.multiRod = source.isMultiRod();
        this.noBreak = source.isNoBreak();
        this.persistentMode = source.isPersistentMode();
        this.useSoundDetection = source.isUseSoundDetection();
        this.forceMPDetection = source.isForceMPDetection();
        this.recastDelay = Math.clamp(source.getRecastDelay(), MIN_RECAST_DELAY, MAX_RECAST_DELAY);
        this.clearLagRegex = source.getClearLagRegex() != null ? source.getClearLagRegex() : "";
    }

    @Override
    protected void addOptions() {
        if (this.list == null) {
            return;
        }

        this.list.addHeader(Component.translatable("options.afkfish.basic.title"));

        this.enableButton = createToggle(
                "options.afkfish.enable.title",
                this.afkFishEnabled,
                multiLineTooltip("options.afkfish.enable.tooltip"),
                val -> this.afkFishEnabled = val
        );
        this.list.addBig(this.enableButton);

        this.multiRodButton = createToggle(
                "options.afkfish.multirod.title",
                this.multiRod,
                multiLineTooltip(
                        "options.afkfish.multirod.tooltip_0",
                        "options.afkfish.multirod.tooltip_1",
                        "options.afkfish.multirod.tooltip_2"
                ),
                val -> this.multiRod = val
        );
        this.list.addBig(this.multiRodButton);

        this.breakProtectionButton = createToggle(
                "options.afkfish.break_protection.title",
                this.noBreak,
                multiLineTooltip(
                        "options.afkfish.break_protection.tooltip_0",
                        "options.afkfish.break_protection.tooltip_1"
                ),
                val -> this.noBreak = val
        );
        this.list.addBig(this.breakProtectionButton);

        this.persistentButton = createToggle(
                "options.afkfish.persistent.title",
                this.persistentMode,
                multiLineTooltip(
                        "options.afkfish.persistent.tooltip_0",
                        "options.afkfish.persistent.tooltip_1",
                        "options.afkfish.persistent.tooltip_2",
                        "options.afkfish.persistent.tooltip_3",
                        "options.afkfish.persistent.tooltip_4",
                        "options.afkfish.persistent.tooltip_5"
                ),
                val -> this.persistentMode = val
        );
        this.list.addBig(this.persistentButton);

        this.list.addHeader(Component.translatable("options.afkfish.advanced.title"));

        this.soundDetectionButton = createToggle(
                "options.afkfish.sound.title",
                this.useSoundDetection,
                multiLineTooltip(
                        "options.afkfish.sound.tooltip_0",
                        "options.afkfish.sound.tooltip_1",
                        "options.afkfish.sound.tooltip_2",
                        "options.afkfish.sound.tooltip_3",
                        "options.afkfish.sound.tooltip_4",
                        "options.afkfish.sound.tooltip_5",
                        "options.afkfish.sound.tooltip_6",
                        "options.afkfish.sound.tooltip_7",
                        "options.afkfish.sound.tooltip_8",
                        "options.afkfish.sound.tooltip_9"
                ),
                val -> this.useSoundDetection = val
        );
        this.list.addBig(this.soundDetectionButton);

        this.forceMPButton = createToggle(
                "options.afkfish.multiplayer_compat.title",
                this.forceMPDetection,
                multiLineTooltip(
                        "options.afkfish.multiplayer_compat.tooltip_0",
                        "options.afkfish.multiplayer_compat.tooltip_1",
                        "options.afkfish.multiplayer_compat.tooltip_2"
                ),
                val -> this.forceMPDetection = val
        );
        this.list.addBig(this.forceMPButton);

        this.recastDelaySlider = new RecastDelaySlider(this.recastDelay);
        this.list.addBig(this.recastDelaySlider);

        StringWidget clearLagLabel = new StringWidget(
                0, 0, FULL_WIDTH, WIDGET_HEIGHT,
                Component.translatable("options.afkfish.clear_regex.title"),
                this.font
        );
        this.list.addBig(clearLagLabel);

        this.clearLagInput = new EditBox(
                this.font,
                0, 0, FULL_WIDTH, WIDGET_HEIGHT,
                Component.translatable("options.afkfish.clear_regex.title")
        );
        this.clearLagInput.setMaxLength(256);
        this.clearLagInput.setValue(this.clearLagRegex);
        this.clearLagInput.setTooltip(multiLineTooltip(
                "options.afkfish.clear_regex.tooltip_0",
                "options.afkfish.clear_regex.tooltip_1",
                "options.afkfish.clear_regex.tooltip_2"
        ));
        this.clearLagInput.setResponder(value -> {
            this.clearLagRegex = value;
            updateRegexColor(value);
        });
        updateRegexColor(this.clearLagRegex);
        this.list.addBig(this.clearLagInput);
    }

    @Override
    protected void addFooter() {
        LinearLayout footer = this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
        footer.addChild(Button.builder(Component.translatable("controls.reset"), button -> resetToDefaults()).width(98).build());
        footer.addChild(Button.builder(CommonComponents.GUI_CANCEL, button -> cancelAndClose()).width(98).build());
        footer.addChild(Button.builder(CommonComponents.GUI_DONE, button -> onClose()).width(98).build());
    }

    @Override
    public void onClose() {
        applyAndSave();
        super.onClose();
    }

    @Override
    public void removed() {
        // Mod settings are stored in afkfish.config, no need to rewrite vanilla options.txt
    }

    private void cancelAndClose() {
        if (this.minecraft != null) {
            this.minecraft.gui.setScreen(this.lastScreen);
        }
    }

    private void resetToDefaults() {
        Config defaults = new Config();
        loadFromConfig(defaults);

        if (this.enableButton != null) this.enableButton.setValue(this.afkFishEnabled);
        if (this.multiRodButton != null) this.multiRodButton.setValue(this.multiRod);
        if (this.breakProtectionButton != null) this.breakProtectionButton.setValue(this.noBreak);
        if (this.persistentButton != null) this.persistentButton.setValue(this.persistentMode);
        if (this.soundDetectionButton != null) this.soundDetectionButton.setValue(this.useSoundDetection);
        if (this.forceMPButton != null) this.forceMPButton.setValue(this.forceMPDetection);
        if (this.recastDelaySlider != null) this.recastDelaySlider.setDelay(this.recastDelay);
        if (this.clearLagInput != null) this.clearLagInput.setValue(this.clearLagRegex);
    }

    private void applyAndSave() {
        Config config = this.core.getConfig();
        config.setAFKFishEnabled(this.afkFishEnabled);
        config.setMultiRod(this.multiRod);
        config.setNoBreak(this.noBreak);
        config.setPersistentMode(this.persistentMode);
        config.setUseSoundDetection(this.useSoundDetection);
        config.setForceMPDetection(this.forceMPDetection);
        config.setRecastDelay(this.recastDelay);
        config.setClearLagRegex(this.clearLagRegex);
        config.enforceConstraints();

        this.core.getAFKFish().setDetection();
        this.core.getConfigManager().writeConfig(true);
    }

    private CycleButton<Boolean> createToggle(
            String titleKey,
            boolean initialValue,
            Tooltip tooltip,
            Consumer<Boolean> onChange
    ) {
        return CycleButton.booleanBuilder(ON_TEXT, OFF_TEXT, initialValue)
                .withTooltip(ignored -> tooltip)
                .create(0, 0, FULL_WIDTH, WIDGET_HEIGHT, Component.translatable(titleKey), (btn, val) -> onChange.accept(val));
    }

    private void updateRegexColor(String patternText) {
        if (this.clearLagInput == null) {
            return;
        }
        if (patternText == null || patternText.isBlank()) {
            this.clearLagInput.setTextColor(VALID_TEXT_COLOR);
            return;
        }
        try {
            Pattern.compile(patternText, Pattern.CASE_INSENSITIVE);
            this.clearLagInput.setTextColor(VALID_TEXT_COLOR);
        } catch (PatternSyntaxException e) {
            this.clearLagInput.setTextColor(INVALID_REGEX_COLOR);
        }
    }

    private static Tooltip multiLineTooltip(String... keys) {
        List<Component> lines = new ArrayList<>(keys.length);
        for (String key : keys) {
            lines.add(Component.translatable(key));
        }
        return Tooltip.create(CommonComponents.joinLines(lines));
    }

    private class RecastDelaySlider extends AbstractSliderButton {

        RecastDelaySlider(long initialDelay) {
            super(0, 0, FULL_WIDTH, WIDGET_HEIGHT, Component.empty(), toNormalized(initialDelay));
            setTooltip(multiLineTooltip(
                    "options.afkfish.recast_delay.tooltip_0",
                    "options.afkfish.recast_delay.tooltip_1"
            ));
            updateMessage();
        }

        void setDelay(long delay) {
            recastDelay = Math.clamp(delay, MIN_RECAST_DELAY, MAX_RECAST_DELAY);
            this.value = toNormalized(recastDelay);
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.translatable("options.afkfish.recast_delay.title")
                    .append(": ")
                    .append(Component.translatable("options.afkfish.recast_delay.value", recastDelay)));
        }

        @Override
        protected void applyValue() {
            recastDelay = Math.round(MIN_RECAST_DELAY + this.value * (MAX_RECAST_DELAY - MIN_RECAST_DELAY));
        }

        private static double toNormalized(long delay) {
            long clamped = Math.clamp(delay, MIN_RECAST_DELAY, MAX_RECAST_DELAY);
            return (double) (clamped - MIN_RECAST_DELAY) / (MAX_RECAST_DELAY - MIN_RECAST_DELAY);
        }
    }
}
