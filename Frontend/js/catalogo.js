// ============================================================
// js/catalogo.js — Sección: Catálogo
// ============================================================

import { api } from './api.js';
import { escapeHtml, loading, empty, errorBlock } from './utils.js';
import { state, findGenero, findDirector } from './state.js';

window.toggleSinopsis = function (btn) {
  const div = btn.previousElementSibling;
  const expanded = div.classList.toggle('synopsis-clip');
  btn.textContent = expanded ? 'Ver más' : 'Ver menos';
};

// ---- Renderizado ----

function tablaContenidos(items, titulo) {
  if (!items?.length)
    return `<h4 class="section-label">${escapeHtml(titulo)}</h4>` + empty('No hay contenidos.');

  const sorted = [...items].sort((a, b) => (a.idContenido ?? a.id) - (b.idContenido ?? b.id));

  return `
    <h4 class="section-label">${escapeHtml(titulo)}</h4>
    <div class="table-wrap">
    <table>
      <thead><tr>
        <th>ID</th><th>Título</th><th>Tipo</th><th>Año</th><th>Duración</th><th>Géneros</th><th>Directores</th><th>Sinopsis</th>
      </tr></thead>
      <tbody>
        ${sorted.map(c => `
          <tr>
            <td>${c.idContenido ?? c.id}</td>
            <td><strong>${escapeHtml(c.titulo)}</strong></td>
            <td><span class="badge badge-info">${escapeHtml(c.tipo)}</span></td>
            <td>${c.anioLanzamiento ?? '—'}</td>
            <td>${c.duracionMin ? c.duracionMin + ' min' : '—'}</td>
            <td>${(c.generosIds ?? []).map(id => {
              const g = findGenero(id);
              return `<span class="chip">${escapeHtml(g?.nombreGenero ?? id)}</span>`;
            }).join('') || '—'}</td>
            <td>${(c.directoresIds ?? []).map(id => {
              const d = findDirector(id);
              return `<span class="chip">${escapeHtml(d?.nombreDirector ?? id)}</span>`;
            }).join('') || '—'}</td>
            <td>${c.sinopsis ? `<div class="synopsis-clip" title="${escapeHtml(c.sinopsis)}">${escapeHtml(c.sinopsis)}</div><button type="button" class="btn btn-secondary btn-sm" style="margin-top:.25rem;padding:.1rem .4rem;font-size:.75rem" onclick="toggleSinopsis(this)">Ver más</button>` : '—'}</td>
          </tr>`).join('')}
      </tbody>
    </table>
    </div>`;
}

async function render(endpointFn, titulo) {
  const el = document.getElementById('catalogo-resultado');
  el.innerHTML = loading();
  try {
    const data = await endpointFn();
    el.innerHTML = tablaContenidos(data, titulo);
  } catch (e) {
    el.innerHTML = errorBlock(e.mensaje);
  }
}

// ---- Acciones públicas (expuestas en window por main.js) ----

export async function cargarTodosContenidos() {
  await render(() => api('/contenidos'), '📋 Todos los contenidos');
}

export async function buscarContenidos() {
  const params = new URLSearchParams();
  const v = id => document.getElementById(id)?.value.trim();
  if (v('f-titulo'))   params.set('titulo',   v('f-titulo'));
  if (v('f-tipo'))     params.set('tipo',     v('f-tipo'));
  if (v('f-genero'))   params.set('genero',   v('f-genero'));
  if (v('f-director')) params.set('director', v('f-director'));
  if (v('f-anio'))     params.set('anio',     v('f-anio'));
  await render(
    () => api(`/contenidos/buscar?${params}`),
    `🔍 Resultados de búsqueda`
  );
}

export async function contenidosDuracionMayorPromedio() {
  await render(
    () => api('/contenidos/duracion-mayor-promedio'),
    '⏱ Duración > promedio'
  );
}

export async function contenidosSinResenas() {
  await render(
    () => api('/contenidos/sin-resenas'),
    '🚫 Sin reseñas'
  );
}

/** Inicializa los selects de filtro del catálogo. Llamado desde main. */
export function initCatalogoSelects() {
  // Géneros
  const selG = document.getElementById('f-genero');
  if (selG) {
    selG.innerHTML = '<option value="">Todos los géneros</option>' +
      state.generos.map(g => `<option value="${(g.idGenero ?? (g.idGenero ?? g.id))}">${escapeHtml(g.nombreGenero)}</option>`).join('');
  }
  // Directores
  const selD = document.getElementById('f-director');
  if (selD) {
    selD.innerHTML = '<option value="">Todos los directores</option>' +
      state.directores.map(d => `<option value="${(d.idDirector ?? (d.idDirector ?? d.id))}">${escapeHtml(d.nombreDirector)}</option>`).join('');
  }
}
