const boardEl = document.getElementById('board');
const messageEl = document.getElementById('message');
const addColumnBtn = document.getElementById('add-column-btn');
const undoBtn = document.getElementById('undo-btn');
const redoBtn = document.getElementById('redo-btn');
let draggedCardId = null;
let activeAddCardForm = null;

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
    activeAddCardForm = null;
    const isEmpty = data.columns.length === 0;
    boardEl.classList.toggle('board-empty', isEmpty);
    addColumnBtn.textContent = isEmpty ? '+ Add a column' : '+ Add another column';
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
                cardsEl.appendChild(makeCard(card));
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

    if (isEmpty) {
        const emptyBoard = document.createElement('p');
        emptyBoard.className = 'empty-board';
        emptyBoard.textContent = 'Your board is empty. Add a column to get started.';
        boardEl.appendChild(emptyBoard);
    }

    boardEl.appendChild(addColumnBtn);
}

function makeCard(card) {
    const cardEl = document.createElement('article');
    cardEl.className = 'task-card';
    cardEl.draggable = true;
    let dragPreview = null;
    cardEl.addEventListener('dragstart', (event) => {
        draggedCardId = card.id;
        event.dataTransfer.setData('text/plain', String(card.id));
        event.dataTransfer.effectAllowed = 'move';
        const bounds = cardEl.getBoundingClientRect();
        dragPreview = cardEl.cloneNode(true);
        dragPreview.classList.add('drag-preview');
        dragPreview.style.position = 'fixed';
        dragPreview.style.left = '-10000px';
        dragPreview.style.top = '0';
        dragPreview.style.width = `${bounds.width}px`;
        document.body.appendChild(dragPreview);
        event.dataTransfer.setDragImage(
            dragPreview,
            event.clientX - bounds.left,
            event.clientY - bounds.top
        );
        cardEl.classList.add('dragging-card');
    });
    cardEl.addEventListener('dragend', () => {
        draggedCardId = null;
        cardEl.classList.remove('dragging-card');
        if (dragPreview) {
            dragPreview.remove();
            dragPreview = null;
        }
        document.querySelectorAll('.column-drop-target').forEach((columnEl) => {
            columnEl.classList.remove('column-drop-target');
        });
    });

    const title = document.createElement('h3');
    title.className = 'card-title';
    title.textContent = card.title;
    const description = document.createElement('p');
    description.className = 'card-description';
    description.textContent = card.description || 'No description';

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
    const cardFooter = document.createElement('div');
    cardFooter.className = 'card-footer';
    cardFooter.append(priority, cardActions);
    cardEl.append(title, description, cardFooter);
    return cardEl;
}

function showCardForm(columnEl, columnName) {
    closeActiveAddCardForm();

    const addCardBtn = columnEl.querySelector('.add-card-button');
    addCardBtn.disabled = true;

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
        makeButton('Add Card', 'button button-primary', null, 'submit'),
        makeButton('Cancel', 'button button-secondary', closeActiveAddCardForm)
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
    activeAddCardForm = {form, addCardBtn};
    form.querySelector('input[name="title"]').focus();
}

function closeActiveAddCardForm() {
    if (!activeAddCardForm) {
        return;
    }

    activeAddCardForm.form.remove();
    activeAddCardForm.addCardBtn.disabled = false;
    activeAddCardForm = null;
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

document.addEventListener('keydown', (event) => {
    if (event.ctrlKey && event.key.toLowerCase() === 'z') {
        event.preventDefault();
        if (event.shiftKey) {
            postFields('/api/redo', {});
        } else {
            postFields('/api/undo', {});
        }
    }
});

loadBoard();
