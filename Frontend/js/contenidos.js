// ============================================================
// js/contenidos.js — Sección: Gestión de Contenidos (CRUD + F1)
// ============================================================

import { api } from './api.js';
import { toast, escapeHtml, loading, empty, errorBlock, prependError } from './utils.js';
import { state, refreshContenidos, renderChecks, getChecked, setChecked, findGenero, findDirector } from './state.js';

// ---- Renderizado de la lista ----

export async function cargarContenidosLista() {
  const el = document.getElementById('contenidos-lista');
  el.innerHTML = loading();
  try {
    const data = await api('/contenidos');
    state.contenidos = data;
    el.innerHTML = data.length ? tablaContenidos(data) : empty('No hay contenidos registrados.');
  } catch (e) {
    el.innerHTML = errorBlock(e.mensaje);
  }
}

function tablaContenidos(data) {
  return `<div class="table-wrap"><table>
    <thead><tr>
      <th>ID</th><th>Título</th><th>Tipo</th><th>Año</th><th>Duración</th>
      <th>Géneros</th><th>Directores</th><th>Acciones</th>
    </tr></thead>
    <tbody>
      ${data.map(c => `<tr>
        <td>${c.idContenido ?? c.id}</td>
        <td><strong>${escapeHtml(c.titulo)}</strong></td>
        <td><span class="badge badge-info">${escapeHtml(c.tipo)}</span></td>
        <td>${c.anioLanzamiento ?? '—'}</td>
        <td>${c.duracionMin ? c.duracionMin + ' min' : '—'}</td>
        <td>${(c.generosIds ?? []).map(id => {
          const g = findGenero(id);
          return `<span class="chip">${escapeHtml(g?.nombreGenero ?? id)}</span>`;
        }).join('')}</td>
        <td>${(c.directoresIds ?? []).map(id => {
          const d = findDirector(id);
          return `<span class="chip">${escapeHtml(d?.nombreDirector ?? id)}</span>`;
        }).join('')}</td>
        <td><div class="td-actions">
          <button class="btn btn-secondary btn-sm" data-action="editar-contenido" data-id="${c.idContenido ?? c.id}">✏️</button>
          <button class="btn btn-danger btn-sm"    data-action="eliminar-contenido" data-id="${c.idContenido ?? c.id}">🗑</button>
        </div></td>
      </tr>`).join('')}
    </tbody>
  </table></div>`;
}

// ---- Formulario ----

function buildBody() {
  const titulo   = document.getElementById('c-titulo').value.trim();
  const tipo     = document.getElementById('c-tipo').value;
  const anio     = Number(document.getElementById('c-anio').value);
  const duracion = Number(document.getElementById('c-duracion').value) || null;
  const sinopsis = document.getElementById('c-sinopsis').value.trim();
  const generosIds    = getChecked('c-generos-checks');
  const directoresIds = getChecked('c-directores-checks');

  if (!titulo) { toast('El título es obligatorio', 'error'); return null; }
  if (!tipo) { toast('El tipo de contenido es obligatorio', 'error'); return null; }
  if (!anio || anio < 1900 || anio > 2099) { toast('El año de lanzamiento es obligatorio (1900 - 2099)', 'error'); return null; }
  if (!duracion || duracion <= 0) { toast('La duración (en minutos) es obligatoria', 'error'); return null; }
  if (!sinopsis) { toast('La sinopsis es obligatoria', 'error'); return null; }
  if (!generosIds.length) { toast('Debes seleccionar al menos un género', 'error'); return null; }
  if (!directoresIds.length) { toast('Debes seleccionar al menos un director', 'error'); return null; }
  return { titulo, tipo, anioLanzamiento: anio, sinopsis, duracionMin: duracion, generosIds, directoresIds };
}

export async function submitContenido() {
  const id   = document.getElementById('contenido-id').value.trim();
  const body = buildBody();
  if (!body) return;

  try {
    if (id && id !== 'undefined' && id !== 'null') {
      await api(`/contenidos/${id}`, { method: 'PUT', body: JSON.stringify(body) });
      toast(`Contenido #${id} actualizado`, 'success');
    } else {
      const created = await api('/contenidos', { method: 'POST', body: JSON.stringify(body) });
      toast(`Obra "${body.titulo}" creada con ID ${created.idContenido ?? created.id}`, 'success');
    }
    resetForm();
    await cargarContenidosLista();
    await refreshContenidos();
  } catch (e) {
    toast('⚠️ ' + e.mensaje, 'error', 7000);
    prependError(document.getElementById('contenidos-lista'), e.mensaje);
  }
}

export function abrirFormContenido() {
  resetForm();
  document.getElementById('form-contenido-card')?.classList.remove('hidden');
  document.getElementById('btn-nuevo-contenido')?.classList.add('hidden');
  document.getElementById('c-titulo')?.focus();
}
window.abrirFormContenido = abrirFormContenido;

export async function editarContenido(id) {
  try {
    const c = await api(`/contenidos/${id}`);
    document.getElementById('form-contenido-card')?.classList.remove('hidden');
    document.getElementById('btn-nuevo-contenido')?.classList.add('hidden');
    document.getElementById('contenido-id').value  = c.idContenido ?? id;
    document.getElementById('c-titulo').value       = c.titulo ?? '';
    document.getElementById('c-tipo').value         = c.tipo ?? '';
    document.getElementById('c-anio').value         = c.anioLanzamiento ?? '';
    document.getElementById('c-duracion').value     = c.duracionMin ?? '';
    document.getElementById('c-sinopsis').value     = c.sinopsis ?? '';
    setChecked('c-generos-checks',    c.generosIds ?? []);
    setChecked('c-directores-checks', c.directoresIds ?? []);
    document.getElementById('form-contenido-title').textContent = `Editar Contenido #${id}`;
    document.getElementById('c-titulo').focus();
  } catch (e) {
    toast('Error al cargar contenido: ' + e.mensaje, 'error');
  }
}

export async function eliminarContenido(id) {
  if (!confirm(`¿Eliminar contenido #${id}? Esta acción es irreversible.`)) return;
  try {
    await api(`/contenidos/${id}`, { method: 'DELETE' });
    toast(`Contenido #${id} eliminado`, 'success');
    await cargarContenidosLista();
  } catch (e) {
    toast('⚠️ ' + e.mensaje, 'error', 7000);
    prependError(document.getElementById('contenidos-lista'), e.mensaje);
  }
}

export function resetForm() {
  document.getElementById('contenido-id').value = '';
  ['c-titulo','c-tipo','c-anio','c-duracion','c-sinopsis'].forEach(id => {
    document.getElementById(id).value = '';
  });
  document.querySelectorAll('#c-generos-checks input, #c-directores-checks input')
    .forEach(cb => { cb.checked = false; });
  document.getElementById('form-contenido-title').textContent = 'Crear Nuevo Contenido';
  document.getElementById('form-contenido-card')?.classList.add('hidden');
  document.getElementById('btn-nuevo-contenido')?.classList.remove('hidden');
}

// ---- Demo F1: forzar rollback con director inexistente ----

export async function demoTransaccionFallida() {
  const body = {
    titulo: `[TEST-ROLLBACK] ${Date.now()}`,
    tipo: 'Película',
    anioLanzamiento: 2024,
    sinopsis: 'Obra de prueba para verificar rollback transaccional.',
    duracionMin: 90,
    generosIds: [],
    directoresIds: [9999],
  };

  const el = document.getElementById('contenidos-lista');
  el.innerHTML = loading();

  try {
    await api('/contenidos', { method: 'POST', body: JSON.stringify(body) });
    el.innerHTML = `<div class="success-block">⚠️ La obra fue creada (inesperado — el rollback debería haber fallado).</div>`;
  } catch (e) {
    el.innerHTML =
      errorBlock(`⛔ TRANSACCIÓN REVERTIDA (F1) — ${e.mensaje}`) +
      `<p style="color:var(--muted);font-size:.82rem;margin-top:.5rem">
        La obra <strong>[TEST-ROLLBACK]</strong> NO debe aparecer en el catálogo.
        Verifica en la pestaña Catálogo → Todos.
      </p>`;
    toast('Rollback confirmado: ' + e.mensaje, 'error', 8000);
    setTimeout(cargarContenidosLista, 1500);
  }
}

// ---- Init del módulo ----

/** Rellena checkboxes de géneros y directores en el formulario. */
export function initContenidoChecks() {
  renderChecks('c-generos-checks',    state.generos,    'cg', g => g.idGenero ?? g.id, g => g.nombreGenero);
  renderChecks('c-directores-checks', state.directores, 'cd', d => d.idDirector ?? d.id, d => d.nombreDirector);
}

/** Delegación de eventos para la tabla de contenidos. */
export function bindContenidosEvents() {
  document.getElementById('contenidos-lista').addEventListener('click', e => {
    const btn = e.target.closest('[data-action]');
    if (!btn) return;
    const id = Number(btn.dataset.id);
    if (btn.dataset.action === 'editar-contenido')   editarContenido(id);
    if (btn.dataset.action === 'eliminar-contenido') eliminarContenido(id);
  });
}
