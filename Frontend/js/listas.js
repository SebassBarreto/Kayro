// ============================================================
// js/listas.js — Sección: Listas de Reproducción
// ============================================================

import { api } from './api.js';
import { toast, loading, empty, errorBlock, escapeHtml, prependError } from './utils.js';
import { state, fillSelect, findUsuario, findContenido } from './state.js';

let listaActivaId = null;

// ---- Lista principal ----

export async function cargarListas() {
  const el = document.getElementById('listas-lista');
  el.innerHTML = loading();
  try {
    const data = await api('/listas');
    el.innerHTML = data.length ? tablaListas(data) : empty('No hay listas.');
  } catch (e) {
    el.innerHTML = errorBlock(e.mensaje);
  }
}

function tablaListas(data) {
  return `<div class="table-wrap"><table>
    <thead><tr><th>ID</th><th>Nombre</th><th>Usuario</th><th>Descripción</th><th>Acciones</th></tr></thead>
    <tbody>
      ${data.map(l => {
        const u = findUsuario(l.idUsuario);
        return `<tr>
          <td>${(l.idLista ?? (l.idLista ?? l.id))}</td>
          <td><strong>${escapeHtml(l.nombre)}</strong></td>
          <td>${escapeHtml(u?.nombre ?? l.idUsuario)}</td>
          <td><div class="synopsis-clip">${escapeHtml(l.descripcion) || '—'}</div></td>
          <td><div class="td-actions">
            <button class="btn btn-info btn-sm"   data-action="ver-lista"     data-id="${(l.idLista ?? (l.idLista ?? l.id))}" data-nombre="${escapeHtml(l.nombre)}">📂 Ver</button>
            <button class="btn btn-danger btn-sm" data-action="eliminar-lista" data-id="${(l.idLista ?? (l.idLista ?? l.id))}">🗑</button>
          </div></td>
        </tr>`;
      }).join('')}
    </tbody>
  </table></div>`;
}

// ---- Formulario de creación ----

export async function submitLista() {
  const idUsuario  = document.getElementById('l-usuario').value;
  const nombre     = document.getElementById('l-nombre').value.trim();
  const descripcion = document.getElementById('l-descripcion').value.trim();
  if (!idUsuario || !nombre) { toast('Usuario y nombre son obligatorios', 'error'); return; }
  try {
    await api('/listas', { method: 'POST', body: JSON.stringify({ idUsuario: Number(idUsuario), nombre, descripcion }) });
    toast('Lista creada', 'success');
    document.getElementById('l-nombre').value = '';
    document.getElementById('l-descripcion').value = '';
    cargarListas();
  } catch (e) {
    toast('⚠️ ' + e.mensaje, 'error');
    prependError(document.getElementById('listas-lista'), e.mensaje);
  }
}

async function eliminarLista(id) {
  if (!confirm(`¿Eliminar lista #${id}?`)) return;
  try {
    await api(`/listas/${id}`, { method: 'DELETE' });
    toast('Lista eliminada', 'success');
    if (listaActivaId === id) cerrarDetalle();
    cargarListas();
  } catch (e) {
    toast('⚠️ ' + e.mensaje, 'error', 7000);
    prependError(document.getElementById('listas-lista'), e.mensaje);
  }
}

// ---- Detalle de lista ----

async function verDetalle(id, nombre) {
  listaActivaId = id;
  document.getElementById('lista-detalle-title').textContent = `📂 Contenidos de "${nombre}"`;
  document.getElementById('lista-detalle').classList.remove('hidden');
  await renderContenidosLista(id);
  document.getElementById('lista-detalle').scrollIntoView({ behavior: 'smooth' });
}

export function cerrarDetalle() {
  document.getElementById('lista-detalle').classList.add('hidden');
  listaActivaId = null;
}

async function renderContenidosLista(id) {
  const el = document.getElementById('lista-contenidos');
  el.innerHTML = loading();
  try {
    const lista = await api(`/listas/${id}`);
    const ids   = lista.contenidosIds ?? [];
    if (!ids.length) { el.innerHTML = empty('La lista está vacía.'); return; }
    el.innerHTML = ids.map(cid => {
      const c = findContenido(cid);
      return `<div class="fav-row">
        <span>
          ${c ? escapeHtml(c.titulo) : cid}
          ${c ? `<span class="badge badge-info">${escapeHtml(c.tipo)}</span>` : ''}
        </span>
        <button class="btn btn-danger btn-sm" data-action="quitar-contenido-lista" data-id="${cid}">✕ Quitar</button>
      </div>`;
    }).join('');
  } catch (e) {
    el.innerHTML = errorBlock(e.mensaje);
  }
}

export async function agregarContenidoALista() {
  if (!listaActivaId) return;
  const idContenido = document.getElementById('lista-agregar-select').value;
  if (!idContenido) { toast('Selecciona una obra', 'error'); return; }
  try {
    await api(`/listas/${listaActivaId}/contenidos/${idContenido}`, { method: 'POST' });
    toast('Obra agregada a la lista', 'success');
    renderContenidosLista(listaActivaId);
  } catch (e) {
    toast('⚠️ ' + e.mensaje, 'error');
  }
}

async function quitarContenido(idContenido) {
  if (!listaActivaId) return;
  try {
    await api(`/listas/${listaActivaId}/contenidos/${idContenido}`, { method: 'DELETE' });
    toast('Obra removida de la lista', 'success');
    renderContenidosLista(listaActivaId);
  } catch (e) {
    toast('⚠️ ' + e.mensaje, 'error');
  }
}

// ---- Selects ----

export function initListasSelects() {
  fillSelect('l-usuario',           state.usuarios,   u => (u.idUsuario ?? (u.idUsuario ?? u.id)), u => u.nombre,  'Seleccionar usuario...');
  fillSelect('lista-agregar-select', state.contenidos, c => (c.idContenido ?? (c.idContenido ?? c.id)), c => c.titulo, 'Seleccionar obra...');
}

// ---- Event delegation ----

export function bindListasEvents() {
  document.getElementById('listas-lista').addEventListener('click', e => {
    const btn = e.target.closest('[data-action]');
    if (!btn) return;
    const id = Number(btn.dataset.id);
    if (btn.dataset.action === 'ver-lista')      verDetalle(id, btn.dataset.nombre);
    if (btn.dataset.action === 'eliminar-lista') eliminarLista(id);
  });

  document.getElementById('lista-contenidos').addEventListener('click', e => {
    const btn = e.target.closest('[data-action="quitar-contenido-lista"]');
    if (btn) quitarContenido(Number(btn.dataset.id));
  });
}
