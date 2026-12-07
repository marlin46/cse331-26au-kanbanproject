package kanban;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.*;
import kanban.PriorityItems.Priority;
import kanban.PriorityItems.PriorityType;

// Specification-based tests for the Kanban project.
//
// This file is graded.
//
// Tests here rely only on behavior described by the public specifications.
// The tests cover Card, PriorityColumn, KanbanBoard, and BoardHistory,
// including normal behavior, edge partitions, mutations, defensive copies,
// priority ordering, unique card IDs, and undo/redo state transitions.
public class KanbanBoardSpecTest {

  private static final boolean slow_checks = true;

  // SECTION I: Card Construction
  //
  // Branch Coverage requires tests for non-empty and empty description
  // construction partitions.
  // Card construction does not contain implementation loops.

  // TEST I.1: testCardConstruction
  // HOW IT MEETS SPEC:
  // Tests construction of a card with a non-empty description and verifies
  // that getId(), getTitle(), getDescription(), and getPriority() report
  // the abstract state supplied to the builder.
  @Test
  public void testCardConstruction() {
    Card card = new CardImpl.Builder(
        1, "Write tests", new Priority(PriorityType.HIGH))
        .description("Cover edge cases")
        .build();

    assertEquals(1, card.getId());
    assertEquals("Write tests", card.getTitle());
    assertEquals("Cover edge cases", card.getDescription());
    assertEquals(new Priority(PriorityType.HIGH), card.getPriority());
  }

  // TEST I.2: testCardConstructionEmptyDescription
  // HOW IT MEETS SPEC:
  // The description partition may be empty. This test verifies that an empty
  // description is retained rather than changed or rejected.
  @Test
  public void testCardConstructionEmptyDescription() {
    Card card = new CardImpl.Builder(
        2, "Deploy", new Priority(PriorityType.LOW))
        .description("")
        .build();

    assertEquals("", card.getDescription());
  }



  // SECTION II: Card.withUpdates
  //
  // Branch Coverage requires the successful-update partition.
  //
  // Loop Coverage: withUpdates contains no loops.

  // TEST II.1: testWithUpdates
  // HOW IT MEETS SPEC:
  // withUpdates returns a new card, preserves id and priority, replaces title
  // and description, and does not change the original card.
  @Test
  public void testWithUpdates() {
    Card original = new CardImpl.Builder(
        7, "Draft", new Priority(PriorityType.MEDIUM))
        .description("Before")
        .build();

    Card updated = original.withUpdates("Final", "After");

    assertNotSame(original, updated);
    assertEquals("Draft", original.getTitle());
    assertEquals("Before", original.getDescription());
    assertEquals(7, updated.getId());
    assertEquals("Final", updated.getTitle());
    assertEquals("After", updated.getDescription());
    assertEquals(new Priority(PriorityType.MEDIUM), updated.getPriority());
  }

  // TEST II.2: testWithUpdatesEmptyDescription
  // HOW IT MEETS SPEC:
  // A description may be empty, so withUpdates can update a card to an empty
  // description while preserving id and priority.
  @Test
  public void testWithUpdatesEmptyDescription() {
    Card original = new CardImpl.Builder(
        8, "Valid", new Priority(PriorityType.HIGH))
        .description("Before")
        .build();

    Card updated = original.withUpdates("Valid", "");

    assertEquals("", updated.getDescription());
    assertEquals(8, updated.getId());
    assertEquals(new Priority(PriorityType.HIGH), updated.getPriority());
  }

  // SECTION III: Card observer methods
  //
  // Observer methods report the card's id, title, description, and priority.

  // TEST III.1: testCardGetId
  // HOW IT MEETS SPEC:
  // getId reports the card ID supplied during construction.
  @Test
  public void testCardGetId() {
    Card card = new CardImpl.Builder(
        9, "Observe", new Priority(PriorityType.HIGH)).build();

    assertEquals(9, card.getId());
  }

  // TEST III.2: testCardGetTitle
  // HOW IT MEETS SPEC:
  // getTitle reports the card title supplied during construction.
  @Test
  public void testCardGetTitle() {
    Card card = new CardImpl.Builder(
        10, "Observer title", new Priority(PriorityType.HIGH)).build();

    assertEquals("Observer title", card.getTitle());
  }

  // TEST III.3: testCardGetDescription
  // HOW IT MEETS SPEC:
  // getDescription reports the description supplied during construction.
  @Test
  public void testCardGetDescription() {
    Card card = new CardImpl.Builder(
        11, "Observe", new Priority(PriorityType.HIGH))
        .description("Observer description")
        .build();

    assertEquals("Observer description", card.getDescription());
  }

  // TEST III.4: testCardGetPriority
  // HOW IT MEETS SPEC:
  // getPriority reports the priority supplied during construction.
  @Test
  public void testCardGetPriority() {
    Priority priority = new Priority(PriorityType.LOW);
    Card card = new CardImpl.Builder(12, "Observe", priority).build();

    assertEquals(priority, card.getPriority());
  }


  // SECTION IV: PriorityColumn observer methods
  //
  // Each PriorityColumn observer is tested independently.

  // TEST IV.1: testPriorityColumnGetName
  // HOW IT MEETS SPEC:
  // getName reports the name supplied during construction.
  @Test
  public void testPriorityColumnGetName() {
    PriorityColumn column = new PriorityColumnImpl("Doing");

    assertEquals("Doing", column.getName());
  }

  // TEST IV.2: testPriorityColumnContainsCard
  // HOW IT MEETS SPEC:
  // containsCard reports whether the requested ID is present.
  @Test
  public void testPriorityColumnContainsCard() {
    PriorityColumn column = new PriorityColumnImpl("Doing");
    Card card = new CardImpl.Builder(
        13, "Observe", new Priority(PriorityType.MEDIUM)).build();
    column.addCard(card);

    assertTrue(column.containsCard(13));
    assertFalse(column.containsCard(14));
  }

  // TEST IV.3: testPriorityColumnGetCards
  // HOW IT MEETS SPEC:
  // getCards returns the cards in order and does not expose a mutable list.
  @Test
  public void testPriorityColumnGetCards() {
    PriorityColumn column = new PriorityColumnImpl("Doing");
    Card high = new CardImpl.Builder(
        14, "High", new Priority(PriorityType.HIGH)).build();
    Card low = new CardImpl.Builder(
        15, "Low", new Priority(PriorityType.LOW)).build();
    column.addCard(low);
    column.addCard(high);

    List<Card> cards = column.getCards();
    assertEquals(List.of(high, low), cards);
    assertThrows(UnsupportedOperationException.class, cards::clear);
  }

  // SECTION V: PriorityColumn Constructor and getName observer
  //
  // Branch Coverage requires tests for an empty column and a populated column.
  // Loop Coverage for getName: getName has no loops.
  // Loop Coverage for column construction/checks: no public-method loop is
  // observable, but the following tests exercise empty and populated column
  // partitions for getCards and containsCard.

  // TEST V.1: testEmptyPriorityColumn
  // HOW IT MEETS SPEC:
  // A newly constructed column has the requested name and contains no cards.
  // Loop Coverage: containsCard has 0 iterations.
  @Test
  public void testEmptyPriorityColumn() {
    PriorityColumn column = new PriorityColumnImpl("Todo");

    assertEquals("Todo", column.getName());
    assertFalse(column.containsCard(1));
    assertEquals(List.of(), column.getCards());
  }


  // SECTION VI: PriorityColumn.addCard
  //
  // Branch Coverage is achieved with an empty column, one card, and multiple
  // cards. Separate priority partitions verify HIGH, MEDIUM, and LOW insertion.
  // Equal-priority IDs verify ascending ID tie-breaking.
  //
  // Loop Coverage:
  //   - 0 iterations: empty column before the first add
  //   - 1 iteration: a one-card column
  //   - >1 iterations: a multiple-card column

  // TEST VI.1: testAddOneCard
  // HOW IT MEETS SPEC:
  // addCard inserts a card into an empty column. This covers the 1-card
  // partition and exactly 1 loop iteration for contains/observer operations.
  @Test
  public void testAddOneCard() {
    PriorityColumn column = new PriorityColumnImpl("Doing");
    Card card = new CardImpl.Builder(
        3, "Only", new Priority(PriorityType.HIGH))
        .description("")
        .build();

    column.addCard(card);

    assertTrue(column.containsCard(3));
    assertEquals(List.of(card), column.getCards());
  }

  // TEST VI.2: testAddHighMediumLow
  // HOW IT MEETS SPEC:
  // Cards in a column must be strictly ordered from HIGH to MEDIUM to LOW.
  // Loop Coverage: insertion/checking involves more than 1 card.
  @Test
  public void testAddHighMediumLow() {
    PriorityColumn column = new PriorityColumnImpl("Backlog");
    Card low = new CardImpl.Builder(
        2, "Low", new Priority(PriorityType.LOW)).build();
    Card medium = new CardImpl.Builder(
        4, "Medium", new Priority(PriorityType.MEDIUM)).build();
    Card high = new CardImpl.Builder(
        9, "High", new Priority(PriorityType.HIGH)).build();

    column.addCard(low);
    column.addCard(medium);
    column.addCard(high);

    assertEquals(List.of(high, medium, low), column.getCards());
  }

  // TEST VI.3: testAddEqualPrioritySortedById
  // HOW IT MEETS SPEC:
  // Equal-priority cards are ordered by ascending card ID, independent of
  // insertion order.
  @Test
  public void testAddEqualPrioritySortedById() {
    PriorityColumn column = new PriorityColumnImpl("Todo");
    Card highNine = new CardImpl.Builder(
        9, "Nine", new Priority(PriorityType.HIGH)).build();
    Card highOne = new CardImpl.Builder(
        1, "One", new Priority(PriorityType.HIGH)).build();
    Card highFive = new CardImpl.Builder(
        5, "Five", new Priority(PriorityType.HIGH)).build();

    column.addCard(highNine);
    column.addCard(highFive);
    column.addCard(highOne);

    assertEquals(List.of(highOne, highFive, highNine), column.getCards());
  }

  // SECTION VII: PriorityColumn.removeCard
  //
  // Branch Coverage requires removal of a present card and removal of an
  // absent card. The specification makes absence throw NoSuchElementException
  // and leave the column unchanged.
  //
  // Loop Coverage:
  //   - 0 iterations: one-card column search cannot find the target
  //   - 1 iteration: target is the first card
  //   - >1 iterations: target follows earlier cards or is absent

  // TEST VII.1: testRemoveCard
  // HOW IT MEETS SPEC:
  // removeCard removes and returns the card with the specified ID.
  // Loop Coverage: removal iterates through the target card.
  @Test
  public void testRemoveCard() {
    PriorityColumn column = new PriorityColumnImpl("Doing");
    Card only = new CardImpl.Builder(
        3, "Only", new Priority(PriorityType.HIGH)).build();
    column.addCard(only);

    assertEquals(only, column.removeCard(3));
    assertFalse(column.containsCard(3));
    assertEquals(List.of(), column.getCards());
  }

  // TEST VII.2: testRemoveCardPreservesOrder
  // HOW IT MEETS SPEC:
  // Removing a middle card preserves the relative order of all remaining cards.
  // Loop Coverage: the implementation search iterates more than 1 time.
  @Test
  public void testRemoveCardPreservesOrder() {
    PriorityColumn column = new PriorityColumnImpl("Backlog");
    Card first = new CardImpl.Builder(
        1, "First", new Priority(PriorityType.HIGH)).build();
    Card second = new CardImpl.Builder(
        2, "Second", new Priority(PriorityType.HIGH)).build();
    Card third = new CardImpl.Builder(
        3, "Third", new Priority(PriorityType.MEDIUM)).build();
    column.addCard(first);
    column.addCard(second);
    column.addCard(third);

    assertEquals(second, column.removeCard(2));
    assertEquals(List.of(first, third), column.getCards());
  }

  // TEST VII.3: testRemoveMissingCard
  // HOW IT MEETS SPEC:
  // A missing card is a NoSuchElementException partition. The column remains
  // unchanged after the failed operation.
  // Loop Coverage: search completes more than 1 iteration and no match is found.
  @Test
  public void testRemoveMissingCard() {
    PriorityColumn column = new PriorityColumnImpl("Review");
    Card one = new CardImpl.Builder(
        5, "One", new Priority(PriorityType.HIGH)).build();
    Card two = new CardImpl.Builder(
        6, "Two", new Priority(PriorityType.LOW)).build();
    column.addCard(one);
    column.addCard(two);

    assertThrows(NoSuchElementException.class,
        () -> column.removeCard(99));
    assertEquals(List.of(one, two), column.getCards());
  }

  // TEST VII.4: testRemoveMissingCardFromEmptyColumn
  // HOW IT MEETS SPEC:
  // Removing a missing card from an empty column throws
  // NoSuchElementException and leaves the column empty.
  // Loop Coverage: removeCard search loop executes 0 times.
  @Test
  public void testRemoveMissingCardFromEmptyColumn() {
    PriorityColumn column = new PriorityColumnImpl("Todo");

    assertThrows(NoSuchElementException.class,
        () -> column.removeCard(1));
    assertEquals(List.of(), column.getCards());
  }


  // SECTION VIII: PriorityColumn.containsCard and getCards observers
  //
  // Branch Coverage requires present and absent card partitions.
  // Loop Coverage:
  //   - 0 iterations: empty column
  //   - 1 iteration: one-card column
  //   - >1 iterations: multiple-card column
  //
  // getCards is observed as an unmodifiable list.

// TEST VIII.0: testContainsCardEmptyColumn
//containsCard reports false for an empty column and thus has no first ID.
//Loo coverage: searches cover 0 iteration across cards
    @Test
    public void testContainsCardEmptyColumn() {

    PriorityColumn column = new PriorityColumnImpl("Todo");

    assertFalse(column.containsCard(1));
    }

  // TEST VIII.1: testContainsCardPresentAndAbsent
  // HOW IT MEETS SPEC:
  // containsCard reports true for a present ID and false for an absent ID.
  // Loop Coverage: present searches cover 1 and >1 iterations across cards.
  @Test
  public void testContainsCardPresentAndAbsent() {
    PriorityColumn column = new PriorityColumnImpl("Todo");
    column.addCard(new CardImpl.Builder(
        1, "First", new Priority(PriorityType.HIGH)).build());
    column.addCard(new CardImpl.Builder(
        2, "Second", new Priority(PriorityType.LOW)).build());

    assertTrue(column.containsCard(1));
    assertTrue(column.containsCard(2));
    assertFalse(column.containsCard(99));
  }

  // TEST VIII.2: testGetCardsIsUnmodifiable
  // HOW IT MEETS SPEC:
  // getCards returns an unmodifiable list. A mutation attempt must not alter
  // the column.
  @Test
  public void testGetCardsIsUnmodifiable() {
    PriorityColumn column = new PriorityColumnImpl("Todo");
    Card card = new CardImpl.Builder(
        1, "Task", new Priority(PriorityType.HIGH)).build();
    column.addCard(card);

    List<Card> returned = column.getCards();
    assertThrows(UnsupportedOperationException.class,
        () -> returned.clear());
    assertEquals(List.of(card), column.getCards());
  }


  // SECTION IX: PriorityColumn.rename
  //
  // Branch Coverage requires renaming an empty column and renaming a populated
  // column while preserving its cards and priority-sorted order.
  //
  // Loop Coverage:
  //   - 0 iterations: renaming an empty column
  //   - >1 iterations: renaming a multiple-card column

  // TEST IX.1: testRenamePriorityColumnEmpty
  // HOW IT MEETS SPEC:
  // rename changes the name of an empty column.
  // Loop Coverage: the card sequence executes 0 iterations.
  @Test
  public void testRenamePriorityColumnEmpty() {
    PriorityColumn column = new PriorityColumnImpl("Todo");

    column.rename("In Progress");

    assertEquals("In Progress", column.getName());
    assertEquals(List.of(), column.getCards());
  }

  // TEST IX.2: testRenamePriorityColumnPreservesCards
  // HOW IT MEETS SPEC:
  // rename changes the column name while preserving every card and the
  // priority-sorted order.
  // Loop Coverage: the card sequence contains more than 1 iteration.
  @Test
  public void testRenamePriorityColumnPreservesCards() {
    PriorityColumn column = new PriorityColumnImpl("Todo");
    Card high = new CardImpl.Builder(
        1, "High", new Priority(PriorityType.HIGH)).build();
    Card low = new CardImpl.Builder(
        2, "Low", new Priority(PriorityType.LOW)).build();
    column.addCard(low);
    column.addCard(high);

    column.rename("In Progress");

    assertEquals("In Progress", column.getName());
    assertEquals(List.of(high, low), column.getCards());
  }

  // TEST IX.3: testRenamePriorityColumnOneCard
  // HOW IT MEETS SPEC:
  // rename changes the column name without changing a one-card column.
  // Loop Coverage: the column card/check loop executes exactly 1 time.
  @Test
  public void testRenamePriorityColumnOneCard() {
    PriorityColumn column = new PriorityColumnImpl("Todo");
    Card card = new CardImpl.Builder(
        1, "Task", new Priority(PriorityType.HIGH)).build();
    column.addCard(card);

    column.rename("In Progress");

    assertEquals("In Progress", column.getName());
    assertEquals(List.of(card), column.getCards());
  }


  // SECTION X: KanbanBoard Constructor and addColumn
  //
  // Branch Coverage requires an empty board, a first column, and appending
  // additional columns. Unique-name behavior follows the public specification.
  //
  // Loop Coverage for getColumns/checks:
  //   - 0 iterations: empty board
  //   - 1 iteration: one-column board
  //   - >1 iterations: multiple-column board

  // TEST X.1: testEmptyKanbanBoard
  // HOW IT MEETS SPEC:
  // A new board has no columns.
  // Loop Coverage: getColumns iterates 0 times.
  @Test
  public void testEmptyKanbanBoard() {
    KanbanBoard board = new KanbanBoardImpl();

    assertEquals(List.of(), board.getColumns());
  }

  // TEST X.2: testAddOneColumn
  // HOW IT MEETS SPEC:
  // addColumn appends a new empty column.
  // Loop Coverage: getColumns iterates exactly 1 time.
  @Test
  public void testAddOneColumn() {
    KanbanBoard board = new KanbanBoardImpl();

    board.addColumn("Todo");

    assertEquals(List.of("Todo"),
        board.getColumns().stream()
            .map(PriorityColumn::getName).toList());
    assertEquals(List.of(),
        board.getColumns().get(0).getCards());
  }

  // TEST X.3: testAddMultipleColumnsPreservesOrder
  // HOW IT MEETS SPEC:
  // addColumn appends columns in left-to-right insertion order.
  // Loop Coverage: getColumns iterates more than 1 time.
  @Test
  public void testAddMultipleColumnsPreservesOrder() {
    KanbanBoard board = new KanbanBoardImpl();
    board.addColumn("Todo");
    board.addColumn("Doing");
    board.addColumn("Done");

    assertEquals(List.of("Todo", "Doing", "Done"),
        board.getColumns().stream()
            .map(PriorityColumn::getName).toList());
  }

  // SECTION XI: KanbanBoard.renameColumn
  //
  // Branch Coverage requires first/middle/last location, same-name no-op,
  // and missing-column behavior. The middle-column test is especially important
  // because rename must preserve display position.
  //
  // Loop Coverage:
  //   - 1 iteration: one-column rename
  //   - >1 iterations: middle or last rename in a larger sequence

  // TEST XI.1: testRenameMiddleColumnPreservesPositionAndCards
  // HOW IT MEETS SPEC:
  // Renaming a middle column keeps it in the same position and keeps every card
  // in that column.
  // Loop Coverage: board iteration examines more than 1 column.
  @Test
  public void testRenameMiddleColumnPreservesPositionAndCards() {
    KanbanBoard board = new KanbanBoardImpl();
    board.addColumn("Todo");
    board.addColumn("Doing");
    board.addColumn("Done");
    Card card = board.createCard(
        "Doing", "Task", "Description", new Priority(PriorityType.HIGH));

    board.renameColumn("Doing", "In Progress");

    assertEquals(List.of("Todo", "In Progress", "Done"),
        board.getColumns().stream()
            .map(PriorityColumn::getName).toList());

    PriorityColumn inProgress = null;
    for (PriorityColumn column : board.getColumns()) {
      if (column.getName().equals("In Progress")) {
        inProgress = column;
      }
    }
    assertNotNull(inProgress);
    assertEquals(List.of(card), inProgress.getCards());
  }

  // TEST XI.2: testRenameColumnToSameName
  // HOW IT MEETS SPEC:
  // oldName.equals(newName) has no effect.
  @Test
  public void testRenameColumnToSameName() {
    KanbanBoard board = new KanbanBoardImpl();
    board.addColumn("Todo");
    board.addColumn("Doing");

    board.renameColumn("Doing", "Doing");

    assertEquals(List.of("Todo", "Doing"),
        board.getColumns().stream()
            .map(PriorityColumn::getName).toList());
  }

  // TEST XI.3: testRenameMissingColumn
  // HOW IT MEETS SPEC:
  // No column named oldName is a NoSuchElementException partition.
  @Test
  public void testRenameMissingColumn() {
    KanbanBoard board = new KanbanBoardImpl();
    board.addColumn("Todo");

    assertThrows(NoSuchElementException.class,
        () -> board.renameColumn("Missing", "New"));
  }

  // TEST XI.4: testRenameMissingColumnOnEmptyBoard
  // HOW IT MEETS SPEC:
  // Renaming a missing column on an empty board throws
  // NoSuchElementException.
  // Loop Coverage: renameColumn's board-iteration loop executes 0 times.
  @Test
  public void testRenameMissingColumnOnEmptyBoard() {
    KanbanBoard board = new KanbanBoardImpl();

    assertThrows(NoSuchElementException.class,
        () -> board.renameColumn("Missing", "New"));
  }

  // TEST XI.5: testRenameOnlyColumn
  // HOW IT MEETS SPEC:
  // Renaming the sole column changes only its name and preserves its position.
  // Loop Coverage: renameColumn iteration executes exactly 1 time.
  @Test
  public void testRenameOnlyColumn() {
    KanbanBoard board = new KanbanBoardImpl();
    board.addColumn("Todo");

    board.renameColumn("Todo", "Backlog");

    assertEquals(List.of("Backlog"),
        board.getColumns().stream()
            .map(PriorityColumn::getName).toList());
  }

  // SECTION XII: KanbanBoard.removeColumn
  //
  // Branch Coverage requires removing first, middle, and last columns.
  // Loop Coverage:
  //   - 1 iteration: only remaining column
  //   - >1 iterations: board has multiple columns

  // TEST XII.1: testRemoveFirstColumn
  // HOW IT MEETS SPEC:
  // Removing the left-most column leaves the remaining display order unchanged.
  @Test
  public void testRemoveFirstColumn() {
    KanbanBoard board = new KanbanBoardImpl();
    board.addColumn("Todo");
    board.addColumn("Doing");
    board.addColumn("Done");

    board.removeColumn("Todo");

    assertEquals(List.of("Doing", "Done"),
        board.getColumns().stream()
            .map(PriorityColumn::getName).toList());
  }

  // TEST XII.2: testRemoveMiddleColumn
  // HOW IT MEETS SPEC:
  // Removing a middle column leaves the first and last columns in order.
  @Test
  public void testRemoveMiddleColumn() {
    KanbanBoard board = new KanbanBoardImpl();
    board.addColumn("Todo");
    board.addColumn("Doing");
    board.addColumn("Done");

    board.removeColumn("Doing");

    assertEquals(List.of("Todo", "Done"),
        board.getColumns().stream()
            .map(PriorityColumn::getName).toList());
  }

  // TEST XII.3: testRemoveLastColumn
  // HOW IT MEETS SPEC:
  // Removing the right-most column leaves earlier columns unchanged.
  @Test
  public void testRemoveLastColumn() {
    KanbanBoard board = new KanbanBoardImpl();
    board.addColumn("Todo");
    board.addColumn("Doing");
    board.addColumn("Done");

    board.removeColumn("Done");

    assertEquals(List.of("Todo", "Doing"),
        board.getColumns().stream()
            .map(PriorityColumn::getName).toList());
  }

  // TEST XII.4: testRemoveColumnRemovesCards
  // HOW IT MEETS SPEC:
  // Removing a column removes every card contained in that column.
  @Test
  public void testRemoveColumnRemovesCards() {
    KanbanBoard board = new KanbanBoardImpl();
    board.addColumn("Todo");
    board.addColumn("Done");
    board.createCard(
        "Done", "Task", "", new Priority(PriorityType.HIGH));

    board.removeColumn("Done");

    assertEquals(List.of("Todo"),
        board.getColumns().stream()
            .map(PriorityColumn::getName).toList());
  }

  // TEST XII.5: testRemoveMissingColumn
  // HOW IT MEETS SPEC:
  // A missing column is a NoSuchElementException partition.
  @Test
  public void testRemoveMissingColumn() {
    KanbanBoard board = new KanbanBoardImpl();
    board.addColumn("Todo");

    assertThrows(NoSuchElementException.class,
        () -> board.removeColumn("Missing"));
  }


  // SECTION XIII: KanbanBoard.createCard
  //
  // Branch Coverage requires the first card, additional cards, destination
  // column found, missing destination, and all priority partitions.
  //
  // Loop Coverage:
  //   - 0 iterations: no existing cards in the destination
  //   - 1 iteration: one existing card
  //   - >1 iterations: multiple existing cards

  // TEST XIII.1: testCreateFirstCard
  // HOW IT MEETS SPEC:
  // The first card receives ID 1 and is inserted into the requested column.
  // Loop Coverage: destination card sequence has 0 iterations before insertion.
  @Test
  public void testCreateFirstCard() {
    KanbanBoard board = new KanbanBoardImpl();
    board.addColumn("Todo");

    Card card = board.createCard(
        "Todo", "First", "Description", new Priority(PriorityType.HIGH));

    assertEquals(1, card.getId());
    assertEquals("First", card.getTitle());
    assertEquals("Description", card.getDescription());
    assertEquals(List.of(card),
        board.getColumns().get(0).getCards());
  }

  // TEST XIII.2: testCreateUniqueIdsAndSort
  // HOW IT MEETS SPEC:
  // Fresh IDs are positive and unique. The resulting column is priority-sorted
  // and uses ascending ID for equal priorities.
  // Loop Coverage: insertion examines 1 and then more than 1 existing card.
  @Test
  public void testCreateUniqueIdsAndSort() {
    KanbanBoard board = new KanbanBoardImpl();
    board.addColumn("Todo");

    Card low = board.createCard(
        "Todo", "Low", "L", new Priority(PriorityType.LOW));
    Card highOne = board.createCard(
        "Todo", "High one", "H1", new Priority(PriorityType.HIGH));
    Card highTwo = board.createCard(
        "Todo", "High two", "H2", new Priority(PriorityType.HIGH));

    assertEquals(1, low.getId());
    assertEquals(2, highOne.getId());
    assertEquals(3, highTwo.getId());
    assertNotEquals(low.getId(), highOne.getId());
    assertEquals(List.of(highOne, highTwo, low),
        board.getColumns().get(0).getCards());
  }

  // TEST XIII.3: testCreateCardInOneOfManyColumns
  // HOW IT MEETS SPEC:
  // A card is inserted only into the named destination.
  // Loop Coverage: destination search executes more than 1 iteration.
  @Test
  public void testCreateCardInOneOfManyColumns() {
    KanbanBoard board = new KanbanBoardImpl();
    board.addColumn("Todo");
    board.addColumn("Doing");
    board.addColumn("Done");

    board.createCard(
        "Doing", "Task", "Description", new Priority(PriorityType.MEDIUM));

    assertEquals(List.of(),
        board.getColumns().get(0).getCards());
    assertEquals(1,
        board.getColumns().get(1).getCards().size());
    assertEquals(List.of(),
        board.getColumns().get(2).getCards());
  }

  // TEST XIII.4: testCreateCardMissingColumn
  // HOW IT MEETS SPEC:
  // A missing destination column is a NoSuchElementException partition.
  @Test
  public void testCreateCardMissingColumn() {
    KanbanBoard board = new KanbanBoardImpl();
    board.addColumn("Todo");

    assertThrows(NoSuchElementException.class,
        () -> board.createCard(
            "Missing", "Task", "", new Priority(PriorityType.HIGH)));
  }


  // SECTION XIV: KanbanBoard.editCard
  //
  // Branch Coverage requires card found and card missing. It also requires
  // cards found in the first and later columns.
  //
  // Loop Coverage:
  //   - 0 iterations: impossible for a found card to reach no column search,
  //     but a missing-card search with no columns has 0 iterations
  //   - 1 iteration: card is in the first column
  //   - >1 iterations: card is in a later column

  // TEST XIV.1: testEditCard
  // HOW IT MEETS SPEC:
  // Editing updates title and description while preserving ID, priority, and
  // placement.
  // Loop Coverage: the column-search loop executes exactly 2 iterations.
  @Test
  public void testEditCard() {
    KanbanBoard board = new KanbanBoardImpl();
    board.addColumn("Todo");
    board.addColumn("Doing");
    Card original = board.createCard(
        "Doing", "Old", "Before", new Priority(PriorityType.MEDIUM));

    board.editCard(original.getId(), "New", "After");

    assertEquals(List.of(),
        board.getColumns().get(0).getCards());
    Card edited = board.getColumns().get(1).getCards().get(0);
    assertEquals(original.getId(), edited.getId());
    assertEquals("New", edited.getTitle());
    assertEquals("After", edited.getDescription());
    assertEquals(new Priority(PriorityType.MEDIUM), edited.getPriority());
  }

  // TEST XIV.2: testEditCardInFirstColumn
  // HOW IT MEETS SPEC:
  // Editing a card in the first column updates its text while preserving
  // ID, priority, and column placement.
  // Loop Coverage: editCard's column-search loop executes exactly 1 time.
  @Test
  public void testEditCardInFirstColumn() {
    KanbanBoard board = new KanbanBoardImpl();
    board.addColumn("Todo");
    board.addColumn("Doing");
    Card original = board.createCard(
        "Todo", "Old", "Before",
        new Priority(PriorityType.MEDIUM));

    board.editCard(original.getId(), "New", "After");

    Card edited = board.getColumns().get(0).getCards().get(0);
    assertEquals(original.getId(), edited.getId());
    assertEquals("New", edited.getTitle());
    assertEquals("After", edited.getDescription());
    assertEquals(new Priority(PriorityType.MEDIUM),
        edited.getPriority());
    assertEquals(List.of(), board.getColumns().get(1).getCards());
  }

  // TEST XIV.3: testEditMissingCard
  // HOW IT MEETS SPEC:
  // A missing card is a NoSuchElementException partition.
  // Loop Coverage: the column-search loop executes 0 times on a board
  // with no columns.
  @Test
  public void testEditMissingCard() {
    KanbanBoard board = new KanbanBoardImpl();

    assertThrows(NoSuchElementException.class,
        () -> board.editCard(999, "New", "Description"));
  }


  // SECTION XV: KanbanBoard.moveCard
  //
  // Branch Coverage requires moving between columns, moving to the same
  // column, missing card, and missing destination. The same-column partition
  // must leave the board state unchanged.
  //
  // Loop Coverage:
  //   - 0 iterations: empty board
  //   - 1 iteration: source is the first column
  //   - >1 iterations: source is a later column

  // TEST XV.1: testMoveCardBetweenColumns
  // HOW IT MEETS SPEC:
  // Move removes the card from the source and inserts it into the destination.
  // Loop Coverage: source search iterates exactly 1 time.
  @Test
  public void testMoveCardBetweenColumns() {
    KanbanBoard board = new KanbanBoardImpl();
    board.addColumn("Todo");
    board.addColumn("Doing");
    board.addColumn("Done");
    Card card = board.createCard(
        "Todo", "Task", "Description", new Priority(PriorityType.HIGH));

    board.moveCard(card.getId(), "Done");

    assertEquals(List.of(),
        board.getColumns().get(0).getCards());
    assertEquals(List.of(card),
        board.getColumns().get(2).getCards());
  }

  // TEST XV.2: testMoveCardToSameColumn
  // HOW IT MEETS SPEC:
  // Moving a card to the column containing it has no effect.
  @Test
  public void testMoveCardToSameColumn() {
    KanbanBoard board = new KanbanBoardImpl();
    board.addColumn("Doing");
    Card card = board.createCard(
        "Doing", "Task", "", new Priority(PriorityType.MEDIUM));

    board.moveCard(card.getId(), "Doing");

    assertEquals(List.of(card),
        board.getColumns().get(0).getCards());
  }

  // TEST XV.3: testMoveCardMaintainsPrioritySort
  // HOW IT MEETS SPEC:
  // A moved card is inserted in the destination's priority-sorted position.
  @Test
  public void testMoveCardMaintainsPrioritySort() {
    KanbanBoard board = new KanbanBoardImpl();
    board.addColumn("Todo");
    board.addColumn("Done");
    Card low = board.createCard(
        "Done", "Low", "", new Priority(PriorityType.LOW));
    Card medium = board.createCard(
        "Todo", "Medium", "", new Priority(PriorityType.MEDIUM));
    Card high = board.createCard(
        "Todo", "High", "", new Priority(PriorityType.HIGH));

    board.moveCard(medium.getId(), "Done");
    board.moveCard(high.getId(), "Done");

    assertEquals(List.of(high, medium, low),
        board.getColumns().get(1).getCards());
  }

  // TEST XV.4: testMoveMissingCard
  // HOW IT MEETS SPEC:
  // A missing card is a NoSuchElementException partition.
  @Test
  public void testMoveMissingCard() {
    KanbanBoard board = new KanbanBoardImpl();
    board.addColumn("Todo");

    assertThrows(NoSuchElementException.class,
        () -> board.moveCard(999, "Todo"));
  }

  // TEST XV.5: testMoveToMissingColumn
  // HOW IT MEETS SPEC:
  // A missing destination is a NoSuchElementException partition.
  @Test
  public void testMoveToMissingColumn() {
    KanbanBoard board = new KanbanBoardImpl();
    board.addColumn("Todo");
    Card card = board.createCard(
        "Todo", "Task", "", new Priority(PriorityType.HIGH));

    assertThrows(NoSuchElementException.class,
        () -> board.moveCard(card.getId(), "Missing"));
  }

  // TEST XV.6: testMoveCardInLaterColumn
  // HOW IT MEETS SPEC:
  // A card in a later source column moves to the destination column.
  // Loop Coverage: source search executes more than 1 iteration.
  @Test
  public void testMoveCardInLaterColumn() {
    KanbanBoard board = new KanbanBoardImpl();
    board.addColumn("Todo");
    board.addColumn("Doing");
    board.addColumn("Done");
    Card card = board.createCard(
        "Doing", "Task", "", new Priority(PriorityType.HIGH));

    board.moveCard(card.getId(), "Done");

    assertEquals(List.of(), board.getColumns().get(1).getCards());
    assertEquals(List.of(card), board.getColumns().get(2).getCards());
  }


  // SECTION XVI: KanbanBoard.deleteCard
  //
  // Branch Coverage requires deleting a present card and a missing card.
  // Loop Coverage:
  //   - 0 iterations: board has no columns
  //   - 1 iteration: card is in the first column
  //   - >1 iterations: card is in a later column

  // TEST XVI.1: testDeleteCard
  // HOW IT MEETS SPEC:
  // Delete removes the card from whichever column contains it.
  // Loop Coverage: later-column deletion scans more than 1 column.
  @Test
  public void testDeleteCard() {
    KanbanBoard board = new KanbanBoardImpl();
    board.addColumn("Todo");
    board.addColumn("Done");
    Card card = board.createCard(
        "Done", "Delete", "", new Priority(PriorityType.LOW));

    board.deleteCard(card.getId());

    assertEquals(List.of(), board.getColumns().get(0).getCards());
    assertEquals(List.of(), board.getColumns().get(1).getCards());
  }

  // TEST XVI.2: testDeleteMissingCard
  // HOW IT MEETS SPEC:
  // A missing card is a NoSuchElementException partition.
  @Test
  public void testDeleteMissingCard() {
    KanbanBoard board = new KanbanBoardImpl();
    board.addColumn("Todo");

    assertThrows(NoSuchElementException.class,
        () -> board.deleteCard(999));
  }

  // TEST XVI.3: testDeleteCardFromEmptyBoard
  // HOW IT MEETS SPEC:
  // Deleting a card from a board with no columns throws
  // NoSuchElementException.
  // Loop Coverage: deleteCard column loop executes 0 times.
  @Test
  public void testDeleteCardFromEmptyBoard() {
    KanbanBoard board = new KanbanBoardImpl();

    assertThrows(NoSuchElementException.class,
        () -> board.deleteCard(1));
  }

  // TEST XVI.4: testDeleteCardFromFirstColumn
  // HOW IT MEETS SPEC:
  // Deleting a card from the first column removes it completely.
  // Loop Coverage: deleteCard column loop executes exactly 1 time.
  @Test
  public void testDeleteCardFromFirstColumn() {
    KanbanBoard board = new KanbanBoardImpl();
    board.addColumn("Todo");
    board.addColumn("Done");
    Card card = board.createCard(
        "Todo", "Delete", "", new Priority(PriorityType.HIGH));

    board.deleteCard(card.getId());

    assertEquals(List.of(), board.getColumns().get(0).getCards());
    assertEquals(List.of(), board.getColumns().get(1).getCards());
  }


  // SECTION XVII: KanbanBoard.getColumns observer and copy
  //
  // getColumns is unmodifiable and copy is independent of the original.
  // Loop Coverage:
  //   - 0 iterations: empty board
  //   - 1 iteration: one column
  //   - >1 iterations: multiple columns

  // TEST XVII.1: testGetColumnsIsUnmodifiable
  // HOW IT MEETS SPEC:
  // The returned list cannot be changed. An attempted clear leaves the board
  // with the original column.
  @Test
  public void testGetColumnsIsUnmodifiable() {
    KanbanBoard board = new KanbanBoardImpl();
    board.addColumn("Todo");

    List<PriorityColumn> returned = board.getColumns();
    assertThrows(UnsupportedOperationException.class,
        () -> returned.clear());
    assertEquals(List.of("Todo"),
        board.getColumns().stream()
            .map(PriorityColumn::getName).toList());
  }

  // TEST XVII.2: testCopyIsIndependent
  // HOW IT MEETS SPEC:
  // copy creates independent columns and cards. Mutating the original after
  // copying does not mutate the copy.
  // Loop Coverage: copy iterates over 2 columns; the card loop executes
  // exactly 1 time in one column and 0 times in the other.
  @Test
  public void testCopyIsIndependent() {
    KanbanBoard board = new KanbanBoardImpl();
    board.addColumn("Todo");
    board.addColumn("Done");
    Card card = board.createCard(
        "Todo", "Original", "", new Priority(PriorityType.MEDIUM));

    KanbanBoard copy = board.copy();
    board.editCard(card.getId(), "Changed", "New");
    board.deleteCard(card.getId());
    board.addColumn("Later");

    assertEquals(List.of("Todo", "Done"),
        copy.getColumns().stream()
            .map(PriorityColumn::getName).toList());
    assertEquals("Original",
        copy.getColumns().get(0).getCards().get(0).getTitle());
  }

  // TEST XVII.3: testCopyMultipleCardsInOneColumn
  // HOW IT MEETS SPEC:
  // copy independently copies every card in every column.
  // Loop Coverage: outer copy loop executes more than 1 time; one inner
  // card loop executes more than 1 time and one executes 0 times.
  @Test
  public void testCopyMultipleCardsInOneColumn() {
    KanbanBoard board = new KanbanBoardImpl();
    board.addColumn("Todo");
    board.addColumn("Done");
    board.createCard(
        "Todo", "One", "", new Priority(PriorityType.HIGH));
    board.createCard(
        "Todo", "Two", "", new Priority(PriorityType.LOW));

    KanbanBoard copy = board.copy();

    assertEquals(2, copy.getColumns().get(0).getCards().size());
    assertEquals(List.of(),
        copy.getColumns().get(1).getCards());
  }

  // TEST XVII.4: testCopyEmptyBoard
  // HOW IT MEETS SPEC:
  // copy of an empty board returns an independent empty board.
  // Loop Coverage: copy's board-column loop executes 0 times.
  @Test
  public void testCopyEmptyBoard() {
    KanbanBoard board = new KanbanBoardImpl();

    KanbanBoard copy = board.copy();

    assertEquals(List.of(), copy.getColumns());
  }

  // TEST XVII.5: testCopyOneColumn
  // HOW IT MEETS SPEC:
  // copy returns an independent board with the same one-column structure.
  // Loop Coverage: copy's board-column loop executes exactly 1 time.
  @Test
  public void testCopyOneColumn() {
    KanbanBoard board = new KanbanBoardImpl();
    board.addColumn("Todo");

    KanbanBoard copy = board.copy();

    assertEquals(List.of("Todo"),
        copy.getColumns().stream()
            .map(PriorityColumn::getName).toList());
  }


  // SECTION XVIII: BoardHistory Constructor
  //
  // Branch Coverage requires no undo and no redo in the initial state.
  // Loop Coverage: empty undo/redo stacks contain 0 entries.

  // TEST XVIII.1: testHistoryInitialState
  // HOW IT MEETS SPEC:
  // History starts with the copied initial board and neither undo nor redo.
  @Test
  public void testHistoryInitialState() {
    KanbanBoard initial = new KanbanBoardImpl();
    initial.addColumn("Todo");
    BoardHistory history = new BoardHistoryImpl(initial);

    assertFalse(history.canUndo());
    assertFalse(history.canRedo());
    assertThrows(NoSuchElementException.class, history::undo);
    assertThrows(NoSuchElementException.class, history::redo);
    assertEquals(List.of("Todo"),
        history.getCurrentState().getColumns().stream()
            .map(PriorityColumn::getName).toList());
  }

  // TEST XVIII.2: testInitialSnapshotIsDefensive
  // HOW IT MEETS SPEC:
  // The history constructor snapshots the initial board. Mutating the original
  // board later does not mutate history.
  @Test
  public void testInitialSnapshotIsDefensive() {
    KanbanBoard initial = new KanbanBoardImpl();
    initial.addColumn("Todo");
    BoardHistory history = new BoardHistoryImpl(initial);

    initial.addColumn("Later");

    assertEquals(List.of("Todo"),
        history.getCurrentState().getColumns().stream()
            .map(PriorityColumn::getName).toList());
  }

  // TEST XVIII.3: testHistoryInitialEmptyState
  // HOW IT MEETS SPEC:
  // BoardHistory may initialize from an empty board while preserving it
  // as a defensive snapshot.
  // Loop Coverage: initial current-board copy executes 0 column iterations;
  // undoStack and redoStack loops execute 0 iterations.
  @Test
  public void testHistoryInitialEmptyState() {
    KanbanBoard initial = new KanbanBoardImpl();
    BoardHistory history = new BoardHistoryImpl(initial);

    assertFalse(history.canUndo());
    assertFalse(history.canRedo());
    assertEquals(List.of(), history.getCurrentState().getColumns());
  }


  // SECTION XIX: BoardHistory.recordState
  //
  // Branch Coverage requires recording the first state and recording after undo.
  // Recording after undo must clear redo history.
  //
  // Loop Coverage:
  //   - 0 entries: first recorded state
  //   - 1 entry: one undo entry
  //   - >1 entries: repeated recording

  // TEST XIX.1: testRecordOneState
  // HOW IT MEETS SPEC:
  // recordState pushes the previous state to undo and makes newState current.
  // Loop Coverage: undo stack changes from 0 to 1 entry.
  @Test
  public void testRecordOneState() {
    KanbanBoard s0 = new KanbanBoardImpl();
    s0.addColumn("Todo");
    BoardHistory history = new BoardHistoryImpl(s0);

    KanbanBoard s1 = s0.copy();
    s1.addColumn("Done");
    history.recordState(s1);

    assertTrue(history.canUndo());
    assertFalse(history.canRedo());
    assertEquals(List.of("Todo", "Done"),
        history.getCurrentState().getColumns().stream()
            .map(PriorityColumn::getName).toList());
  }

  // TEST XIX.2: testRecordStateAfterUndoClearsRedo
  // HOW IT MEETS SPEC:
  // Recording a new state after undo starts a new branch and clears redo history.
  @Test
  public void testRecordStateAfterUndoClearsRedo() {
    KanbanBoard s0 = new KanbanBoardImpl();
    BoardHistory history = new BoardHistoryImpl(s0);
    KanbanBoard s1 = s0.copy();
    s1.addColumn("Todo");
    history.recordState(s1);

    history.undo();
    assertTrue(history.canRedo());

    KanbanBoard s2 = s0.copy();
    s2.addColumn("Alternative");
    history.recordState(s2);

    assertFalse(history.canRedo());
    assertEquals(List.of("Alternative"),
        history.getCurrentState().getColumns().stream()
            .map(PriorityColumn::getName).toList());
  }

  // TEST XIX.3: testRecordStateDefensiveCopy
  // HOW IT MEETS SPEC:
  // recordState stores a snapshot, so later changes to newState do not alter
  // history.
  @Test
  public void testRecordStateDefensiveCopy() {
    KanbanBoard initial = new KanbanBoardImpl();
    initial.addColumn("Todo");
    BoardHistory history = new BoardHistoryImpl(initial);
    KanbanBoard next = initial.copy();
    next.addColumn("Done");

    history.recordState(next);
    next.addColumn("Mutated Later");

    assertEquals(List.of("Todo", "Done"),
        history.getCurrentState().getColumns().stream()
            .map(PriorityColumn::getName).toList());
  }


  // SECTION XX: BoardHistory.getCurrentState observer
  //
  // Branch Coverage: a current snapshot is always available.
  // getCurrentState returns a defensive copy.
  //
  // Loop Coverage: copying a board can iterate 0, 1, or >1 times.

  // TEST XX.1: testGetCurrentStateDefensiveCopy
  // HOW IT MEETS SPEC:
  // Mutating a returned current state does not mutate history.
  @Test
  public void testGetCurrentStateDefensiveCopy() {
    KanbanBoard initial = new KanbanBoardImpl();
    initial.addColumn("Todo");
    BoardHistory history = new BoardHistoryImpl(initial);

    KanbanBoard returned = history.getCurrentState();
    returned.addColumn("Mutated");

    assertEquals(List.of("Todo"),
        history.getCurrentState().getColumns().stream()
            .map(PriorityColumn::getName).toList());
  }


  // SECTION XXI: BoardHistory.canUndo and canRedo observers
  //
  // Branch Coverage requires both true and false outcomes for canUndo and
  // canRedo.
  // Loop Coverage: stack lengths of 0, 1, and >1 are exercised.

  // TEST XXI.1: testCanUndoPartitions
  // HOW IT MEETS SPEC:
  // canUndo is false initially, true after recording a state, and false again
  // after undo restores the initial state.
  @Test
  public void testCanUndoPartitions() {
    KanbanBoard s0 = new KanbanBoardImpl();
    BoardHistory history = new BoardHistoryImpl(s0);
    assertFalse(history.canUndo());

    KanbanBoard s1 = s0.copy();
    s1.addColumn("Todo");
    history.recordState(s1);
    assertTrue(history.canUndo());

    history.undo();
    assertFalse(history.canUndo());
  }

  // TEST XXI.2: testCanRedoPartitions
  // HOW IT MEETS SPEC:
  // canRedo is false initially, true after undo, and false after recording a
  // new state clears the redo history.
  @Test
  public void testCanRedoPartitions() {
    KanbanBoard s0 = new KanbanBoardImpl();
    BoardHistory history = new BoardHistoryImpl(s0);
    assertFalse(history.canRedo());

    KanbanBoard s1 = s0.copy();
    s1.addColumn("Todo");
    history.recordState(s1);
    history.undo();
    assertTrue(history.canRedo());

    KanbanBoard s2 = s0.copy();
    s2.addColumn("Alternative");
    history.recordState(s2);
    assertFalse(history.canRedo());
  }


  // SECTION XXII: BoardHistory.undo
  //
  // Branch Coverage requires no undo and 1 or multiple available undo states.
  // Loop Coverage:
  //   - 0: no undo entry
  //   - 1: one undo entry
  //   - >1: multiple undo entries

    // TEST XXII.0: testUndoUnavailable
    // HOW IT MEETS SPEC:
    // When no undo state exists, undo throws NoSuchElementException.
    // This covers the true branch of !canUndo().

    @Test
    public void testUndoUnavailable() {

        KanbanBoard initial = new KanbanBoardImpl();

        BoardHistory history = new BoardHistoryImpl(initial);

        assertFalse(history.canUndo());

        assertThrows(NoSuchElementException.class,
            history::undo);
    }

  // TEST XXII.1: testUndoOneEntry
  // HOW IT MEETS SPEC:
  // undo restores the previous state and makes the reverted state available
  // for redo.
  @Test
  public void testUndoOneEntry() {
    KanbanBoard s0 = new KanbanBoardImpl();
    s0.addColumn("Todo");
    BoardHistory history = new BoardHistoryImpl(s0);
    KanbanBoard s1 = s0.copy();
    s1.addColumn("Done");
    history.recordState(s1);

    assertEquals(List.of("Todo"),
        history.undo().getColumns().stream()
            .map(PriorityColumn::getName).toList());
    assertTrue(history.canRedo());
  }

  // TEST XXII.2: testUndoMultipleEntries
  // HOW IT MEETS SPEC:
  // Multiple undo operations restore states in reverse recording order.
  // Loop Coverage: undo stack contains >1 entries.
  @Test
  public void testUndoMultipleEntries() {
    KanbanBoard s0 = new KanbanBoardImpl();
    BoardHistory history = new BoardHistoryImpl(s0);
    KanbanBoard s1 = s0.copy();
    s1.addColumn("Todo");
    history.recordState(s1);
    KanbanBoard s2 = s1.copy();
    s2.addColumn("Done");
    history.recordState(s2);

    assertEquals(List.of("Todo"),
        history.undo().getColumns().stream()
            .map(PriorityColumn::getName).toList());
    assertEquals(List.of(),
        history.undo().getColumns());
  }

  // TEST XXII.3: testUndoDefensiveReturnedState
  // HOW IT MEETS SPEC:
  // undo returns a defensive copy. Mutating the returned state does not alter
  // history.
  @Test
  public void testUndoDefensiveReturnedState() {
    KanbanBoard s0 = new KanbanBoardImpl();
    s0.addColumn("Todo");
    BoardHistory history = new BoardHistoryImpl(s0);
    KanbanBoard s1 = s0.copy();
    s1.addColumn("Done");
    history.recordState(s1);

    KanbanBoard returned = history.undo();
    returned.addColumn("Mutated");

    assertEquals(List.of("Todo"),
        history.getCurrentState().getColumns().stream()
            .map(PriorityColumn::getName).toList());
  }


  // SECTION XXIII: BoardHistory.redo
  //
  // Branch Coverage requires no redo and 1 or multiple available redo states.
  // Loop Coverage:
  //   - 0: no redo entry
  //   - 1: one redo entry
  //   - >1: multiple redo entries

    // TEST XXIII.0: testRedoUnavailable
    // HOW IT MEETS SPEC:
    // When no redo state is available, redo throws
    // NoSuchElementException. This covers the true branch of
    // !canRedo().

    @Test
    public void testRedoUnavailable() {

        KanbanBoard initial = new KanbanBoardImpl();

        BoardHistory history = new BoardHistoryImpl(initial);

        assertFalse(history.canRedo());

        assertThrows(NoSuchElementException.class,
            history::redo);
    }

  // TEST XXIII.1: testRedoOneEntry
  // HOW IT MEETS SPEC:
  // redo reapplies the most recently undone state and moves it back to undo.
  @Test
  public void testRedoOneEntry() {
    KanbanBoard s0 = new KanbanBoardImpl();
    s0.addColumn("Todo");
    BoardHistory history = new BoardHistoryImpl(s0);
    KanbanBoard s1 = s0.copy();
    s1.addColumn("Done");
    history.recordState(s1);

    history.undo();
    assertEquals(List.of("Todo", "Done"),
        history.redo().getColumns().stream()
            .map(PriorityColumn::getName).toList());
  }

  // TEST XXIII.2: testRedoMultipleEntries
  // HOW IT MEETS SPEC:
  // Repeated redo operations reapply states in forward recording order.
  // Loop Coverage: redo stack contains >1 entries.
  @Test
  public void testRedoMultipleEntries() {
    KanbanBoard s0 = new KanbanBoardImpl();
    BoardHistory history = new BoardHistoryImpl(s0);
    KanbanBoard s1 = s0.copy();
    s1.addColumn("Todo");
    history.recordState(s1);
    KanbanBoard s2 = s1.copy();
    s2.addColumn("Done");
    history.recordState(s2);

    history.undo();
    history.undo();
    assertEquals(List.of("Todo"),
        history.redo().getColumns().stream()
            .map(PriorityColumn::getName).toList());
    assertEquals(List.of("Todo", "Done"),
        history.redo().getColumns().stream()
            .map(PriorityColumn::getName).toList());
  }

  // TEST XXIII.3: testRedoDefensiveReturnedState
  // HOW IT MEETS SPEC:
  // redo returns a defensive copy.
  @Test
  public void testRedoDefensiveReturnedState() {
    KanbanBoard s0 = new KanbanBoardImpl();
    s0.addColumn("Todo");
    BoardHistory history = new BoardHistoryImpl(s0);
    KanbanBoard s1 = s0.copy();
    s1.addColumn("Done");
    history.recordState(s1);
    history.undo();

    KanbanBoard returned = history.redo();
    returned.addColumn("Mutated");

    assertEquals(List.of("Todo", "Done"),
        history.getCurrentState().getColumns().stream()
            .map(PriorityColumn::getName).toList());
  }


  // SECTION XXIV: Large slow-check state transitions
  //
  // slow_checks is used for large boards and long undo/redo chains.
  // These tests exercise more-than-one loop partitions and repeated history
  // transitions.

  // TEST XXIV.1: testLargeBoardAndLongHistory
  // HOW IT MEETS SPEC:
  // Repeated creation, movement, editing, and history operations preserve
  // observable board and history behavior at a larger scale.
  @Test
  public void testLargeBoardAndLongHistory() {
    if (!slow_checks) {
      return;
    }

    KanbanBoard board = new KanbanBoardImpl();
    board.addColumn("Todo");
    board.addColumn("Doing");
    board.addColumn("Done");
    BoardHistory history = new BoardHistoryImpl(board);

    for (int i = 0; i < 30; i++) {
      PriorityType type = i % 3 == 0
          ? PriorityType.HIGH
          : (i % 3 == 1 ? PriorityType.MEDIUM : PriorityType.LOW);
      Card card = board.createCard(
          "Todo", "Task " + i, "Description", new Priority(type));
      if (i % 2 == 0) {
        board.moveCard(card.getId(), "Doing");
      }
      history.recordState(board);
    }

    for (int i = 0; i < 30; i++) {
      assertTrue(history.canUndo());
      history.undo();
    }
    assertFalse(history.canUndo());

    for (int i = 0; i < 30; i++) {
      assertTrue(history.canRedo());
      history.redo();
    }
    assertFalse(history.canRedo());
  }
}
