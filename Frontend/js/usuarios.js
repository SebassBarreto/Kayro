// ============================================================
// js/usuarios.js — Sección: Usuarios (CRUD + preferencias + favoritos)
// ============================================================

import { api } from './api.js';
import { toast, loading, empty, errorBlock, escapeHtml, prependError } from './utils.js';
import { state, renderChecks, getChecked, setChecked, fillSelect, findContenido } from './state.js';

// ID del usuario cuyo panel está abierto
let usuarioActivoId = null;

// ---- Lista principal ----

export async function cargarUsuarios() {
  const el = document.getElementById('usuarios-lista');
  el.innerHTML = loading();
  try {
    const data = await api('/usuarios');
    state.usuarios = data;
    el.innerHTML = data.length ? tablaUsuarios(data) : empty('No hay usuarios.');
  } catch (e) {
    el.innerHTML = errorBlock(e.mensaje);
  }
}

function tablaUsuarios(data) {
  return `<div class="table-wrap"><table>
    <thead><tr><th>ID</th><th>Nombre</th><th>Correo</th><th>Acciones</th></tr></thead>
    <tbody>
      ${data.map(u => `<tr>
        <td>${(u.idUsuario ?? (u.idUsuario ?? u.id))}</td>
        <td><strong>${escapeHtml(u.nombre)}</strong></td>
        <td>${escapeHtml(u.correoElectronico)}</td>
        <td><div class="td-actions">
          <button class="btn btn-info btn-sm"      data-action="panel-usuario"    data-id="${(u.idUsuario ?? (u.idUsuario ?? u.id))}">🎛 Panel</button>
          <button class="btn btn-secondary btn-sm" data-action="editar-usuario"   data-id="${(u.idUsuario ?? (u.idUsuario ?? u.id))}">✏️</button>
          <button class="btn btn-danger btn-sm"    data-action="eliminar-usuario" data-id="${(u.idUsuario ?? (u.idUsuario ?? u.id))}">🗑</button>
        </div></td>
      </tr>`).join('')}
    </tbody>
  </table></div>`;
}

// ---- Formulario ----

export async function submitUsuario() {
  const id         = document.getElementById('usuario-id').value;
  const nombre     = document.getElementById('u-nombre').value.trim();
  const correo     = document.getElementById('u-correo').value.trim();
  const contrasena = document.getElementById('u-contrasena').value;

  if (!nombre || !correo) { toast('Nombre y correo son obligatorios', 'error'); return; }

  const body = { nombre, correoElectronico: correo };
  if (contrasena) body.contrasena = contrasena;

  try {
    if (id) {
      await api(`/usuarios/${id}`, { method: 'PUT', body: JSON.stringify(body) });
      toast('Usuario actualizado', 'success');
    } else {
      if (!contrasena) { toast('La contraseña es obligatoria al crear', 'error'); return; }
      await api('/usuarios', { method: 'POST', body: JSON.stringify(body) });
      toast('Usuario creado', 'success');
    }
    resetUsuarioForm();
    cargarUsuarios();
  } catch (e) {
    toast('⚠️ ' + e.mensaje, 'error');
    prependError(document.getElementById('usuarios-lista'), e.mensaje);
  }
}

function editarUsuario(id) {
  const u = state.usuarios.find(x => (x.idUsuario ?? (x.idUsuario ?? x.id)) === id);
  if (!u) return;
  document.getElementById('usuario-id').value    = (u.idUsuario ?? (u.idUsuario ?? u.id));
  document.getElementById('u-nombre').value      = u.nombre ?? '';
  document.getElementById('u-correo').value      = u.correoElectronico ?? '';
  document.getElementById('u-contrasena').value  = '';
  document.getElementById('form-usuario-title').textContent = `Editar Usuario #${id}`;
}

async function eliminarUsuario(id) {
  if (!confirm(`¿Eliminar usuario #${id}?`)) return;
  try {
    await api(`/usuarios/${id}`, { method: 'DELETE' });
    toast('Usuario eliminado', 'success');
    cargarUsuarios();
  } catch (e) {
    toast('⚠️ ' + e.mensaje, 'error', 7000);
    prependError(document.getElementById('usuarios-lista'), e.mensaje);
  }
}

export function resetUsuarioForm() {
  ['usuario-id','u-nombre','u-correo','u-contrasena'].forEach(id => {
    document.getElementById(id).value = '';
  });
  document.getElementById('form-usuario-title').textContent = 'Crear Usuario';
}

// ---- Panel: preferencias de géneros ----

async function abrirUserPanel(id) {
  usuarioActivoId = id;
  const u = state.usuarios.find(x => (x.idUsuario ?? (x.idUsuario ?? x.id)) === id) ?? { nombre: `#${id}` };
  document.getElementById('user-panel-title').textContent = `Panel de ${u.nombre}`;
  document.getElementById('usuario-panel').classList.remove('hidden');

  renderChecks('u-generos-checks', state.generos, 'ug', g => (g.idGenero ?? (g.idGenero ?? g.id)), g => g.nombreGenero);

  try {
    const ids = await api(`/usuarios/${id}/generos`);
    setChecked('u-generos-checks', ids);
  } catch {
    setChecked('u-generos-checks', []);
  }

  await renderFavoritos(id);
  document.getElementById('usuario-panel').scrollIntoView({ behavior: 'smooth' });
}

export function cerrarUserPanel() {
  document.getElementById('usuario-panel').classList.add('hidden');
  usuarioActivoId = null;
}

export async function guardarPreferencias() {
  if (!usuarioActivoId) return;
  const ids = getChecked('u-generos-checks');
  try {
    await api(`/usuarios/${usuarioActivoId}/generos`, { method: 'PUT', body: JSON.stringify(ids) });
    toast('Preferencias guardadas ✅', 'success');
  } catch (e) {
    toast('⚠️ ' + e.mensaje, 'error');
  }
}

// ---- Panel: favoritos ----

async function renderFavoritos(id) {
  const el = document.getElementById('u-favoritos-lista');
  el.innerHTML = loading();
  try {
    const favs = await api(`/usuarios/${id}/favoritos`);
    if (!favs.length) { el.innerHTML = empty('Sin favoritos.'); return; }
    el.innerHTML = favs.map(f => {
      const c = findContenido(f.idContenido);
      const titulo = c ? c.titulo : `Contenido #${f.idContenido}`;
      const tipo   = c ? `<span class="badge badge-info">${escapeHtml(c.tipo)}</span>` : '';
      return `<div class="fav-row">
        <span>${escapeHtml(titulo)} ${tipo}</span>
        <button class="btn btn-danger btn-sm" data-action="desmarcar-favorito" data-id="${f.idContenido}">✕</button>
      </div>`;
    }).join('');
  } catch (e) {
    el.innerHTML = errorBlock(e.mensaje);
  }
}

export async function marcarFavorito() {
  if (!usuarioActivoId) return;
  const idContenido = document.getElementById('u-favorito-select').value;
  if (!idContenido) { toast('Selecciona una obra', 'error'); return; }
  try {
    await api(`/usuarios/${usuarioActivoId}/favoritos/${idContenido}`, { method: 'POST' });
    toast('Marcado como favorito ❤️', 'success');
    renderFavoritos(usuarioActivoId);
  } catch (e) {
    toast('⚠️ ' + e.mensaje, 'error');
  }
}

async function desmarcarFavorito(idContenido) {
  if (!usuarioActivoId) return;
  try {
    await api(`/usuarios/${usuarioActivoId}/favoritos/${idContenido}`, { method: 'DELETE' });
    toast('Eliminado de favoritos', 'success');
    renderFavoritos(usuarioActivoId);
  } catch (e) {
    toast('⚠️ ' + e.mensaje, 'error');
  }
}

// ---- Init del select de favoritos ----

export function initFavoritosSelect() {
  fillSelect(
    'u-favorito-select',
    state.contenidos,
    c => (c.idContenido ?? (c.idContenido ?? c.id)),
    c => c.titulo,
    'Seleccionar obra...'
  );
}

// ---- Event delegation ----

export function bindUsuariosEvents() {
  document.getElementById('usuarios-lista').addEventListener('click', e => {
    const btn = e.target.closest('[data-action]');
    if (!btn) return;
    const id = Number(btn.dataset.id);
    if (btn.dataset.action === 'panel-usuario')    abrirUserPanel(id);
    if (btn.dataset.action === 'editar-usuario')   editarUsuario(id);
    if (btn.dataset.action === 'eliminar-usuario') eliminarUsuario(id);
  });

  // Favoritos dentro del panel
  document.getElementById('u-favoritos-lista').addEventListener('click', e => {
    const btn = e.target.closest('[data-action="desmarcar-favorito"]');
    if (btn) desmarcarFavorito(Number(btn.dataset.id));
  });
}
