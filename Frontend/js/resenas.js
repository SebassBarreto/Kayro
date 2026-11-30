// ============================================================
// js/resenas.js — Sección: Reseñas (CRUD + estrellas interactivas)
// ============================================================

import { api } from './api.js';
import { toast, loading, empty, errorBlock, escapeHtml, starsHtml, prependError } from './utils.js';
import { state, fillSelect, findUsuario, findContenido } from './state.js';

// ---- Lista ----

export async function cargarResenas() {
  const el = document.getElementById('resenas-lista');
  el.innerHTML = loading();
  const filtroContenido = document.getElementById('filtro-resena-contenido').value;
  try {
    let data = await api('/resenas');
    if (filtroContenido) data = data.filter(r => r.idContenido == filtroContenido);
    el.innerHTML = data.length ? tablaResenas(data) : empty('No hay reseñas.');
  } catch (e) {
    el.innerHTML = errorBlock(e.mensaje);
  }
}

function tablaResenas(data) {
  return `<div class="table-wrap"><table>
    <thead><tr>
      <th>ID</th><th>Usuario</th><th>Contenido</th><th>Cal.</th><th>Comentario</th><th>Acciones</th>
    </tr></thead>
    <tbody>
      ${data.map(r => {
        const u = findUsuario(r.idUsuario);
        const c = findContenido(r.idContenido);
        return `<tr>
          <td>${(r.idResena ?? (r.idResena ?? r.id))}</td>
          <td>${escapeHtml(u?.nombre ?? r.idUsuario)}</td>
          <td>${escapeHtml(c?.titulo ?? r.idContenido)}</td>
          <td>${starsHtml(r.calificacion)}</td>
          <td><div class="synopsis-clip" title="${escapeHtml(r.comentario)}">${escapeHtml(r.comentario) || '—'}</div></td>
          <td><div class="td-actions">
            <button class="btn btn-secondary btn-sm"
              data-action="editar-resena"
              data-id="${(r.idResena ?? (r.idResena ?? r.id))}"
              data-cal="${r.calificacion}"
              data-com="${escapeHtml(r.comentario ?? '')}">✏️</button>
            <button class="btn btn-danger btn-sm" data-action="eliminar-resena" data-id="${(r.idResena ?? (r.idResena ?? r.id))}">🗑</button>
          </div></td>
        </tr>`;
      }).join('')}
    </tbody>
  </table></div>`;
}

// ---- Formulario ----

export async function submitResena() {
  const id           = document.getElementById('resena-id').value;
  const idUsuario    = document.getElementById('r-usuario').value;
  const idContenido  = document.getElementById('r-contenido').value;
  const calificacion = Number(document.getElementById('r-calificacion').value);
  const comentario   = document.getElementById('r-comentario').value.trim();

  if (!id && (!idUsuario || !idContenido)) {
    toast('Selecciona usuario y contenido', 'error'); return;
  }
  if (!calificacion) {
    toast('Selecciona una calificación (1–5 estrellas)', 'error'); return;
  }

  try {
    if (id) {
      await api(`/resenas/${id}`, { method: 'PUT', body: JSON.stringify({ calificacion, comentario }) });
      toast('Reseña actualizada', 'success');
    } else {
      await api('/resenas', { method: 'POST', body: JSON.stringify({
        idUsuario: Number(idUsuario), idContenido: Number(idContenido), calificacion, comentario,
      }) });
      toast('Reseña publicada ✅', 'success');
    }
    resetResenaForm();
    cargarResenas();
  } catch (e) {
    toast('⚠️ ' + e.mensaje, 'error', 7000);
    prependError(document.getElementById('resenas-lista'), e.mensaje);
  }
}

function editarResena(id, calificacion, comentario) {
  document.getElementById('resena-id').value      = id;
  document.getElementById('r-calificacion').value = calificacion;
  document.getElementById('r-comentario').value   = comentario;
  pintarEstrellas(calificacion);
  document.getElementById('form-resena-title').textContent = `Editar Reseña #${id}`;
}

async function eliminarResena(id) {
  if (!confirm(`¿Eliminar reseña #${id}? Se registrará en la auditoría (F3).`)) return;
  try {
    await api(`/resenas/${id}`, { method: 'DELETE' });
    toast(`Reseña #${id} eliminada y registrada en auditoría ✅`, 'success', 7000);
    cargarResenas();
  } catch (e) {
    toast('⚠️ ' + e.mensaje, 'error', 7000);
    prependError(document.getElementById('resenas-lista'), e.mensaje);
  }
}

export function resetResenaForm() {
  document.getElementById('resena-id').value      = '';
  document.getElementById('r-calificacion').value = '0';
  document.getElementById('r-comentario').value   = '';
  pintarEstrellas(0);
  document.getElementById('form-resena-title').textContent = 'Nueva Reseña';
}

// ---- Estrellas interactivas ----

function pintarEstrellas(val) {
  document.querySelectorAll('.star').forEach(s => {
    s.classList.toggle('active', Number(s.dataset.val) <= val);
  });
}

export function initStars() {
  const container = document.getElementById('star-rating');
  container.addEventListener('click', e => {
    if (!e.target.classList.contains('star')) return;
    const val = Number(e.target.dataset.val);
    document.getElementById('r-calificacion').value = val;
    pintarEstrellas(val);
  });
  container.addEventListener('mouseover', e => {
    if (!e.target.classList.contains('star')) return;
    const val = Number(e.target.dataset.val);
    document.querySelectorAll('.star').forEach(s => {
      s.classList.toggle('hover', Number(s.dataset.val) <= val);
    });
  });
  container.addEventListener('mouseleave', () => {
    document.querySelectorAll('.star').forEach(s => s.classList.remove('hover'));
  });
}

// ---- Selects ----

export function initResenaSelects() {
  fillSelect('r-usuario',               state.usuarios,   u => (u.idUsuario ?? (u.idUsuario ?? u.id)), u => u.nombre,  'Seleccionar usuario...');
  fillSelect('r-contenido',             state.contenidos, c => (c.idContenido ?? (c.idContenido ?? c.id)), c => c.titulo,  'Seleccionar contenido...');
  fillSelect('filtro-resena-contenido', state.contenidos, c => (c.idContenido ?? (c.idContenido ?? c.id)), c => c.titulo,  'Todas las reseñas');
}

// ---- Event delegation ----

export function bindResenaEvents() {
  document.getElementById('resenas-lista').addEventListener('click', e => {
    const btn = e.target.closest('[data-action]');
    if (!btn) return;
    const id = Number(btn.dataset.id);
    if (btn.dataset.action === 'editar-resena')
      editarResena(id, Number(btn.dataset.cal), btn.dataset.com);
    if (btn.dataset.action === 'eliminar-resena')
      eliminarResena(id);
  });
}
