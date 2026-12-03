package kanban;
import java.util.Objects;
import kanban.PriorityItems.Priority;

/**
 * Immutable implementation of the Card ADT.
 */
public final class CardImpl implements Card {

  // Representation Invariant (RI):
  //   - id > 0
  //   - title != null && !title.isBlank()
  //   - description != null
  //   - priority != null
  //
  // Abstraction Function (AF):
  //   AF(this) = an immutable Kanban task card with identifier this.id,
  //              title this.title, description this.description, and
  //              priority level this.priority.

  private final int id;
  private final String title;
  private final String description;
  private final Priority priority;

  /**
   * Checks that the representation invariant holds.
   */
  private void checkRep() {
    if (id <= 0) {
      throw new IllegalArgumentException("id must be strictly positive");
    }
    if (title == null || title.isBlank()) {
      throw new IllegalArgumentException("title must be non-null and non-blank");
    }
    if (description == null) {
      throw new IllegalArgumentException("description must be non-null");
    }
    if (priority == null) {
      throw new IllegalArgumentException("priority must be non-null");
    }
  }

  /**
   * Constructs a new valid CardImpl.
   *
   * @param id          unique positive identifier for this card
   * @param title       non-null, non-blank title
   * @param description non-null description (may be empty)
   * @param priority    non-null priority level
   * @throws IllegalArgumentException if id <= 0, title is null or blank,
   *         description is null, or priority is null
   */
  private CardImpl(Builder builder) {
    // TODO: Initialize fields and call checkRep()
    this.id = builder.id;
    this.title = builder.title;
    this.description = builder.description;
    this.priority = builder.priority;
    checkRep();
    
  }

  public static class Builder{
    private final int id;
    private final String title;
    private String description = "";
    private final Priority priority; 

    public Builder(int id, String title, Priority priority){
      this.id = id;
      this.title = title;
      this.priority = priority;
      
    }
    public Builder description(String description){
      this.description = description;
      return this;
    }
    public CardImpl build(){
      return new CardImpl(this);
    }
  }


  /**
   * Returns the unique positive identifier of this card.
   *
   * @return this card's id (guaranteed to be strictly positive)
   */
  @Override
  public int getId() {
    checkRep();
    return this.id;
  }


  /**
   * Returns the title of this card.
   *
   * @return this card's title (guaranteed to be non-null and non-blank)
   */
  @Override
  public String getTitle() {
    checkRep();
    return this.title;
  }

  /**
   * Returns the description of this card.
   *
   * @return this card's description (guaranteed to be non-null)
   */
  @Override
  public String getDescription() {
    checkRep();
    return this.description;
  }

  /**
   * Returns the priority level of this card.
   *
   * @return this card's priority (guaranteed to be non-null)
   */ 
  @Override
  public Priority getPriority() {
    checkRep();
    return this.priority;
  }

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
  @Override
  public Card withUpdates(String newTitle, String newDescription) {
    // TODO: Validate newTitle and newDescription, then return a new CardImpl
    if(newTitle == null || newTitle.isBlank())
      throw new IllegalArgumentException("New Title cannot be null or blank");
    if(newDescription == null)
      throw new IllegalArgumentException("New Description cannot be null");

    return new Builder(this.id, newTitle, this.priority)
    .description(newDescription)
    .build();

  }

  @Override
  public boolean equals(Object o) {
    if(this == o)
      return true;
    if (!(o instanceof Card other)) {
      return false;
    }
    return this.id == other.getId()
    && this.title.equals(other.getTitle())
    && this.description.equals(other.getDescription())
    && this.priority.equals(other.getPriority());
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, title, description, priority);
  }
}
