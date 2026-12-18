const motionPreference = matchMedia("(prefers-reduced-motion: reduce)");
const reveals = [...document.querySelectorAll(".reveal")];
const visuals = [...document.querySelectorAll(".story-visual")];
let frame = 0;
function updateDrift() {
  frame = 0;
  if (motionPreference.matches) return;
  const viewport = window.innerHeight;
  visuals.forEach(visual => {
    const rect = visual.getBoundingClientRect();
    if (rect.bottom < 0 || rect.top > viewport) return;
    const distance = (rect.top + rect.height / 2 - viewport / 2) / viewport;
    visual.style.setProperty("--drift", Math.max(-22, Math.min(22, distance * -32)) + "px");
  });
}
function requestDrift() {
  if (!frame && !motionPreference.matches) frame = requestAnimationFrame(updateDrift);
}
if ("IntersectionObserver" in window && !motionPreference.matches) {
  document.documentElement.classList.add("motion-ready");
  const observer = new IntersectionObserver(entries => entries.forEach(entry => {
    if (entry.isIntersecting) {
      entry.target.classList.add("visible");
      observer.unobserve(entry.target);
    }
  }), {threshold: .12});
  reveals.forEach(element => observer.observe(element));
} else {
  reveals.forEach(element => element.classList.add("visible"));
}
motionPreference.addEventListener("change", event => {
  if (event.matches) {
    document.documentElement.classList.remove("motion-ready");
    visuals.forEach(visual => visual.style.removeProperty("--drift"));
  }
  requestDrift();
});
window.addEventListener("scroll", requestDrift, {passive:true});
window.addEventListener("resize", requestDrift);
requestDrift();