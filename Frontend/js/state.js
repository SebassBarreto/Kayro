// ============================================================
// js/state.js — Caché compartida + helpers de selects/checks
// Actúa como el "repositorio" del front: un único lugar
// donde viven las listas base y las funciones que las usan.
// ============================================================

import { api } from './api.js';
import { toast } from './utils.js';

// ---- Caché en memoria ----
export const state = {
  generos:    [],
  directores: [],
  usuarios:   [],
  contenidos: [],
};

/**
 * Recarga todas las entidades base en paralelo y vuelca el resultado
 * en el objeto state. Debe llamarse al iniciar y al cambiar de tab.
 */
export async function refreshState() {
  try {
    const [generos, directores, usuarios, contenidos] = await Promise.all([
      api('/generos'),
      api('/directores'),
      api('/usuarios'),
      api('/contenidos'),
    ]);
    state.generos    = generos;
    state.directores = directores;
    state.usuarios   = usuarios;
    state.contenidos = contenidos;
  } catch (e) {
    toast('No se pudo conectar al backend: ' + e.mensaje, 'error');
  }
}

// ---- Helpers de <select> ----

/**
 * Rellena un <select> con los items provistos.
 * @param {string} id           - ID del elemento <select>
 * @param {any[]} items
 * @param {Function} valFn      - item → valor de la option
 * @param {Function} labelFn    - item → texto de la option
 * @param {string} placeholder  - Primera opción vacía
 */
export function fillSelect(id, items, valFn, labelFn, placeholder = 'Seleccionar...') {
  const sel = document.getElementById(id);
  if (!sel) return;
  const current = sel.value;
  sel.innerHTML =
    `<option value="">${placeholder}</option>` +
    items
      .map(i => `<option value="${valFn(i)}"${valFn(i) == current ? ' selected' : ''}>${labelFn(i)}</option>`)
      .join('');
}

// ---- Helpers de checkboxes ----

/**
 * Renderiza un grupo de checkboxes dentro de un contenedor.
 * @param {string} containerId
 * @param {any[]} items
 * @param {string} name         - Atributo name de los inputs
 * @param {Function} valFn
 * @param {Function} labelFn
 */
export function renderChecks(containerId, items, name, valFn, labelFn) {
  const c = document.getElementById(containerId);
  if (!c) return;
  c.innerHTML = items
    .map(i =>
      `<label>
        <input type="checkbox" name="${name}" value="${valFn(i)}" />
        ${labelFn(i)}
      </label>`
    )
    .join('');
}

/** Devuelve los valores numéricos de los checkboxes marcados en un contenedor. */
export function getChecked(containerId) {
  return [...document.querySelectorAll(`#${containerId} input[type=checkbox]:checked`)]
    .map(cb => Number(cb.value));
}

/** Marca los checkboxes cuyo value esté en el array ids. */
export function setChecked(containerId, ids) {
  document.querySelectorAll(`#${containerId} input[type=checkbox]`).forEach(cb => {
    cb.checked = ids.includes(Number(cb.value));
  });
}

// ---- Helpers de búsqueda en caché ----

export function findGenero(id)    { return state.generos.find(g => (g.idGenero ?? g.id) === id); }
export function findDirector(id)  { return state.directores.find(d => (d.idDirector ?? d.id) === id); }
export function findUsuario(id)   { return state.usuarios.find(u => (u.idUsuario ?? u.id) === id); }
export function findContenido(id) { return state.contenidos.find(c => (c.idContenido ?? c.id) === id); }

/**
 * Recarga sólo contenidos (usado después de CREATE/DELETE en esa entidad).
 */
export async function refreshContenidos() {
  state.contenidos = await api('/contenidos');
}
