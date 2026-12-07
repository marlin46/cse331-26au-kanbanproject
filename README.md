# CSE 331 26au Final Project: Kanban
By Marlin Wong

## Compiling and Running the Kanban

### Requirements

- Java 21 (or whatever version you use)

### Compile

From the project root directory in `cse331-26au-kanbanproject\cse331-26au-kanbanproject\homework\Kanban`:

```bash
javac -cp "lib/*;." kanban/*.java
```

### Running the Project
```
java -cp "lib/*;." kanban.KanbanWebApp
```
Then, open `http://localhost:7070` in a web browser.

You should see this when the empty Kanban Board loads automatically.

### GitHub Repository

The source code is also available at:

https://github.com/marlin46/cse331-26au-kanbanproject

The project may be downloaded by cloning the repository:

```bash
git clone https://github.com/marlin46/cse331-26au-kanbanproject.git
```


## App Walkthrough

### Creating a Column
1. Click __+ Add Column__
2. Enter a new name for the column. It may not be blank.
3. Confirm the prompt.

### Renaming a Column
1. Click the __Rename__ button on the column you want to rename.
2. Enter the new column name. It may not be blank.
3. Confirm the change.

### Deleting a Column
1. Click the __Delete__ button on a column.
2. Confirm the deletion. The column and all of its cards will be removed.

### Creating a Card
1. Click __+ Add Card__ at the bottom of the column.
2. Enter:
  - Title
  - Description
  - Priority (High, Medium, Low)
3. Click __Add Card.__

### Editing a Card
1. Click __Edit__ on a Card.
2. Modify the Title and/or the Description. The Priority remains unchanged.
3. Click __Save Changes.__

### Deleting a Card
1. Click Delete on a Card
2. Confirm the deletion. The card will be removed off the board.

### Moving a Card
1. Click and hold on a card.
2. Drag the card to another column's drop zone.
3. Release the mouse button over the column. The card will be moved and automatically placed according to its priority ordering.

### Undoing an Action
To undo the most recent board change,
- Click the __Undo__ button, or
- Press __Ctrl + Z__

### Redoing an Action
To redo the most recently undone change,
- Click the __Redo__ button, or
- Press __Ctrl + Shift + Z__

### Priority Ordering
Cards within a column are automatically sorted by priority:
1. HIGH
2. MEDIUM
3. LOW

If multiple cards have the same priority, they are ordered by their card ID. Each card created later will always have a higher card ID than the previous card, and the lowest card ID of the multiple cards within a column breaks the tie.

### Error Messages
If an undo/redo cannot be completed, a message will appear at the top of the page explaining the problem and the board will remain unchanged.

## Changes Since the Proposal
The core design remained largely unchanged from the proposal. Cards are still implemented as immutable objects, while PriorityColumn, KanbanBoard, and BoardHistory remain mutable ADTs. A few UX/UI changes occured rather than the core design:

- Card creation is inline within columns. The user must fill out the Title field before moving on. It cannot interact with all other buttons with the interface except for the Card form itself.
- Card editing, column creation, column renaming are performed through modal dialogs.
- Deleting cards/columns requires confirmation through a popup dialog to prevent accidental deletion.
- Keyboard shortcuts were added for Undo/Redo in addition to the buttons:
    - Ctrl + Z for undo
    - Ctrl + Shift + Z for redo
- The final interface uses a Trello-inspired board layout while remaining implemented entirely with HTML, CSS, and vanilla 2005-JavaScript.

## AI Tools Used

AI tools were used during the development of this project.

### GitHub Copilot

GitHub Copilot was used to:

- Suggest implementations for the frontend HTML, CSS, and JavaScript.
- Suggest implementations for the web application backend.
- Generate initial drafts of some JUnit specification tests.
- Suggest refactorings and code organization improvements.

### Microsoft Copilot

Microsoft Copilot was used to:

- Review specification test coverage and identify missing testing partitions.
- Explain Java, JUnit, HTML, CSS, and JavaScript concepts during development.
- Assist with debugging and implementation decisions.
- Help draft portions of the README documentation.

All AI-generated content was reviewed, modified when necessary, tested, and integrated by the author before submission.






