const games = {
  league: {
    title: "League of Legends",
    desc: "Prepara la partida y sigue cada fase de la Selección de campeón.",
    image: "v084-es-league-draft-sequential.png",
    list: [
      "Modos, posiciones, invitaciones y confirmación de partida.",
      "Preselección, vetos, elección y confirmación de campeones con turnos y favoritos.",
      "Chat durante la Selección de campeón e intercambios de posición, orden o campeón cuando estén disponibles.",
      "Runas, páginas editables, hechizos, aspectos y chromas disponibles.",
      "Swiftplay y Classic con sus opciones de sala. ARAM y ARAM Mayhem con reserva e intercambios.",
      "Avisos por fase, autoaceptación opcional y Dodge con confirmación. La demo permite saltar su penalización simulada."
    ]
  },
  valorant: {
    title: "VALORANT",
    desc: "Elige la cola, prepara tu equipo y personaliza tu colección.",
    image: "v084-es-valorant-select.png",
    list: [
      "Explora modos de núcleo, tiempo limitado, calentamiento y arcade según la disponibilidad del cliente.",
      "Invita amigos, inicia o cancela la búsqueda y consulta el estado de partida.",
      "Preselecciona y fija agentes disponibles. Consulta las elecciones de tus aliados y la cuenta atrás.",
      "Explora aspectos por arma y equipa variantes que poseas cuando el cliente lo permita.",
      "Recibe avisos de partida y vuelve a la cola actual con Jugar de nuevo."
    ]
  }
};
const shots = {
  league: [
    ["v084-es-start.png","Inicio y vinculación"],
    ["v084-es-league-lobby.png","Sala de League"],
    ["v084-es-league-modes.png","Modos de juego"],
    ["v084-es-league-ready.png","Confirmación de partida"],
    ["v084-es-league-draft-sequential.png","Selección de campeón"],
    ["v084-es-league-champions.png","Catálogo de campeones"],
    ["v084-es-league-runes.png","Páginas de runas"],
    ["v084-es-league-create-rune.png","Crear página"],
    ["v084-es-league-rune-editor.png","Editor de runas"]
  ],
  valorant: [
    ["v084-es-valorant-lobby.png","Sala de VALORANT"],
    ["v084-es-valorant-modes.png","Modos de juego"],
    ["v084-es-valorant-queue.png","Búsqueda"],
    ["v084-es-valorant-select.png","Elección de agente"],
    ["v084-es-valorant-collection.png","Colección"],
    ["v084-es-valorant-skins.png","Aspectos de armas"]
  ],
  windows: [
    ["v084-windows-es-connection.png","Conexión de Windows"],
    ["v084-windows-es-settings.png","Ajustes"],
    ["v084-windows-es-developer.png","Desarrollador"]
  ]
};
const asset = name => "assets/" + name;
const dialog = document.querySelector("#lightbox");
let opener;
function previewImage(button, file, label) {
  opener = button;
  const large = document.querySelector("#large-image");
  large.src = asset(file);
  large.alt = label;
  document.querySelector("#caption").textContent = label;
  dialog.showModal();
}
document.querySelectorAll("[data-preview]").forEach(button =>
  button.addEventListener("click", () => previewImage(button, button.dataset.preview, button.dataset.caption)));
function showGame(key) {
  const game = games[key];
  document.querySelectorAll("[data-game]").forEach(button => {
    const active = button.dataset.game === key;
    button.setAttribute("aria-selected", String(active));
    button.tabIndex = active ? 0 : -1;
  });
  document.querySelector("#game-panel").setAttribute("aria-labelledby", "tab-" + key);
  document.querySelector("#game-title").textContent = game.title;
  document.querySelector("#game-desc").textContent = game.desc;
  const list = document.querySelector("#game-list");
  list.replaceChildren(...game.list.map(text => {
    const li = document.createElement("li");
    li.textContent = text;
    return li;
  }));
  const img = document.querySelector("#game-image");
  img.src = asset(game.image);
  img.alt = key === "league" ? "Selección de campeón" : "Elección de agente";
  document.querySelector(".text-link").onclick = () => showGallery(key);
}
function showGallery(key) {
  document.querySelectorAll("[data-filter]").forEach(button =>
    button.setAttribute("aria-pressed", String(button.dataset.filter === key)));
  const gallery = document.querySelector("#gallery");
  gallery.replaceChildren(...shots[key].map(([file, label]) => {
    const button = document.createElement("button");
    const img = document.createElement("img");
    img.src = asset(file);
    img.alt = label;
    img.loading = "lazy";
    const caption = document.createElement("span");
    caption.textContent = label;
    button.append(img, caption);
    button.addEventListener("click", () => previewImage(button, file, label));
    return button;
  }));
}
document.querySelectorAll("[data-game]").forEach(button => {
  button.addEventListener("click", () => showGame(button.dataset.game));
  button.addEventListener("keydown", event => {
    if (!["ArrowLeft","ArrowRight","Home","End"].includes(event.key)) return;
    event.preventDefault();
    const key = event.key === "Home" ? "league" : event.key === "End" ? "valorant" :
      button.dataset.game === "league" ? "valorant" : "league";
    showGame(key);
    document.querySelector("#tab-" + key).focus();
  });
});
document.querySelectorAll("[data-filter]").forEach(button =>
  button.addEventListener("click", () => showGallery(button.dataset.filter)));
document.querySelector("#close").addEventListener("click", () => dialog.close());
dialog.addEventListener("click", event => { if (event.target === dialog) dialog.close(); });
dialog.addEventListener("close", () => opener?.focus());
showGame("league");
showGallery("league");
