// ============================================================
// js/directores.js — Sección: Directores (CRUD)
// ============================================================

import { api } from './api.js';
import { toast, loading, empty, errorBlock, escapeHtml, prependError } from './utils.js';
import { state } from './state.js';

export async function cargarDirectores() {
  const el = document.getElementById('directores-lista');
  el.innerHTML = loading();
  try {
    const data = await api('/directores');
    state.directores = data;
    el.innerHTML = data.length ? tablaDirectores(data) : empty('No hay directores.');
  } catch (e) {
    el.innerHTML = errorBlock(e.mensaje);
  }
}

function tablaDirectores(data) {
  return `<div class="table-wrap"><table>
    <thead><tr><th>ID</th><th>Nombre</th><th>Acciones</th></tr></thead>
    <tbody>
      ${data.map(d => `<tr>
        <td>${(d.idDirector ?? d.id)}</td>
        <td>${escapeHtml(d.nombreDirector)}</td>
        <td><div class="td-actions">
          <button class="btn btn-secondary btn-sm" data-action="editar-director"   data-id="${(d.idDirector ?? d.id)}" data-nombre="${escapeHtml(d.nombreDirector)}">✏️</button>
          <button class="btn btn-danger btn-sm"    data-action="eliminar-director" data-id="${(d.idDirector ?? d.id)}">🗑</button>
        </div></td>
      </tr>`).join('')}
    </tbody>
  </table></div>`;
}

export async function submitDirector() {
  const id     = document.getElementById('director-id').value;
  const nombre = document.getElementById('d-nombre').value.trim();
  if (!nombre) { toast('El nombre del director es obligatorio', 'error'); return; }
  const body   = JSON.stringify({ nombreDirector: nombre });
  try {
    if (id) {
      await api(`/directores/${id}`, { method: 'PUT', body });
      toast('Director actualizado', 'success');
    } else {
      await api('/directores', { method: 'POST', body });
      toast('Director creado', 'success');
    }
    resetDirectorForm();
    cargarDirectores();
  } catch (e) {
    toast('⚠️ ' + e.mensaje, 'error');
    prependError(document.getElementById('directores-lista'), e.mensaje);
  }
}

function editarDirector(id, nombre) {
  document.getElementById('director-id').value = id;
  document.getElementById('d-nombre').value    = nombre;
  document.getElementById('form-director-title').textContent = `Editar Director #${id}`;
}

async function eliminarDirector(id) {
  if (!confirm(`¿Eliminar director #${id}?`)) return;
  try {
    await api(`/directores/${id}`, { method: 'DELETE' });
    toast('Director eliminado', 'success');
    cargarDirectores();
  } catch (e) {
    toast('⚠️ ' + e.mensaje, 'error', 7000);
    prependError(document.getElementById('directores-lista'), e.mensaje);
  }
}

export function resetDirectorForm() {
  document.getElementById('director-id').value = '';
  document.getElementById('d-nombre').value    = '';
  document.getElementById('form-director-title').textContent = 'Nuevo Director';
}

export function bindDirectoresEvents() {
  document.getElementById('directores-lista').addEventListener('click', e => {
    const btn = e.target.closest('[data-action]');
    if (!btn) return;
    const id = Number(btn.dataset.id);
    if (btn.dataset.action === 'editar-director')   editarDirector(id, btn.dataset.nombre);
    if (btn.dataset.action === 'eliminar-director') eliminarDirector(id);
  });
}
