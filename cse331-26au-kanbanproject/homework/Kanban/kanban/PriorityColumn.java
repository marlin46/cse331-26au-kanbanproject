package kanban;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * A *mutable* workflow column on a Kanban board that automatically keeps its
 * cards ordered by priority.
 *
 * A PriorityColumn consists of:
 *   - a non-null, non-blank column name (e.g., "Haven't Done", "In Progress", "Done"), and
 *   - an ordered sequence of unique Cards (which may be empty, never null).
 *
 * Cards within a PriorityColumn are ordered strictly from highest priority to
 * lowest priority (HIGH before MEDIUM before LOW). If two or more cards share
 * the same priority, ties are broken by id in ascending order (smaller id
 * appears earlier).
 *
 * For example, if a column named "In Progress" contains:
 *     [(id=3, LOW), (id=1, HIGH), (id=2, HIGH)]
 * its sorted sequence is:
 *     [(id=1, HIGH), (id=2, HIGH), (id=3, LOW)]
 *
 * It is an invariant that no two cards in a PriorityColumn share the same id.
 */
public interface PriorityColumn {

  /**
   * Returns the name of this column.
   *
   * @return this column's name (guaranteed to be non-null and non-blank)
   */
  public String getName();

  /**
 * Renames this column without changing its cards or their ordering.
 *
 * @param newName the new name for this column; must be non-null and non-blank
 * @modifies this
 * @effects updates this column so that getName().equals(newName), while
 * preserving all cards currently contained in the column and their
 * priority-sorted order
 *
 * @throws IllegalArgumentException if newName is null or blank,
 * leaving this column unchanged
 */
public void rename(String newName);

  /**
   * Inserts a card into this column in its proper priority-sorted position.
   *
   * @param card the card to add; must be non-null and must not have an id
   *             already present in this column
   * @modifies this
   * @effects adds card to this column while maintaining sorted order by
   *          priority (and ascending id for ties)
   *
   * @throws IllegalArgumentException if card is null or if a card with
   *         card.getId() already exists in this column, leaving this unchanged
   */
  public void addCard(Card card);

  /**
   * Removes and returns the card with the specified identifier from this column.
   *
   * @param cardId the unique identifier of the card to remove
   * @return the removed Card
   * @modifies this
   * @effects removes the card with getId() == cardId from this column,
   *          preserving the relative order of all remaining cards
   *
   * @throws NoSuchElementException if no card with cardId exists in this column,
   *         leaving this unchanged
   */
  public Card removeCard(int cardId);

  /**
   * Checks whether this column currently contains a card with the given identifier.
   *
   * @param cardId the card identifier to search for
   * @return true if a card with getId() == cardId is in this column; false otherwise
   */
  public boolean containsCard(int cardId);

  /**
   * Returns an unmodifiable list of all cards in this column in sorted priority order.
   *
   * @return an unmodifiable list of this column's cards, ordered from highest to lowest
   *         priority (with ascending id breaking ties); empty if the column has no cards
   */
  public List<Card> getCards();
}
