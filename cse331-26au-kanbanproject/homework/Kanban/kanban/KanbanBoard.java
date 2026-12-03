package kanban;
import java.util.List;
import java.util.NoSuchElementException;
import kanban.PriorityItems.Priority;

/**
 * A *mutable* Kanban board that manages an ordered sequence of workflow columns
 * and coordinates card creation, editing, movement, and deletion across columns.
 *
 * A KanbanBoard consists of:
 *   - an ordered sequence of uniquely named PriorityColumns in left-to-right
 *     display order, and
 *   - an internal counter used to assign a unique positive id to each newly
 *     created card.
 *
 * It is an invariant of KanbanBoard that:
 *   - all column names are unique, non-null, and non-blank;
 *   - every Card across the entire board has a globally unique id
 *     (no card id appears in more than one column); and
 *   - every column maintains its internal priority-sorted order.
 *
 * Note: For snapshot support with BoardHistory, implementations provide copy()
 * so stored snapshots cannot be mutated externally.
 */
public interface KanbanBoard {

  /**
   * Appends a new empty column with the given name to the right end of this board.
   *
   * @param name the name of the new column; must be non-null, non-blank, and not
   *             already used by an existing column on this board
   * @modifies this
   * @effects appends a new empty PriorityColumn with the given name to the end of
   *          this board's column sequence
   *
   * @throws IllegalArgumentException if name is null, blank, or matches the
   *         name of an existing column on this board, leaving this unchanged
   */
  public void addColumn(String name);

  /**
   * Renames an existing column on this board while preserving its left-to-right
   * display position and all cards inside it. If oldName.equals(newName),
   * this operation has no effect.
   *
   * @param oldName the current name of the column to rename; must be non-null
   * @param newName the new name for the column; must be non-null, non-blank, and
   *                not already used by another column on this board
   * @modifies this
   * @effects updates the column named oldName to have name newName,
   *          keeping its position on the board and all its cards unchanged
   *
   * @throws IllegalArgumentException if oldName or newName is null,
   *         if newName is blank, or if newName already belongs to
   *         a different column on this board, leaving this unchanged
   * @throws NoSuchElementException if no column named oldName exists on
   *         this board, leaving this unchanged
   */
  public void renameColumn(String oldName, String newName);

  /**
   * Removes the column with the specified name (along with any cards inside it)
   * from this board.
   *
   * @param name the name of the column to remove; must be non-null
   * @modifies this
   * @effects removes the column with getName().equals(name) from this board,
   *          preserving the left-to-right order of all remaining columns
   *
   * @throws IllegalArgumentException if name is null
   * @throws NoSuchElementException if no column with the given name exists on this board,
   *         leaving this unchanged
   */
  public void removeColumn(String name);

  /**
   * Creates a new card with a fresh unique identifier and inserts it into the
   * specified column in priority-sorted order.
   *
   * @param columnName  the name of the destination column; must be non-null
   * @param title       the title of the card; must be non-null and non-blank
   * @param description the description of the card; must be non-null
   * @param priority    the priority level of the card; must be non-null
   * @return the newly created Card
   * @modifies this
   * @effects assigns a new unique positive id, creates the Card, and inserts
   *          it into the column named columnName in sorted priority order
   *
   * @throws IllegalArgumentException if any argument is null, if title is blank,
   *         or if columnName is blank, leaving this unchanged
   * @throws NoSuchElementException if no column with columnName exists on this board,
   *         leaving this unchanged
   */
  public Card createCard(String columnName, String title, String description, Priority priority);

  /**
   * Updates the title and description of an existing card on this board while
   * preserving its id, priority, and column placement.
   *
   * @param cardId         the identifier of the card to edit
   * @param newTitle       the updated title; must be non-null and non-blank
   * @param newDescription the updated description; must be non-null
   * @modifies this
   * @effects replaces the card with getId() == cardId with an updated Card
   *          having newTitle and newDescription in the same column
   *
   * @throws IllegalArgumentException if newTitle is null or blank, or if
   *         newDescription is null, leaving this unchanged
   * @throws NoSuchElementException if no card with cardId exists in any column
   *         on this board, leaving this unchanged
   */
  public void editCard(int cardId, String newTitle, String newDescription);

  /**
   * Moves an existing card from its current column into targetColumnName,
   * placing it in proper priority-sorted order. If the card is already in
   * targetColumnName, this operation has no effect.
   *
   * @param cardId           the identifier of the card to move
   * @param targetColumnName the name of the destination column; must be non-null
   * @modifies this
   * @effects removes the card with cardId from its current column and inserts
   *          it into targetColumnName in priority-sorted order
   *
   * @throws IllegalArgumentException if targetColumnName is null or blank
   * @throws NoSuchElementException if no card with cardId exists on this board
   *         or if no column named targetColumnName exists, leaving this unchanged
   */
  public void moveCard(int cardId, String targetColumnName);

  /**
   * Deletes the card with the specified identifier from whichever column contains it.
   *
   * @param cardId the identifier of the card to delete
   * @modifies this
   * @effects removes the card with getId() == cardId from this board
   *
   * @throws NoSuchElementException if no card with cardId exists in any column
   *         on this board, leaving this unchanged
   */
  public void deleteCard(int cardId);

  /**
   * Returns an unmodifiable list of all columns on this board in left-to-right display order.
   *
   * @return an unmodifiable list of this board's PriorityColumns in display order
   */
  public List<PriorityColumn> getColumns();

  /**
   * Returns a deep copy of this KanbanBoard so callers (such as BoardHistory)
   * can store independent snapshots without aliasing mutable column state.
   *
   * @return an independent deep copy of this board and all its columns and cards
   */
  public KanbanBoard copy();
}
