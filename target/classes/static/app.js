const GROUPS = ["A+","A-","B+","B-","AB+","AB-","O+","O-"];
const $ = s => document.querySelector(s);
const esc = v => String(v ?? "").replace(/[&<>"]/g, c => ({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;"}[c]));

function toast(msg, ok = true) {
  const t = document.createElement("div"); t.className = "toast " + (ok ? "ok" : "err"); t.textContent = msg;
  $("#toasts").append(t); setTimeout(() => t.remove(), 4000);
}
document.querySelectorAll(".chips").forEach(c => {
  const any = c.classList.contains("any"), name = c.dataset.name;
  const list = any ? [["", "All"], ...GROUPS.map(g => [g, g])] : GROUPS.map(g => [g, g]);
  c.innerHTML = list.map(([v, t], i) => `<label><input type="radio" name="${name}" value="${v}" ${any && i === 0 ? "checked" : ""} ${!any && i === 0 ? "required" : ""}><span>${t}</span></label>`).join("");
});
const data = f => Object.fromEntries([...new FormData(f)].filter(([, v]) => v !== ""));
async function api(url, opt = {}) {
  const r = await fetch(url, { headers: { "Content-Type": "application/json" }, ...opt });
  return { ok: r.ok, status: r.status, body: await r.json().catch(() => ({})) };
}

function count(el, to) {
  const from = +el.textContent; const t0 = performance.now();
  const step = n => { const p = Math.min((n - t0) / 700, 1); el.textContent = Math.round(from + (to - from) * p); if (p < 1) requestAnimationFrame(step); };
  requestAnimationFrame(step);
}
async function loadStats() {
  const { body } = await api("/api/stats");
  document.querySelectorAll("[data-k]").forEach(e => count(e, body[e.dataset.k] ?? 0));
}
async function loadActive() {
  const { body } = await api("/api/requests/active");
  $("#active").innerHTML = body.length ? body.map(r => `<div class="rcard"><div class="bg">${esc(r.bloodGroup)}</div>
    <div><b>${esc(r.patientName)} · ${r.units} unit(s)</b><small>🏥 ${esc(r.hospital)}, ${esc(r.city)}</small><small>📞 ${esc(r.contact)}</small></div></div>`).join("")
    : '<div class="empty">No active requests right now 🎉</div>';
}

$("#searchForm").onsubmit = async e => {
  e.preventDefault();
  const { body } = await api("/api/donors/search?" + new URLSearchParams(data(e.target)));
  $("#results").innerHTML = body.length ? body.map(d => `<div class="dcard"><div class="bg">${esc(d.bloodGroup)}</div>
    <div><h4>${esc(d.name)}</h4><small>📍 ${esc(d.city)}</small><small>📞 ${esc(d.phone)}</small></div></div>`).join("")
    : '<div class="empty">No eligible donors found. Try another city or raise an emergency request.</div>';
};
$("#donorForm").onsubmit = async e => {
  e.preventDefault(); const b = data(e.target); b.age = +b.age;
  const r = await api("/api/donors", { method: "POST", body: JSON.stringify(b) });
  toast(r.ok ? "Thank you! You are now a registered donor." : (r.body.error || "Registration failed"), r.ok);
  if (r.ok) { e.target.reset(); loadStats(); }
};
$("#reqForm").onsubmit = async e => {
  e.preventDefault(); const b = data(e.target); b.units = +b.units;
  const r = await api("/api/requests", { method: "POST", body: JSON.stringify(b) });
  toast(r.ok ? `Request submitted. ${r.body.matchedDonors} matching donor(s) found.` : (r.body.error || "Failed"), r.ok);
  if (r.ok) { e.target.reset(); loadActive(); loadStats(); }
};
$("#availForm").onsubmit = async e => {
  e.preventDefault(); const d = data(e.target);
  const r = await api(`/api/donors/availability?phone=${d.phone}&available=${d.available}`, { method: "PUT" });
  toast(r.ok ? "Availability updated" : "Phone number not found", r.ok); if (r.ok) loadStats();
};
loadStats(); loadActive();
