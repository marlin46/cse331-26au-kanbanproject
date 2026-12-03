package kanban;

import java.util.NoSuchElementException;
import java.util.Stack;

/**
 * Mutable implementation of the BoardHistory ADT using a current snapshot
 * and two stacks (undoStack and redoStack).
 */
public class BoardHistoryImpl implements BoardHistory {

  // Representation Invariant (RI):
  //   - current != null
  //   - undoStack != null and contains no null elements
  //   - redoStack != null and contains no null elements
  //
  // Abstraction Function (AF):
  //   AF(this) = an undo/redo history manager whose active board state is
  //              this.current, with prior states stored from oldest to most
  //              recent in this.undoStack, and reverted states stored in
  //              this.redoStack.

  private KanbanBoard current;
  private final Stack<KanbanBoard> undoStack;
  private final Stack<KanbanBoard> redoStack;

  /**
   * Checks that the representation invariant holds.
   */
  private void checkRep() {
    if (current == null) {
      throw new IllegalArgumentException("current state must be non-null");
    }
    if (undoStack == null) {
      throw new IllegalArgumentException("undoStack must be non-null");
    }
    for (KanbanBoard state : undoStack) {
      if (state == null) {
        throw new IllegalArgumentException("undoStack must not contain null");
      }
    }
    if (redoStack == null) {
      throw new IllegalArgumentException("redoStack must be non-null");
    }
    for (KanbanBoard state : redoStack) {
      if (state == null) {
        throw new IllegalArgumentException("redoStack must not contain null");
      }
    }
  }

  /**
   * Creates a BoardHistory initialized with a snapshot of the given starting board.
   *
   * @param initialBoard the initial KanbanBoard state; must be non-null
   * @throws IllegalArgumentException if initialBoard is null
   */
  public BoardHistoryImpl(KanbanBoard initialBoard) {
    if (initialBoard == null) {
      throw new IllegalArgumentException("initialBoard cannot be null");
    }
    this.current = initialBoard.copy();
    this.undoStack = new Stack<>();
    this.redoStack = new Stack<>();
    checkRep();
  }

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
  @Override
  public void recordState(KanbanBoard newState) {
    checkRep();
    if (newState == null) {
      throw new IllegalArgumentException("newState cannot be null");
    }
    undoStack.push(current.copy());
    current = newState.copy();
    redoStack.clear();
    checkRep();
  }

  /**
   * Returns a defensive copy of the current board state.
   *
   * @return a snapshot copy of the current KanbanBoard
   */
  @Override
  public KanbanBoard getCurrentState() {
    checkRep();
    return current.copy();
  }

  /**
   * Returns whether there is at least one previous state available to undo.
   *
   * @return true if undoStack is non-empty; false otherwise
   */
  @Override
  public boolean canUndo() {
    checkRep();
    return !undoStack.isEmpty();
  }

  /**
   * Returns whether there is at least one reverted state available to redo.
   *
   * @return true if redoStack is non-empty; false otherwise
   */
  @Override
  public boolean canRedo() {
    checkRep();
    return !redoStack.isEmpty();
  }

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
  @Override
  public KanbanBoard undo() {
    checkRep();
    if (!canUndo()) {
      throw new NoSuchElementException("Can't undo");
    }
    redoStack.push(current.copy());
    current = undoStack.pop();
    checkRep();
    return current.copy();
  }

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
  @Override
  public KanbanBoard redo() {
    checkRep();
    if (!canRedo()) {
      throw new NoSuchElementException("Can't redo");
    }
    undoStack.push(current.copy());
    current = redoStack.pop();
    checkRep();
    return current.copy();
  }
}
