const API_URL = "/api/users";

// FONc à tester 

function buildRequestBody(values) {
  return {
    nom: values.nom.trim(),
    email: values.email.trim(),
    role: values.role,
  };
}

function formatError(status, body) {
  if (body && body.errors) {
    return Object.values(body.errors).join(" / ");
  }
  if (body && body.message) {
    return body.message;
  }
  return "Erreur " + status;
}

function renderUsers(users, tbody, handlers) {
  tbody.replaceChildren();
  users.forEach((user) => {
    const tr = document.createElement("tr");

    [user.id, user.nom, user.email, user.role].forEach((value) => {
      const td = document.createElement("td");
      td.textContent = value; // textContent : pas de XSS
      tr.appendChild(td);
    });

    const actions = document.createElement("td");

    const editBtn = document.createElement("button");
    editBtn.textContent = "Modifier";
    editBtn.addEventListener("click", () => handlers.onEdit(user));

    const deleteBtn = document.createElement("button");
    deleteBtn.textContent = "Supprimer";
    deleteBtn.className = "danger";
    deleteBtn.addEventListener("click", () => handlers.onDelete(user.id));

    actions.append(editBtn, deleteBtn);
    tr.appendChild(actions);
    tbody.appendChild(tr);
  });
}
























// acees resau 

async function parseBody(response) {
  try {
    return await response.json();
  } catch {
    return null;
  }
}

async function fetchUsers() {
  const response = await fetch(API_URL);
  if (!response.ok) {
    throw new Error(formatError(response.status, await parseBody(response)));
  }
  return response.json();
}

async function sendUser(id, values) {
  const response = await fetch(id ? `${API_URL}/${id}` : API_URL, {
    method: id ? "PUT" : "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(buildRequestBody(values)),
  });
  if (!response.ok) {
    throw new Error(formatError(response.status, await parseBody(response)));
  }
  return response.json();
}

async function removeUser(id) {
  const response = await fetch(`${API_URL}/${id}`, { method: "DELETE" });
  if (!response.ok) {
    throw new Error(formatError(response.status, await parseBody(response)));
  }
}






















// interface 

const form = document.getElementById("user-form");
const idInput = document.getElementById("user-id");
const nomInput = document.getElementById("nom");
const emailInput = document.getElementById("email");
const roleInput = document.getElementById("role");
const cancelBtn = document.getElementById("cancel-btn");
const tbody = document.getElementById("users-body");
const messageBox = document.getElementById("message");

function showMessage(text, isError) {
  messageBox.textContent = text;
  messageBox.className = "message " + (isError ? "error" : "success");
  messageBox.hidden = false;
}

function hideMessage() {
  messageBox.hidden = true;
}

function resetForm() {
  form.reset();
  idInput.value = "";
  cancelBtn.hidden = true;
}

function editUser(user) {
  idInput.value = user.id;
  nomInput.value = user.nom;
  emailInput.value = user.email;
  roleInput.value = user.role;
  cancelBtn.hidden = false;
  hideMessage();
}

async function loadUsers() {
  try {
    const users = await fetchUsers();
    renderUsers(users, tbody, { onEdit: editUser, onDelete: deleteUser });
  } catch (e) {
    showMessage(e.message, true);
  }
}

async function deleteUser(id) {
  if (!confirm("Supprimer cet utilisateur ?")) return;
  try {
    await removeUser(id);
    showMessage("Utilisateur supprimé", false);
    await loadUsers();
  } catch (e) {
    showMessage(e.message, true);
  }
}

form.addEventListener("submit", async (event) => {
  event.preventDefault();
  try {
    await sendUser(idInput.value, {
      nom: nomInput.value,
      email: emailInput.value,
      role: roleInput.value,
    });
    showMessage(idInput.value ? "Utilisateur modifié" : "Utilisateur créé", false);
    resetForm();
    await loadUsers();
  } catch (e) {
    showMessage(e.message, true);
  }
});

cancelBtn.addEventListener("click", () => {
  resetForm();
  hideMessage();
});

loadUsers();


