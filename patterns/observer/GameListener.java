package patterns.observer;

import model.GameModel;

/**
 * Observer interface implemented by UI components that need to refresh
 * whenever the {@link GameModel} state changes.
 *
 * // Pattern: Observer
 */
public interface GameListener {

    /**
     * Called when the observed {@link GameModel} has changed state.
     *
     * @param model the updated game model
     */
    void onModelChanged(GameModel model);
}
