const form = document.getElementById("review-form");
const button = document.getElementById("review-btn");
const score = document.getElementById("score");
const notes = document.getElementById("notes");
const error = document.getElementById("error");
const who = document.getElementById("who");
const logout = document.getElementById("logout-link");
const admin = document.getElementById("admin");

function fillSelect(select, values, blank) {
  if (!select) return;
  select.replaceChildren();
  const empty = document.createElement("option");
  empty.value = "";
  empty.textContent = blank;
  select.append(empty);
  for (const value of values) {
    const option = document.createElement("option");
    option.value = value;
    option.textContent = value;
    select.append(option);
  }
}

function render(payload) {
  if (!notes || !score || !error) return;
  notes.replaceChildren();
  error.hidden = true;
  if (payload.error) {
    score.textContent = "—";
    error.hidden = false;
    error.textContent = payload.error;
    return;
  }
  const lines = payload.notes || [];
  const first = lines[0] || "";
  score.textContent = first.startsWith("score: ") ? first.slice(7) : "—";
  for (const line of lines.slice(first.startsWith("score: ") ? 1 : 0)) {
    const item = document.createElement("li");
    item.textContent = line;
    notes.append(item);
  }
}

async function loadSession() {
  const session = await (await fetch("/api/session")).json();
  if (who) {
    who.textContent = session.signedIn === "true"
      ? session.name + " · " + session.idp + " · " + session.role
      : session.linked === "true" ? "niezalogowany" : "OIDC niepodłączony";
  }
  if (logout) logout.hidden = session.signedIn !== "true";
}

async function loadCatalog() {
  const catalog = await (await fetch("/api/catalog")).json();
  if (form) {
    fillSelect(document.getElementById("source"), (catalog.sources || "").split(",").filter(Boolean), "bez źródła live");
    fillSelect(document.getElementById("itsm"), (catalog.adapters || "").split(",").filter(Boolean), "bez ITSM");
  }
  const alignForm = document.getElementById("align-form");
  if (alignForm) {
    fillSelect(document.getElementById("itsm"), (catalog.adapters || "").split(",").filter(Boolean), "bez ITSM");
    fillSelect(document.getElementById("teacher"), (catalog.teachers || "").split(",").filter(Boolean), "operator");
  }
}

async function loadBoard() {
  if (!form) return;
  const response = await fetch("/api/board");
  render(await response.json());
}

async function loadAdmin() {
  if (!admin) return;
  const response = await fetch("/api/admin");
  const payload = await response.json();
  admin.replaceChildren();
  if (payload.error) {
    error.hidden = false;
    error.textContent = payload.error;
    return;
  }
  for (const [key, value] of Object.entries(payload)) {
    const dt = document.createElement("dt");
    const dd = document.createElement("dd");
    dt.textContent = key;
    dd.textContent = value;
    admin.append(dt, dd);
  }
  const log = document.getElementById("log");
  const root = document.getElementById("neuro-root");
  const weights = document.getElementById("align-weights");
  if (log && !log.value && payload.log) log.value = payload.log;
  if (root && !root.value && payload["neuro-root"]) root.value = payload["neuro-root"];
  if (weights && !weights.value && payload["align-weights"]) weights.value = payload["align-weights"];
  const db = document.getElementById("learn-db");
  if (db && !db.value && payload["learn-db"]) db.value = payload["learn-db"];
}

if (form) {
  form.addEventListener("submit", async (event) => {
    event.preventDefault();
    button.disabled = true;
    try {
      const body = new URLSearchParams(new FormData(form));
      const response = await fetch("/api/review", {
        method: "POST",
        headers: { "Content-Type": "application/x-www-form-urlencoded" },
        body,
      });
      render(await response.json());
    } catch (failed) {
      render({ error: String(failed) });
    } finally {
      button.disabled = false;
    }
  });
}

function renderAlign(payload) {
  const score = document.getElementById("align-score");
  const notes = document.getElementById("align-notes");
  if (!score || !notes) return;
  notes.replaceChildren();
  if (payload.error) {
    score.textContent = "—";
    if (error) {
      error.hidden = false;
      error.textContent = payload.error;
    }
    return;
  }
  if (error) error.hidden = true;
  const lines = payload.notes || [];
  const first = lines[0] || "";
  score.textContent = first.startsWith("score: ") ? first.slice(7) : "—";
  for (const line of lines.slice(first.startsWith("score: ") ? 1 : 0)) {
    const item = document.createElement("li");
    item.textContent = line;
    notes.append(item);
  }
}

async function postAlign(path) {
  const alignForm = document.getElementById("align-form");
  if (!alignForm) return;
  const body = new URLSearchParams(new FormData(alignForm));
  const response = await fetch(path, {
    method: "POST",
    headers: { "Content-Type": "application/x-www-form-urlencoded" },
    body,
  });
  renderAlign(await response.json());
  await loadLessons();
}

async function loadLessons() {
  const board = document.getElementById("lesson-notes");
  if (!board) return;
  const payload = await (await fetch("/api/lessons")).json();
  board.replaceChildren();
  if (payload.error) {
    const item = document.createElement("li");
    item.textContent = payload.error;
    board.append(item);
    return;
  }
  for (const line of payload.notes || []) {
    const item = document.createElement("li");
    item.textContent = line;
    board.append(item);
  }
}

const alignForm = document.getElementById("align-form");
if (alignForm) {
  alignForm.addEventListener("submit", (event) => {
    event.preventDefault();
    postAlign("/api/align");
  });
  document.getElementById("teach-btn").addEventListener("click", () => postAlign("/api/teach"));
}

loadSession();
loadCatalog();
loadBoard();
loadAdmin();
loadLessons();
