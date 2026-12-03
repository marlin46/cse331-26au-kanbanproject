package kanban;

import java.util.NoSuchElementException;

/**
 * A *mutable* undo/redo history manager for KanbanBoard states.
 *
 * A BoardHistory maintains:
 *   - a current board snapshot,
 *   - a LIFO stack of prior board states (undoStack), and
 *   - a LIFO stack of reverted board states (redoStack).
 *
 * For example, starting from initial state S0, if the user records S1 and then S2:
 *     undoStack = [S0, S1] (top = S1), current = S2, redoStack = []
 * Calling undo() restores S1 as current and pushes S2 onto redoStack.
 * Calling redo() restores S2 as current and pushes S1 back onto undoStack.
 * Recording a new state S3 clears redoStack.
 *
 * Implementations must defensively copy board states so external mutations to a
 * KanbanBoard never corrupt stored history snapshots.
 */
public interface BoardHistory {

  /**
   * Records a new board state after a user mutation, pushing the previous current
   * state onto the undo stack and clearing any redo history.
   *
   * @param newState the new board state to record; must be non-null
   * @modifies this
   * @effects pushes a snapshot of the previous current state onto undoStack,
   *          sets current to a snapshot of newState, and clears redoStack
   *
   * @throws IllegalArgumentException if newState is null, leaving this unchanged
   */
  public void recordState(KanbanBoard newState);

  /**
   * Returns a defensive copy of the current board state.
   *
   * @return a snapshot copy of the current KanbanBoard
   */
  public KanbanBoard getCurrentState();

  /**
   * Returns whether there is at least one previous state available to undo.
   *
   * @return true if undoStack is non-empty; false otherwise
   */
  public boolean canUndo();

  /**
   * Returns whether there is at least one reverted state available to redo.
   *
   * @return true if redoStack is non-empty; false otherwise
   */
  public boolean canRedo();

  /**
   * Reverts to the most recent state on the undo stack, pushing the current state
   * onto the redo stack.
   *
   * @return a defensive copy of the newly restored current KanbanBoard
   * @modifies this
   * @effects pushes current onto redoStack and pops the top of undoStack into current
   *
   * @throws NoSuchElementException if canUndo() is false, leaving this unchanged
   */
  public KanbanBoard undo();

  /**
   * Re-applies the most recent state on the redo stack, pushing the current state
   * onto the undo stack.
   *
   * @return a defensive copy of the newly re-applied current KanbanBoard
   * @modifies this
   * @effects pushes current onto undoStack and pops the top of redoStack into current
   *
   * @throws NoSuchElementException if canRedo() is false, leaving this unchanged
   */
  public KanbanBoard redo();
}
