// ============================================================
// js/utils.js — Helpers de UI reutilizables
// ============================================================

// ---- Escape HTML ----
export function escapeHtml(str) {
  if (str == null) return '';
  return String(str)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;');
}

// ---- Toast de notificación ----
export function toast(msg, type = 'info', duration = 4000) {
  const container = document.getElementById('toast-container');
  const el = document.createElement('div');
  el.className = `toast toast-${type}`;
  el.textContent = msg;
  container.appendChild(el);
  setTimeout(() => el.remove(), duration);
}

// ---- Bloques de mensaje en pantalla ----
export function errorBlock(msg) {
  return `<div class="error-block">⚠️ ${escapeHtml(msg)}</div>`;
}

export function successBlock(msg) {
  return `<div class="success-block">✅ ${escapeHtml(msg)}</div>`;
}

/** Prepend un bloque de error al elemento dado (sin reemplazar su contenido). */
export function prependError(el, msg) {
  const wrapper = document.createElement('div');
  wrapper.innerHTML = errorBlock(msg);
  el.prepend(wrapper.firstChild);
}

// ---- Spinner de carga ----
export function loading() {
  return `<div class="loading"><div class="spinner"></div></div>`;
}

// ---- Texto vacío ----
export function empty(msg = 'Sin datos') {
  return `<div class="empty">${escapeHtml(msg)}</div>`;
}

// ---- Estrellas (read-only) ----
export function starsHtml(n) {
  let s = '';
  for (let i = 1; i <= 5; i++)
    s += `<span style="color:${i <= n ? '#f59e0b' : '#2d3148'}">★</span>`;
  return s;
}

// ---- Tabla genérica a partir de un array de objetos ----
export function genericTable(rows) {
  if (!rows?.length) return empty('Sin datos.');
  const cols = Object.keys(rows[0]);
  return `<div class="table-wrap"><table>
    <thead><tr>${cols.map(c => `<th>${escapeHtml(c)}</th>`).join('')}</tr></thead>
    <tbody>${rows.map(row =>
      `<tr>${cols.map(c => `<td>${escapeHtml(String(row[c] ?? '—'))}</td>`).join('')}</tr>`
    ).join('')}
    </tbody>
  </table></div>`;
}
