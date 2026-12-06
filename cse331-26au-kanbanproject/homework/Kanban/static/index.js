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

async function postFields(path, fields, formMessageEl = null) {
    try {
        const response = await fetch(path, {
            method: 'POST',
            body: new URLSearchParams(fields),
        });
        const data = await readJsonResponse(response);
        const refreshed = await loadBoard();
        if (refreshed) {
            showMessage(data.message);
            return true;
        }
        if (formMessageEl) {
            formMessageEl.textContent = messageEl.textContent;
            formMessageEl.classList.toggle(
                'message-error',
                messageEl.classList.contains('message-error')
            );
        }
        return false;
    } catch (error) {
        const message = error.message || 'Could not reach the server.';
        showMessage(message, true);
        if (formMessageEl) {
            formMessageEl.textContent = message;
            formMessageEl.classList.add('message-error');
        }
        return false;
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
                showRenameForm(column.name);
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
        makeButton('Edit', 'text-button', () => showEditForm(card)),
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

    boardEl.querySelectorAll('.add-card-button').forEach((button) => {
        button.disabled = true;
    });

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
    activeAddCardForm = {form};
    form.querySelector('input[name="title"]').focus();
}

function closeActiveAddCardForm() {
    if (!activeAddCardForm) {
        return;
    }

    activeAddCardForm.form.remove();
    boardEl.querySelectorAll('.add-card-button').forEach((button) => {
        button.disabled = false;
    });
    activeAddCardForm = null;
}

function validateActiveAddCardForm() {
    if (!activeAddCardForm) {
        return true;
    }

    const titleInput = activeAddCardForm.form.elements.title;
    if (!titleInput.value.trim()) {
        titleInput.value = '';
        titleInput.reportValidity();
        return false;
    }
    return true;
}

function showEditForm(card) {
    showEditDialog(
        'Edit card',
        `
        <label>Title
            <input name="title" type="text" maxlength="120" required>
        </label>
        <label>Description
            <textarea name="description" rows="3"></textarea>
        </label>
        `,
        (form) => {
            form.elements.title.value = card.title;
            form.elements.description.value = card.description;
        },
        async (form, formMessage) => postFields('/api/cards/edit', {
            cardId: card.id,
            title: form.elements.title.value.trim(),
            description: form.elements.description.value,
        }, formMessage)
    );
}

function showRenameForm(columnName) {
    showEditDialog(
        'Rename column',
        `
        <label>Column name
            <input name="name" type="text" required>
        </label>
        `,
        (form) => {
            form.elements.name.value = columnName;
            form.elements.name.addEventListener('input', () => {
                form.elements.name.setCustomValidity('');
            });
        },
        async (form, formMessage) => {
            const newName = form.elements.name.value.trim();
            if (!newName) {
                form.elements.name.setCustomValidity('Column name cannot be blank.');
                form.elements.name.reportValidity();
                return false;
            }
            return postFields('/api/columns/rename', {
                oldName: columnName,
                newName,
            }, formMessage);
        }
    );
}

function showAddColumnForm() {
    showEditDialog(
        'Add column',
        `
        <label>Column name
            <input name="name" type="text" required>
        </label>
        `,
        (form) => {
            form.elements.name.addEventListener('input', () => {
                form.elements.name.setCustomValidity('');
            });
        },
        async (form, formMessage) => {
            const name = form.elements.name.value.trim();
            if (!name) {
                form.elements.name.setCustomValidity('Column name cannot be blank.');
                form.elements.name.reportValidity();
                return false;
            }
            return postFields('/api/columns/add', {name}, formMessage);
        },
        'Add Column'
    );
}

function showEditDialog(
    title,
    fieldsMarkup,
    initializeForm,
    submitForm,
    submitLabel = 'Save Changes'
) {
    const dialog = document.createElement('dialog');
    dialog.className = 'edit-dialog';
    dialog.setAttribute('aria-labelledby', 'edit-dialog-title');

    const heading = document.createElement('h2');
    heading.id = 'edit-dialog-title';
    heading.textContent = title;

    const form = document.createElement('form');
    form.className = 'card-form edit-form';
    form.innerHTML = `
        ${fieldsMarkup}
        <p class="form-message" role="status" aria-live="polite"></p>
        <div class="form-actions"></div>
    `;
    initializeForm(form);

    const formMessage = form.querySelector('.form-message');
    const buttons = form.querySelector('.form-actions');
    buttons.append(
        makeButton(submitLabel, 'button button-primary', null, 'submit'),
        makeButton('Cancel', 'button button-secondary', () => dialog.close())
    );
    form.addEventListener('submit', async (event) => {
        event.preventDefault();
        if (await submitForm(form, formMessage) && dialog.open) {
            dialog.close();
        }
    });

    dialog.append(heading, form);
    dialog.addEventListener('close', () => dialog.remove());
    document.body.appendChild(dialog);
    dialog.showModal();
    form.querySelector('input').focus();
}

addColumnBtn.addEventListener('click', () => {
    showAddColumnForm();
});
undoBtn.addEventListener('click', () => postFields('/api/undo', {}));
redoBtn.addEventListener('click', () => postFields('/api/redo', {}));

document.addEventListener('keydown', (event) => {
    if (document.querySelector('dialog[open]')) {
        return;
    }
    if (event.ctrlKey && event.key.toLowerCase() === 'z') {
        event.preventDefault();
        if (!validateActiveAddCardForm()) {
            return;
        }
        if (event.shiftKey) {
            postFields('/api/redo', {});
        } else {
            postFields('/api/undo', {});
        }
    }
});

function blockInvalidAddCardAction(event) {
    if (
        !activeAddCardForm
        || activeAddCardForm.form.contains(event.target)
        || document.querySelector('dialog[open]')
        || validateActiveAddCardForm()
    ) {
        return;
    }
    event.preventDefault();
    event.stopImmediatePropagation();
}

document.addEventListener('click', blockInvalidAddCardAction, true);
document.addEventListener('dragstart', blockInvalidAddCardAction, true);

loadBoard();
