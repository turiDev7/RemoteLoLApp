const slides = [
  ["v084-es-league-draft-sequential.png", "Selección de campeón · League"],
  ["v084-es-valorant-select.png", "Elección de agente · VALORANT"],
  ["v084-es-league-lobby.png", "Sala de League"],
  ["v084-es-valorant-lobby.png", "Sala de VALORANT"]
];
const reduced = matchMedia("(prefers-reduced-motion: reduce)");
const current = document.querySelector("#current");
const rear = document.querySelector("#rear");
const toggle = document.querySelector("#toggle");
let index = 0, paused = reduced.matches, timer, motion;
const path = file => "../website/assets/" + file;
slides.forEach(([file]) => { const image = new Image(); image.src = path(file); });
function draw(animate = false) {
  const [file, label] = slides[index];
  current.src = path(file);
  current.alt = label;
  rear.src = path(slides[(index + 1) % slides.length][0]);
  document.querySelector("#label").textContent = label;
  document.querySelector("#count").textContent = (index + 1) + " / " + slides.length;
  toggle.textContent = paused ? "▶" : "Ⅱ";
  toggle.setAttribute("aria-label", paused ? "Reanudar presentación" : "Pausar presentación");
  if (animate && !reduced.matches) {
    motion?.cancel();
    motion = current.animate([
      {opacity: 0, transform: "translateY(16px)"},
      {opacity: 1, transform: "translateY(0)"}
    ], {duration: 650, easing: "cubic-bezier(.22,.7,.2,1)"});
  }
}
function schedule() {
  clearInterval(timer);
  if (!paused && !document.hidden) timer = setInterval(() => move(1, false), 5000);
}
function move(direction, restart = true) {
  index = (index + direction + slides.length) % slides.length;
  draw(true);
  if (restart) schedule();
}
document.querySelector("#prev").addEventListener("click", () => move(-1));
document.querySelector("#next").addEventListener("click", () => move(1));
toggle.addEventListener("click", () => { paused = !paused; draw(); schedule(); });
document.addEventListener("visibilitychange", schedule);
reduced.addEventListener("change", event => {
  if (event.matches) paused = true;
  draw();
  schedule();
});
if ("IntersectionObserver" in window) {
  const observer = new IntersectionObserver(entries => entries.forEach(entry => {
    if (entry.isIntersecting) {
      entry.target.classList.add("visible");
      observer.unobserve(entry.target);
    }
  }), {threshold: .12});
  document.querySelectorAll(".reveal").forEach(element => observer.observe(element));
} else {
  document.querySelectorAll(".reveal").forEach(element => element.classList.add("visible"));
}
draw();
schedule();
