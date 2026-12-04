const boardEl = document.getElementById('board');
const messageEl = document.getElementById('message');
const addColumnBtn = document.getElementById('add-column-btn');
const undoBtn = document.getElementById('undo-btn');
const redoBtn = document.getElementById('redo-btn');
let draggedCardId = null;

function showMessage(message, isError) {
    messageEl.textContent = message || '';
    messageEl.classList.toggle('message-error', Boolean(isError));
}

function makeButton(text, className, onClick, type) {
    const button = document.createElement('button');
    button.type = type || 'button';
    button.className = className;
    button.textContent = text;
    button.addEventListener('click', onClick);
    return button;
}

async function readJsonResponse(response) {
    let data;
    try {
        data = await response.json();
    } catch (error) {
        throw new Error('The server returned an invalid response.');
    }

    if (!response.ok || data.status !== 'SUCCESS') {
        throw new Error(data.message || 'The request failed.');
    }
    return data;
}

async function postFields(path, fields) {
    try {
        const response = await fetch(path, {
            method: 'POST',
            body: new URLSearchParams(fields),
        });
        const data = await readJsonResponse(response);
        const refreshed = await loadBoard();
        if (refreshed) {
            showMessage(data.message);
        }
    } catch (error) {
        showMessage(error.message || 'Could not reach the server.', true);
    }
}

async function loadBoard() {
    try {
        const response = await fetch('/api/board');
        const data = await readJsonResponse(response);
        renderBoard(data);
        return true;
    } catch (error) {
        showMessage(error.message || 'Could not reach the server.', true);
        return false;
    }
}

function renderBoard(data) {
    boardEl.textContent = '';
    undoBtn.disabled = !data.canUndo;
    redoBtn.disabled = !data.canRedo;

    for (const column of data.columns) {
        const columnEl = document.createElement('section');
        columnEl.className = 'board-column';
        columnEl.addEventListener('dragover', (event) => {
            event.preventDefault();
            if (draggedCardId !== null) {
                columnEl.classList.add('column-drop-target');
            }
        });
        columnEl.addEventListener('dragleave', (event) => {
            if (!columnEl.contains(event.relatedTarget)) {
                columnEl.classList.remove('column-drop-target');
            }
        });
        columnEl.addEventListener('drop', (event) => {
            event.preventDefault();
            columnEl.classList.remove('column-drop-target');
            if (draggedCardId !== null) {
                postFields('/api/cards/move', {
                    cardId: draggedCardId,
                    targetColumn: column.name,
                });
            }
        });

        const heading = document.createElement('div');
        heading.className = 'column-heading';
        const title = document.createElement('h2');
        title.textContent = column.name;
        const columnActions = document.createElement('div');
        columnActions.className = 'column-actions';
        columnActions.append(
            makeButton('Rename', 'button button-small button-secondary', () => {
                const newName = window.prompt('New column name:', column.name);
                if (newName !== null && newName.trim()) {
                    postFields('/api/columns/rename', {
                        oldName: column.name,
                        newName: newName.trim(),
                    });
                }
            }),
            makeButton('Delete', 'button button-small button-danger', () => {
                if (window.confirm(`Delete the "${column.name}" column and its cards?`)) {
                    postFields('/api/columns/remove', {name: column.name});
                }
            })
        );
        heading.append(title, columnActions);

        const cardsEl = document.createElement('div');
        cardsEl.className = 'card-list';
        if (column.cards.length === 0) {
            const emptyMessage = document.createElement('p');
            emptyMessage.className = 'empty-column';
            emptyMessage.textContent = 'No cards yet';
            cardsEl.appendChild(emptyMessage);
        } else {
            for (const card of column.cards) {
                cardsEl.appendChild(makeCard(card, column.name, data.columns));
            }
        }

        const addCardBtn = makeButton(
            '+ Add Card',
            'add-card-button',
            () => showCardForm(columnEl, column.name)
        );
        columnEl.append(heading, cardsEl, addCardBtn);
        boardEl.appendChild(columnEl);
    }

    if (data.columns.length === 0) {
        const emptyBoard = document.createElement('p');
        emptyBoard.className = 'empty-board';
        emptyBoard.textContent = 'Your board is empty. Add a column to get started.';
        boardEl.appendChild(emptyBoard);
    }
}

function makeCard(card, currentColumn, columns) {
    const cardEl = document.createElement('article');
    cardEl.className = 'task-card';
    cardEl.draggable = true;
    cardEl.addEventListener('dragstart', (event) => {
        draggedCardId = card.id;
        event.dataTransfer.setData('text/plain', String(card.id));
        event.dataTransfer.effectAllowed = 'move';
    });
    cardEl.addEventListener('dragend', () => {
        draggedCardId = null;
        document.querySelectorAll('.column-drop-target').forEach((columnEl) => {
            columnEl.classList.remove('column-drop-target');
        });
    });

    const cardTop = document.createElement('div');
    cardTop.className = 'card-top';
    const priority = document.createElement('span');
    priority.className = `priority priority-${card.priority.toLowerCase()}`;
    priority.textContent = card.priority;

    const cardActions = document.createElement('div');
    cardActions.className = 'card-actions';
    cardActions.append(
        makeButton('Edit', 'text-button', () => showEditForm(cardEl, card)),
        makeButton('Delete', 'text-button text-button-danger', () => {
            if (window.confirm(`Delete "${card.title}"?`)) {
                postFields('/api/cards/delete', {cardId: card.id});
            }
        })
    );
    cardTop.append(priority, cardActions);

    const title = document.createElement('h3');
    title.className = 'card-title';
    title.textContent = card.title;
    const description = document.createElement('p');
    description.className = 'card-description';
    description.textContent = card.description || 'No description';
    cardEl.append(cardTop, title, description);

    const otherColumns = columns.filter((column) => column.name !== currentColumn);
    if (otherColumns.length > 0) {
        const moveForm = document.createElement('form');
        moveForm.className = 'move-form';
        const columnSelect = document.createElement('select');
        columnSelect.setAttribute('aria-label', `Move ${card.title} to a column`);
        for (const column of otherColumns) {
            const option = document.createElement('option');
            option.value = column.name;
            option.textContent = column.name;
            columnSelect.appendChild(option);
        }
        const moveButton = makeButton('Move', 'button button-small button-secondary', null, 'submit');
        moveForm.append(columnSelect, moveButton);
        moveForm.addEventListener('submit', (event) => {
            event.preventDefault();
            postFields('/api/cards/move', {
                cardId: card.id,
                targetColumn: columnSelect.value,
            });
        });
        cardEl.appendChild(moveForm);
    }
    return cardEl;
}

function showCardForm(columnEl, columnName) {
    const form = document.createElement('form');
    form.className = 'card-form';
    form.innerHTML = `
        <label>Title
            <input name="title" type="text" maxlength="120" required>
        </label>
        <label>Description
            <textarea name="description" rows="3"></textarea>
        </label>
        <label>Priority
            <select name="priority">
                <option value="HIGH">High</option>
                <option value="MEDIUM" selected>Medium</option>
                <option value="LOW">Low</option>
            </select>
        </label>
        <div class="form-actions"></div>
    `;
    const buttons = form.querySelector('.form-actions');
    buttons.append(
        makeButton('Save Card', 'button button-primary', null, 'submit'),
        makeButton('Cancel', 'button button-secondary', () => form.remove())
    );
    form.addEventListener('submit', (event) => {
        event.preventDefault();
        const fields = new FormData(form);
        postFields('/api/cards/add', {
            column: columnName,
            title: fields.get('title').toString().trim(),
            description: fields.get('description').toString(),
            priority: fields.get('priority').toString(),
        });
    });
    columnEl.insertBefore(form, columnEl.querySelector('.add-card-button'));
    form.querySelector('input[name="title"]').focus();
}

function showEditForm(cardEl, card) {
    cardEl.textContent = '';
    const form = document.createElement('form');
    form.className = 'card-form';
    form.innerHTML = `
        <label>Title
            <input name="title" type="text" maxlength="120" required>
        </label>
        <label>Description
            <textarea name="description" rows="3"></textarea>
        </label>
        <div class="form-actions"></div>
    `;
    form.elements.title.value = card.title;
    form.elements.description.value = card.description;
    const buttons = form.querySelector('.form-actions');
    buttons.append(
        makeButton('Save Changes', 'button button-primary', null, 'submit'),
        makeButton('Cancel', 'button button-secondary', loadBoard)
    );
    form.addEventListener('submit', (event) => {
        event.preventDefault();
        postFields('/api/cards/edit', {
            cardId: card.id,
            title: form.elements.title.value.trim(),
            description: form.elements.description.value,
        });
    });
    cardEl.appendChild(form);
    form.elements.title.focus();
}

addColumnBtn.addEventListener('click', () => {
    const name = window.prompt('Column name:');
    if (name !== null && name.trim()) {
        postFields('/api/columns/add', {name: name.trim()});
    }
});
undoBtn.addEventListener('click', () => postFields('/api/undo', {}));
redoBtn.addEventListener('click', () => postFields('/api/redo', {}));

loadBoard();
