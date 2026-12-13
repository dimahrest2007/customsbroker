const apiUrl = "/api/customsbroker";
const itemsBody = document.querySelector("#items-body");
const emptyState = document.querySelector("#empty-state");
const formPanel = document.querySelector("#form-panel");
const form = document.querySelector("#item-form");
const formHeading = document.querySelector("#form-heading");
const statusMessage = document.querySelector("#status-message");

let editingItemNumber = null;

function showMessage(message, type) {
    statusMessage.textContent = message;
    statusMessage.className = `status-message ${type}`;
}

async function request(url, options = {}) {
    const response = await fetch(url, options);
    const payload = await response.json();
    if (!response.ok) {
        throw new Error(payload.message || "Не вдалося виконати запит.");
    }
    return payload;
}

function addCell(row, value) {
    const cell = document.createElement("td");
    cell.textContent = value;
    row.append(cell);
}

function renderItems(items) {
    itemsBody.replaceChildren();
    emptyState.hidden = items.length > 0;

    for (const item of items) {
        const row = document.createElement("tr");
        addCell(row, item.itemNumber);
        addCell(row, item.description);
        addCell(row, item.commodityCode);
        addCell(row, item.invoiceValue);
        addCell(row, item.netWeightKg);
        addCell(row, item.originCountry);

        const actions = document.createElement("td");
        const buttons = document.createElement("div");
        buttons.className = "row-actions";
        const editButton = document.createElement("button");
        editButton.className = "button button-secondary";
        editButton.type = "button";
        editButton.textContent = "Змінити";
        editButton.addEventListener("click", () => beginEdit(item));
        const deleteButton = document.createElement("button");
        deleteButton.className = "button button-delete";
        deleteButton.type = "button";
        deleteButton.textContent = "Видалити";
        deleteButton.addEventListener("click", () => deleteItem(item.itemNumber));
        buttons.append(editButton, deleteButton);
        actions.append(buttons);
        row.append(actions);
        itemsBody.append(row);
    }
}

async function loadItems() {
    try {
        renderItems(await request(apiUrl));
    } catch (error) {
        showMessage(error.message, "error");
    }
}

function openForm() {
    formPanel.hidden = false;
    form.elements.itemNumber.focus();
}

function resetForm() {
    editingItemNumber = null;
    form.reset();
    form.elements.itemNumber.disabled = false;
    formHeading.textContent = "Додати товарну позицію";
    formPanel.hidden = true;
}

function beginEdit(item) {
    editingItemNumber = item.itemNumber;
    formHeading.textContent = `Виправити позицію №${item.itemNumber}`;
    for (const [name, value] of Object.entries(item)) {
        if (form.elements[name]) {
            form.elements[name].value = value;
        }
    }
    form.elements.itemNumber.disabled = true;
    openForm();
}

async function deleteItem(itemNumber) {
    if (!window.confirm(`Видалити товарну позицію №${itemNumber}?`)) {
        return;
    }
    try {
        const result = await request(`${apiUrl}/${itemNumber}`, { method: "DELETE" });
        showMessage(result.message, "success");
        await loadItems();
    } catch (error) {
        showMessage(error.message, "error");
    }
}

document.querySelector("#new-item").addEventListener("click", () => {
    resetForm();
    openForm();
});

document.querySelector("#cancel-edit").addEventListener("click", resetForm);

form.addEventListener("submit", async event => {
    event.preventDefault();
    const formData = new FormData(form);
    const item = Object.fromEntries(formData.entries());
    item.itemNumber = editingItemNumber === null
        ? Number(item.itemNumber)
        : editingItemNumber;
    item.invoiceValue = Number(item.invoiceValue);
    item.netWeightKg = Number(item.netWeightKg);
    const editing = editingItemNumber !== null;

    try {
        const result = await request(editing ? `${apiUrl}/${editingItemNumber}` : apiUrl, {
            method: editing ? "PUT" : "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(item)
        });
        showMessage(result.message, "success");
        resetForm();
        await loadItems();
    } catch (error) {
        showMessage(error.message, "error");
    }
});

loadItems();
