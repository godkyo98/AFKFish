package Kyo.afkfish.scheduler;

import Kyo.afkfish.AFKFishCore;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;

public class AFKFishScheduler {

    private final AFKFishCore core;
    //Actions that run once then delete from queue
    private final List<Action> queuedActions = new ArrayList<>();
    //Actions that repeat indefinitely
    private final List<Action> repeatingActions = new ArrayList<>();

    //For tracking world change events. This is used to reset repeating action timers when a world is joined
    private boolean doesWorldExist;

    public AFKFishScheduler(AFKFishCore core) {
        this.core = core;
    }

    public void tick(Minecraft client) {

        //World change detection
        //This resets the timer on each repeating action on world change
        //Needed because Util.getMillis() can return a different value when the game is first initializing
        if ((client.level == null) == doesWorldExist) {
            doesWorldExist = (client.level != null);
            repeatingActions.forEach(Action::resetTimer);
        }

        //Clear out the action queue whenever AFKFish is disabled or we are not ingame
        if (!core.getConfig().isAFKFishEnabled()) {
            queuedActions.clear();
            return;
        }
        //Clear out the action queue whenever world or player goes null
        //Also returns method to prevent NullPointers on any scheduled actions
        if (client.level == null || client.player == null) {
            queuedActions.clear();
            return;
        }

        //Check if any actions are ready to execute, remove if so
        queuedActions.removeIf(Action::tick);
        //Tick all repeating actions
        repeatingActions.forEach(Action::tick);

    }

    public void scheduleAction(ActionType actionType, long delay, Runnable runnable) {
        queuedActions.add(new Action(actionType, delay, runnable));
    }

    public void scheduleAction(Action action) {
        queuedActions.add(action);
    }

    public void scheduleRepeatingAction(long interval, Runnable runnable) {
        repeatingActions.add(new Action(ActionType.REPEATING_ACTION, interval, runnable));
    }

    public boolean isRecastQueued() {
        //True if any scheduled actions are of the RECAST type
        return queuedActions.stream().anyMatch(action -> action.getActionType() == ActionType.RECAST);
    }
}
