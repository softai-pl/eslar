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
  if (!form) return;
  const catalog = await (await fetch("/api/catalog")).json();
  fillSelect(document.getElementById("source"), (catalog.sources || "").split(",").filter(Boolean), "bez źródła live");
  fillSelect(document.getElementById("itsm"), (catalog.adapters || "").split(",").filter(Boolean), "bez ITSM");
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

loadSession();
loadCatalog();
loadBoard();
loadAdmin();
