package kanban;
import kanban.PriorityItems.Priority;

/**
 * An *immutable* task card on a Kanban board.
 *
 * A Card represents a single work item and consists of:
 *   - a unique positive integer identifier (id),
 *   - a non-null, non-blank title,
 *   - a non-null description (which may be empty), and
 *   - a non-null Priority level (HIGH, MEDIUM, or LOW).
 *
 * For example, a card might have abstract state:
 *     (id = 1, title = "Write JUnit tests", description = "Cover edge cases", priority = HIGH)
 *
 * Because Card is immutable, its fields never change after construction. Updating a
 * card's text via withUpdates(String, String) produces a new Card instance while
 * preserving the original id and priority.
 *
 * Two Cards are considered equal via equals() if and only if they have the same
 * id, title, description, and priority.
 */
public interface Card {

  /**
   * Returns the unique positive identifier of this card.
   *
   * @return this card's id (guaranteed to be strictly positive)
   */
  public int getId();

  /**
   * Returns the title of this card.
   *
   * @return this card's title (guaranteed to be non-null and non-blank)
   */
  public String getTitle();

  /**
   * Returns the description of this card.
   *
   * @return this card's description (guaranteed to be non-null)
   */
  public String getDescription();

  /**
   * Returns the priority level of this card.
   *
   * @return this card's priority (guaranteed to be non-null)
   */
  public Priority getPriority();

  /**
   * Returns a new Card with updated title and description text, preserving this
   * card's id and priority. This Card is not modified.
   *
   * @param newTitle       the new title for the card; must be non-null and non-blank
   * @param newDescription the new description for the card; must be non-null
   * @return a new Card with the given title and description and the same id and priority
   *
   * @throws IllegalArgumentException if newTitle is null or blank, or if newDescription is null
   */
  public Card withUpdates(String newTitle, String newDescription);
}
