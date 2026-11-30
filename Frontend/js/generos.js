// ============================================================
// js/generos.js — Sección: Géneros (CRUD)
// ============================================================

import { api } from './api.js';
import { toast, loading, empty, errorBlock, escapeHtml, prependError } from './utils.js';
import { state } from './state.js';

export async function cargarGeneros() {
  const el = document.getElementById('generos-lista');
  el.innerHTML = loading();
  try {
    const data = await api('/generos');
    state.generos = data;
    el.innerHTML = data.length ? tablaGeneros(data) : empty('No hay géneros.');
  } catch (e) {
    el.innerHTML = errorBlock(e.mensaje);
  }
}

function tablaGeneros(data) {
  return `<div class="table-wrap"><table>
    <thead><tr><th>ID</th><th>Nombre</th><th>Acciones</th></tr></thead>
    <tbody>
      ${data.map(g => `<tr>
        <td>${(g.idGenero ?? g.id)}</td>
        <td>${escapeHtml(g.nombreGenero)}</td>
        <td><div class="td-actions">
          <button class="btn btn-secondary btn-sm" data-action="editar-genero"   data-id="${(g.idGenero ?? g.id)}" data-nombre="${escapeHtml(g.nombreGenero)}">✏️</button>
          <button class="btn btn-danger btn-sm"    data-action="eliminar-genero" data-id="${(g.idGenero ?? g.id)}">🗑</button>
        </div></td>
      </tr>`).join('')}
    </tbody>
  </table></div>`;
}

export async function submitGenero() {
  const id     = document.getElementById('genero-id').value;
  const nombre = document.getElementById('g-nombre').value.trim();
  if (!nombre) { toast('El nombre del género es obligatorio', 'error'); return; }
  const body   = JSON.stringify({ nombreGenero: nombre });
  try {
    if (id) {
      await api(`/generos/${id}`, { method: 'PUT', body });
      toast('Género actualizado', 'success');
    } else {
      await api('/generos', { method: 'POST', body });
      toast('Género creado', 'success');
    }
    resetGeneroForm();
    cargarGeneros();
  } catch (e) {
    toast('⚠️ ' + e.mensaje, 'error');
    prependError(document.getElementById('generos-lista'), e.mensaje);
  }
}

function editarGenero(id, nombre) {
  document.getElementById('genero-id').value = id;
  document.getElementById('g-nombre').value  = nombre;
  document.getElementById('form-genero-title').textContent = `Editar Género #${id}`;
}

async function eliminarGenero(id) {
  if (!confirm(`¿Eliminar género #${id}?`)) return;
  try {
    await api(`/generos/${id}`, { method: 'DELETE' });
    toast('Género eliminado', 'success');
    cargarGeneros();
  } catch (e) {
    toast('⚠️ ' + e.mensaje, 'error', 7000);
    prependError(document.getElementById('generos-lista'), e.mensaje);
  }
}

export function resetGeneroForm() {
  document.getElementById('genero-id').value = '';
  document.getElementById('g-nombre').value  = '';
  document.getElementById('form-genero-title').textContent = 'Nuevo Género';
}

export function bindGenerosEvents() {
  document.getElementById('generos-lista').addEventListener('click', e => {
    const btn = e.target.closest('[data-action]');
    if (!btn) return;
    const id = Number(btn.dataset.id);
    if (btn.dataset.action === 'editar-genero')   editarGenero(id, btn.dataset.nombre);
    if (btn.dataset.action === 'eliminar-genero') eliminarGenero(id);
  });
}
