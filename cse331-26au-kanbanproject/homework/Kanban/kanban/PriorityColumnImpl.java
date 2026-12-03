package kanban;

import java.util.*;

/**
 * Mutable implementation of the PriorityColumn ADT.
 */
public class PriorityColumnImpl implements PriorityColumn {

  // Representation Invariant (RI):
  //   - name != null && !name.isBlank()
  //   - cards != null and contains no null elements
  //   - All cards in cards have distinct id values
  //   - cards is ordered strictly according to CARD_ORDER (Priority HIGH < MEDIUM < LOW,
  //     breaking ties by card.getId() in ascending order)
  //
  // Abstraction Function (AF):
  //   AF(this) = a workflow column named this.name containing the sequence of
  //              cards in this.cards in sorted priority order.

  //This Comparator constructor is used to build an empty TreeSet object in which elements will need an external specification of the sorting order, in this case by Priority first, id breaks the tie
    private static final Comparator<Card> CARD_ORDER = new Comparator<Card>() {
      @Override
      public int compare(Card c1, Card c2) {
          int result = c1.getPriority().type().compareTo(c2.getPriority().type());
          if (result != 0) {
              return result;
          }
          return Integer.compare(c1.getId(), c2.getId());
      }
  };

  private String name;
  private final Set<Card> cards;

  /**
   * Checks that the representation invariant holds.
   */
  private void checkRep() {
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("column name must be non-null and non-blank");
    }
    if (cards == null) {
      throw new IllegalArgumentException("cards collection must be non-null");
    }

    Set<Integer> seenIds = new HashSet<>();
    Card prev = null;
    for (Card curr : cards) {
      if (curr == null) {
        throw new IllegalArgumentException("cards collection must not contain null");
      }
      if (!seenIds.add(curr.getId())) {
        throw new IllegalArgumentException("duplicate card id in column: " + curr.getId());
      }
      if (prev != null && CARD_ORDER.compare(prev, curr) >= 0) {
        throw new IllegalArgumentException("cards are not strictly sorted by priority and id");
      }
      prev = curr;
    }
  }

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
  @Override
  public void rename(String newName) {
      checkRep();

      if (newName == null || newName.isBlank()) {
          throw new IllegalArgumentException(
              "newName cannot be null or blank");
      }

      this.name = newName;

      checkRep();
  }

  /**
   * Creates an empty PriorityColumn with the given name.
   *
   * @param name the name of this column; must be non-null and non-blank
   * @throws IllegalArgumentException if name is null or blank
   */
  public PriorityColumnImpl(String name) {
    // TODO: Initialize fields (e.g., new TreeSet<>(CARD_ORDER)) and call checkRep()
    if(name == null || name.isBlank())
      throw new IllegalArgumentException("Name cannot be null or blank");
    this.name = name;
    this.cards = new TreeSet<>(CARD_ORDER);
    checkRep();
  }

  /**
   * Returns the name of this column.
   *
   * @return this column's name (guaranteed to be non-null and non-blank)
   */
  @Override
  public String getName() {
    checkRep();
    return this.name;
  }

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
  @Override
  public void addCard(Card card) {
    // TODO: Validate card (non-null, no duplicate id), insert into cards, and call checkRep()
    checkRep();
    if(card == null)
      throw new IllegalArgumentException("card cannot be null");
    if(containsCard(card.getId()))
      throw new IllegalArgumentException("card cannot have duplicate id");
    this.cards.add(card);
    checkRep();
  }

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
  @Override
  public Card removeCard(int cardId) {
    checkRep();
    Card toRemove = null; 
    for(Card curr : this.cards){
      if(curr.getId() == cardId){
        toRemove = curr;
        break;
      }
    }
    if(toRemove == null)
      throw new NoSuchElementException("no card with cardId " + cardId + " exists in this column");
    this.cards.remove(toRemove);
    checkRep();
    return toRemove;
  }

  /**
   * Checks whether this column currently contains a card with the given identifier.
   *
   * @param cardId the card identifier to search for
   * @return true if a card with getId() == cardId is in this column; false otherwise
   */
  @Override
  public boolean containsCard(int cardId) {
    checkRep();
    for(Card curr: this.cards){
      if(curr.getId() == cardId)
        return true;
    }
    return false;
  }

  /**
   * Returns an unmodifiable list of all cards in this column in sorted priority order.
   *
   * @return an unmodifiable list of this column's cards, ordered from highest to lowest
   *         priority (with ascending id breaking ties); empty if the column has no cards
   */
  @Override
  public List<Card> getCards() {
    checkRep();
    return List.copyOf(cards);
  }
}
