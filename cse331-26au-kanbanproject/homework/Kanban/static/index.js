// Find the parts of the page that this file changes.
const messageEl = document.getElementById('message');

const counterPage = document.getElementById('counter-page');
const settingsPage = document.getElementById('settings-page');
const valuePage = document.getElementById('value-page');

const settingsBtn = document.getElementById('settings-btn');
const settingsBackBtn = document.getElementById('settings-back-btn');
const valueBackBtn = document.getElementById('value-back-btn');

const countEl = document.getElementById('count');
const stepEl = document.getElementById('step');
const incrementBtn = document.getElementById('increment-btn');
const decrementBtn = document.getElementById('decrement-btn');
const seenNumbersEl = document.getElementById('seen-numbers');

const stepInput = document.getElementById('step-input');
const settingsSaveBtn = document.getElementById('settings-save-btn');

const valueNumberEl = document.getElementById('value-number');
const valueTimesEl = document.getElementById('value-times');
const gotoBtn = document.getElementById('goto-btn');

// The value the value page is showing, which its button sends to the server.
let shownValue = null;

function showMessage(message) {
    messageEl.textContent = message || '';
}

// The app has three pages, and exactly one is visible at a time. The hidden
// property is what makes an element appear or disappear.
function showOnly(page) {
    counterPage.hidden = page !== counterPage;
    settingsPage.hidden = page !== settingsPage;
    valuePage.hidden = page !== valuePage;
}

// A button made by code, for something that is only known once the server has
// answered. The function runs when it is clicked.
function makeButton(text, onClick) {
    const buttonEl = document.createElement('button');
    buttonEl.textContent = text;
    buttonEl.addEventListener('click', onClick);
    return buttonEl;
}

// Asks the server for data. If that fails, shows why and returns null.
async function getJson(path) {
    let response;
    let data;
    try {
        response = await fetch(path);
        data = await response.json();
    } catch (err) {
        showMessage('Could not reach server: ' + err);
        return null;
    }

    if (!response.ok || data.status !== 'SUCCESS') {
        showMessage(data.message || 'Request failed.');
        return null;
    }
    return data;
}

// Sends the fields to path. If that fails, shows why and returns null.
// A request that has nothing to send, such as Increment, passes {} for the fields.
async function postFields(path, fields) {
    let response;
    let data;
    try {
        response = await fetch(path, {
            method: 'POST',
            body: new URLSearchParams(fields),
        });
        data = await response.json();
    } catch (err) {
        showMessage('Could not reach server: ' + err);
        return null;
    }

    if (!response.ok || data.status !== 'SUCCESS') {
        showMessage(data.message || 'Request failed.');
        return null;
    }
    return data;
}

// ---- The counter page ----

// Draws the counter. Each value seen is a button that opens the page about that
// value.
function renderState(data) {
    countEl.textContent = data.count;
    stepEl.textContent = data.step;

    const listEl = document.createElement('ul');
    for (const number of data.seen_numbers) {
        const itemEl = document.createElement('li');
        itemEl.appendChild(
            makeButton(number, () => handleValueClick(number)));
        listEl.appendChild(itemEl);
    }
    seenNumbersEl.textContent = '';
    seenNumbersEl.appendChild(listEl);
}

async function showCounterPage() {
    const data = await getJson('/api/state');
    if (!data) {
        return;
    }
    renderState(data);
    showOnly(counterPage);
}

// ---- The settings page ----

// The step field starts out showing the step the server has now.
async function showSettingsPage() {
    const data = await getJson('/api/state');
    if (!data) {
        return;
    }
    stepInput.value = data.step;
    showOnly(settingsPage);
}

// ---- The value page ----

// Which value to show is part of the URL, as a query parameter, because a GET
// request has no body. encodeURIComponent makes any text safe to put there.
async function showValuePage(number) {
    const data = await getJson('/api/value?n=' + encodeURIComponent(number));
    if (!data) {
        return;
    }
    valueNumberEl.textContent = data.value;
    valueTimesEl.textContent = data.times_seen;
    shownValue = data.value;
    showOnly(valuePage);
}

// ---- What happens when the user does something ----

function handleSettingsClick() {
    showMessage('');
    showSettingsPage();
}

function handleValueClick(number) {
    showMessage('');
    showValuePage(number);
}

// Both the settings page and the value page have a Back button, and both go back
// to the counter page.
function handleBack() {
    showMessage('');
    showCounterPage();
}

async function handleIncrement() {
    const data = await postFields('/api/inc', {});
    if (data) {
        renderState(data);
        showMessage(data.message);
    }
}

async function handleDecrement() {
    const data = await postFields('/api/dec', {});
    if (data) {
        renderState(data);
        showMessage(data.message);
    }
}

// Sends the step the user typed to the server. If the server rejects it, its
// message says why.
async function handleSettingsSave() {
    const data = await postFields('/api/settings', {step: stepInput.value});
    if (data) {
        renderState(data);
        showMessage(data.message);
    }
}

// Sends the value the page is showing, so the user does not have to type it.
// When it works, the count has changed, so go back to the counter page to show it.
async function handleGotoClick() {
    const data = await postFields('/api/goto', {value: shownValue});
    if (data) {
        await showCounterPage();
        showMessage(data.message);
    }
}

// Connect each button to the function that handles it.
settingsBtn.addEventListener('click', handleSettingsClick);
settingsBackBtn.addEventListener('click', handleBack);
valueBackBtn.addEventListener('click', handleBack);
incrementBtn.addEventListener('click', handleIncrement);
decrementBtn.addEventListener('click', handleDecrement);
settingsSaveBtn.addEventListener('click', handleSettingsSave);
gotoBtn.addEventListener('click', handleGotoClick);

showCounterPage();
