package kanban;
import java.util.*;
import kanban.PriorityItems.Priority;

/**
 * Mutable implementation of the KanbanBoard ADT.
 */
public class KanbanBoardImpl implements KanbanBoard {

  // Representation Invariant (RI):
  //   - columns != null and contains no null keys or null values
  //   - For every entry (colName, col) in columns:
  //       colName != null && !colName.isBlank() && colName.equals(col.getName())
  //   - No two columns contain a Card with the same id
  //   - nextCardId >= 1 and nextCardId is strictly greater than every card id
  //     currently on the board
  //
  // Abstraction Function (AF):
  //   AF(this) = a Kanban board whose left-to-right columns are the values of
  //              this.columns in insertion order, assigning IDs starting at
  //              this.nextCardId to future created cards.

  private final Map<String, PriorityColumn> columns;
  private int nextCardId;

  /**
   * Checks that the representation invariant holds.
   */
  private void checkRep() {
    if (columns == null) {
      throw new IllegalArgumentException("columns map must be non-null");
    }
    if (nextCardId < 1) {
      throw new IllegalArgumentException("nextCardId must be at least 1");
    }

    Set<Integer> globalCardIds = new HashSet<>();
    //Entry refers to key-value pair of map
    for (Map.Entry<String, PriorityColumn> entry : columns.entrySet()) {
      String colName = entry.getKey();
      PriorityColumn col = entry.getValue();
      if (colName == null || colName.isBlank() || col == null) {
        throw new IllegalArgumentException("column entries must have non-blank keys and non-null values");
      }
      if (!colName.equals(col.getName())) {
        throw new IllegalArgumentException("map key does not match column name: " + colName);
      }
      for (Card card : col.getCards()) {
        if (!globalCardIds.add(card.getId())) {
          throw new IllegalArgumentException("duplicate card id across board: " + card.getId());
        }
        if (card.getId() >= nextCardId) {
          throw new IllegalArgumentException("nextCardId must exceed existing card id: " + card.getId());
        }
      }
    }
  }

  /**
   * Creates an empty KanbanBoard with no columns.
   */
  public KanbanBoardImpl() {
    // TODO: Initialize columns = new LinkedHashMap<>(), nextCardId = 1, and call checkRep()
    columns = new LinkedHashMap<>();
    nextCardId = 1;
    checkRep();
    
  }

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
  @Override
  public void addColumn(String name) {
    checkRep();
    if(name == null || name.isBlank())
      throw new IllegalArgumentException("name cannot be null or blank");
    if(columns.containsKey(name))
      throw new IllegalArgumentException(name + " is the name of an existing column on this board");
    columns.put(name, new PriorityColumnImpl(name));
    checkRep();
  }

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
@Override
public void renameColumn(String oldName, String newName) {

    checkRep();

    if (oldName == null) {
        throw new IllegalArgumentException("oldName is null");
    }

    if (newName == null || newName.isBlank()) {
        throw new IllegalArgumentException("newName is null or blank");
    }

    if (!columns.containsKey(oldName)) {
        throw new NoSuchElementException(
            "oldName " + oldName + " doesn't exist on this board");
    }

    if (oldName.equals(newName)) {
        return;
    }

    if (columns.containsKey(newName)) {
        throw new IllegalArgumentException(
            "newName " + newName + " already exists on this board");
    }

    LinkedHashMap<String, PriorityColumn> renamed =
        new LinkedHashMap<>();

    for (Map.Entry<String, PriorityColumn> entry : columns.entrySet()) {

        if (entry.getKey().equals(oldName)) {

            PriorityColumn column = entry.getValue();
            column.rename(newName);

            renamed.put(newName, column);

        } else {

            renamed.put(entry.getKey(), entry.getValue());

        }
    }
    columns.clear();
    columns.putAll(renamed);

    checkRep();
}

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
  @Override
  public void removeColumn(String name) {
    checkRep();
    if(name == null)
      throw new IllegalArgumentException("name to remove is null");
    if(!columns.containsKey(name))
      throw new NoSuchElementException("name " + name + " doesn't exist on this board");
    columns.remove(name);
    checkRep();
  }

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
  @Override
  public Card createCard(String columnName, String title, String description, Priority priority) {
    checkRep();
    if(columnName == null)
      throw new IllegalArgumentException("columnName is null.");
    if(title == null || title.isBlank())
      throw new IllegalArgumentException("title is null or is blank");
    if(description == null)
      throw new IllegalArgumentException("description is null");
    if(priority == null)
      throw new IllegalArgumentException("priority is null");
    if(!(columns.containsKey(columnName)))
      throw new NoSuchElementException("no column with columnName " + columnName + " exists on the board");
    Card c = new CardImpl.Builder(this.nextCardId, title, priority).description(description).build();
    PriorityColumn p = columns.get(columnName);
    p.addCard(c);
    nextCardId++;
    checkRep();
    return c;
  }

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
    @Override
  public void editCard(int cardId, String newTitle, String newDescription) {
    checkRep();
    if (newTitle == null || newTitle.isBlank()) {
      throw new IllegalArgumentException("newTitle cannot be null or blank");
    }
    if (newDescription == null) {
      throw new IllegalArgumentException("newDescription cannot be null");
    }
    for (PriorityColumn p : columns.values()) {
      if (p.containsCard(cardId)) {
        Card oldCard = p.removeCard(cardId);
        Card updatedCard = oldCard.withUpdates(newTitle, newDescription);
        p.addCard(updatedCard);
        checkRep();
        return;
      }
    }
    throw new NoSuchElementException("no card with cardId " + cardId + " exists on this board");
  }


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
  @Override
  public void moveCard(int cardId, String targetColumnName) {
    // TODO: Find cardId, remove from source column, add to targetColumnName, and call checkRep()
    checkRep();
    if(targetColumnName == null || targetColumnName.isBlank())
      throw new IllegalArgumentException("targetColumnName cannot be null or blank");
    if(!columns.containsKey(targetColumnName))
      throw new NoSuchElementException("targetColumnName " + targetColumnName + " doesn't exist on board");
    PriorityColumn targetCol = columns.get(targetColumnName);
    for (PriorityColumn p : columns.values()) {
      if (p.containsCard(cardId)) {
        if(p == targetCol){
          checkRep();
          return;
        }

        Card cardToMove = p.removeCard(cardId);
        targetCol.addCard(cardToMove);
        checkRep();
        return;
      }
    }
    throw new NoSuchElementException("no card with cardId " + cardId + " exists on this board");

  }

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
  @Override
  public void deleteCard(int cardId) {
    // TODO: Find cardId across columns, remove it, and call checkRep()
    checkRep();
     for (PriorityColumn p : columns.values()) {
      if (p.containsCard(cardId)) {
        p.removeCard(cardId);
        checkRep();
        return;
      }
    }
    throw new NoSuchElementException("no card with cardId " + cardId + " exists on this board");
  }

  /**
   * Returns an unmodifiable list of all columns on this board in left-to-right display order.
   *
   * @return an unmodifiable list of this board's PriorityColumns in display order
   */
    @Override
  public List<PriorityColumn> getColumns() {
    checkRep();
    List<PriorityColumn> result = new ArrayList<>();
    for (PriorityColumn col : columns.values()) {
      PriorityColumn colCopy = new PriorityColumnImpl(col.getName());
      for (Card card : col.getCards()) {
        colCopy.addCard(card);
      }
      result.add(colCopy);
    }
    return List.copyOf(result);
  }



  /**
   * Returns a deep copy of this KanbanBoard so callers (such as BoardHistory)
   * can store independent snapshots without aliasing mutable column state.
   *
   * @return an independent deep copy of this board and all its columns and cards
   */
  @Override
  public KanbanBoard copy() {
    // TODO: Return a deep copy of this KanbanBoard (including new PriorityColumns and nextCardId)
    checkRep();
    KanbanBoardImpl boardCopy = new KanbanBoardImpl();
    for(PriorityColumn colCopy : this.getColumns()){
      boardCopy.columns.put(colCopy.getName(), colCopy);
    }
    boardCopy.nextCardId = this.nextCardId;
    boardCopy.checkRep();
    return boardCopy;
  }
}

