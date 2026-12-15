package Kyo.afkfish;

import Kyo.afkfish.monitor.FishMonitorMP;
import Kyo.afkfish.monitor.FishMonitorMPMotion;
import Kyo.afkfish.monitor.FishMonitorMPSound;
import Kyo.afkfish.scheduler.ActionType;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.util.StringUtil;
import net.minecraft.util.Util;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.SwingAnimation;

public class AFKFish {

    private final AFKFishCore core;
    private FishMonitorMP fishMonitorMP;

    private boolean hookExists = false;
    private long hookRemovedAt = 0L;

    private String cachedRegexSource = null;
    private Pattern cachedClearLagPattern = null;

    public long timeMillis = 0L;

    public AFKFish(AFKFishCore core) {
        this.core = core;
        setDetection();

        //Initiate the repeating action for persistent mode casting
        core.getScheduler().scheduleRepeatingAction(10000, () -> {
            if (!core.getConfig().isAFKFishEnabled()) return;
            if (!core.getConfig().isPersistentMode()) return;
            if (!isHoldingFishingRod()) return;
            if (hookExists) return;
            if (core.getScheduler().isRecastQueued()) return;
            if (core.getConfig().isNoBreak() && isRodNearBreak(getHeldItem())) return;

            useRod();
        });
    }

    public void tick(Minecraft client) {

        if (client.level != null && client.player != null && core.getConfig().isAFKFishEnabled()) {

            timeMillis = Util.getMillis(); //update current working time for this tick

            if (isHoldingFishingRod()) {
                if (client.player.fishing != null) {
                    hookExists = true;
                    //MP catch listener
                    if (shouldUseMPDetection()) {//multiplayer only, send tick event to monitor
                        fishMonitorMP.hookTick(this, client, client.player.fishing);
                    }
                } else {
                    removeHook();
                }
            } else { //not holding fishing rod
                removeHook();
            }
        }
    }

    /**
     * Callback from mixin for the catchingFish method of the FishingHook
     * for singleplayer detection only
     */
    public void tickFishingLogic(Entity owner, int ticksCatchable) {
        //This callback will come from the Server thread. Use client.execute() to run this action in the Render thread
        Minecraft client = getClient();
        if (client == null) return;
        client.execute(() -> {
            if (core.getConfig().isAFKFishEnabled() && !shouldUseMPDetection()) {
                //null checks for sanity
                if (client.player != null && client.player.fishing != null) {
                    //hook is catchable and player is correct
                    if (ticksCatchable > 0 && owner != null && owner.getUUID().equals(client.player.getUUID())) {
                        catchFish();
                    }
                }
            }
        });
    }

    /**
     * Callback from mixin when sound and motion packets are received
     * For multiplayer detection only
     */
    public void handlePacket(Packet<?> packet) {
        if (core.getConfig().isAFKFishEnabled()) {
            if (shouldUseMPDetection()) {
                fishMonitorMP.handlePacket(this, packet, getClient());
            }
        }
    }

    /**
     * Callback from mixin when chat packets are received
     * For multiplayer detection only
     */
    public void handleChat(ClientboundSystemChatPacket packet) {
        Minecraft client = getClient();
        if (core.getConfig().isAFKFishEnabled() && client != null && !client.isLocalServer() && client.player != null) {
            if (isHoldingFishingRod()) {
                //check that either the hook exists, or it was just removed
                //this prevents false casts if we are holding a rod but not fishing
                if (hookExists || (timeMillis - hookRemovedAt < 2000)) {
                    Pattern pattern = getClearLagPattern();
                    if (pattern == null) return;

                    Matcher matcher = pattern.matcher(StringUtil.stripColor(packet.content().getString()));
                    if (matcher.find()) {
                        queueRecast();
                    }
                }
            }
        }
    }

    private Pattern getClearLagPattern() {
        String regex = core.getConfig().getClearLagRegex();
        if (regex == null || regex.isBlank()) {
            cachedRegexSource = regex;
            cachedClearLagPattern = null;
            return null;
        }
        if (!regex.equals(cachedRegexSource)) {
            cachedRegexSource = regex;
            try {
                cachedClearLagPattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
            } catch (PatternSyntaxException e) {
                cachedClearLagPattern = null;
            }
        }
        return cachedClearLagPattern;
    }

    public void catchFish() {
        if (!core.getScheduler().isRecastQueued()) { //prevents double reels
            if (core.getConfig().isNoBreak() && isRodNearBreak(getHeldItem())) {
                return;
            }

            //queue actions
            queueRodSwitch();
            queueRecast();

            //reel in
            useRod();
        }
    }

    public void queueRecast() {
        core.getScheduler().scheduleAction(ActionType.RECAST, core.getConfig().getRecastDelay(), () -> {
            //State checks to ensure we can still fish once this runs
            if (hookExists) return;
            if (!isHoldingFishingRod()) return;
            if (core.getConfig().isNoBreak() && isRodNearBreak(getHeldItem())) return;

            useRod();
        });
    }

    private void queueRodSwitch() {
        core.getScheduler().scheduleAction(ActionType.ROD_SWITCH, core.getConfig().getRecastDelay() - 250, () -> {
            if (!core.getConfig().isMultiRod()) return;

            Minecraft client = getClient();
            if (client != null) {
                switchToFirstRod(client.player);
            }
        });
    }

    /**
     * Call this when the hook disappears
     */
    private void removeHook() {
        if (hookExists) {
            hookExists = false;
            hookRemovedAt = timeMillis;
            fishMonitorMP.handleHookRemoved();
        }
    }

    public void switchToFirstRod(LocalPlayer player) {
        if (player != null) {
            Inventory inventory = player.getInventory();
            int hotbarSize = Inventory.getSelectionSize();
            for (int i = 0; i < hotbarSize; i++) {
                ItemStack slot = inventory.getItem(i);
                if (isItemFishingRod(slot.getItem())) {
                    if (!core.getConfig().isNoBreak() || !isRodNearBreak(slot)) {
                        inventory.setSelectedSlot(i);
                        return;
                    }
                }
            }
        }
    }

    public void useRod() {
        Minecraft client = getClient();
        if (client != null && client.player != null && client.level != null && client.gameMode != null) {
            InteractionHand hand = getCorrectHand();
            InteractionResult actionResult = client.gameMode.useItem(client.player, hand);
            if (actionResult.consumesAction()) {
                client.player.swing(hand, SwingAnimation.DEFAULT, false);
            }
        }
    }

    public boolean isHoldingFishingRod() {
        Minecraft client = getClient();
        return client != null && client.player != null && isItemFishingRod(getHeldItem().getItem());
    }

    private InteractionHand getCorrectHand() {
        Minecraft client = getClient();
        if (!core.getConfig().isMultiRod() && client != null && client.player != null) {
            if (isItemFishingRod(client.player.getOffhandItem().getItem())) return InteractionHand.OFF_HAND;
        }
        return InteractionHand.MAIN_HAND;
    }

    private ItemStack getHeldItem() {
        Minecraft client = getClient();
        if (client == null || client.player == null) {
            return ItemStack.EMPTY;
        }
        if (!core.getConfig().isMultiRod()) {
            if (isItemFishingRod(client.player.getOffhandItem().getItem())) {
                return client.player.getOffhandItem();
            }
        }
        return client.player.getMainHandItem();
    }

    private Minecraft getClient() {
        return Minecraft.getInstance();
    }

    private boolean isRodNearBreak(ItemStack stack) {
        return stack.nextDamageWillBreak();
    }

    private boolean isItemFishingRod(Item item) {
        return item == Items.FISHING_ROD || item instanceof FishingRodItem;
    }

    public void setDetection() {
        if (core.getConfig().isUseSoundDetection()) {
            fishMonitorMP = new FishMonitorMPSound();
        } else {
            fishMonitorMP = new FishMonitorMPMotion();
        }
    }

    private boolean shouldUseMPDetection() {
        if (core.getConfig().isForceMPDetection()) return true;
        Minecraft client = getClient();
        return client != null && !client.isLocalServer();
    }
}
