// ============================================================
// js/main.js — Punto de entrada: navegación + inicialización
// ============================================================

import { refreshState } from './state.js';

// ── Módulos de sección ──
import { cargarTodosContenidos, buscarContenidos,
         contenidosDuracionMayorPromedio, contenidosSinResenas,
         initCatalogoSelects } from './catalogo.js';

import { cargarContenidosLista, submitContenido, resetForm as resetContenidoForm,
         demoTransaccionFallida, initContenidoChecks, bindContenidosEvents } from './contenidos.js';

import { cargarGeneros, submitGenero, resetGeneroForm, bindGenerosEvents } from './generos.js';

import { cargarDirectores, submitDirector, resetDirectorForm, bindDirectoresEvents } from './directores.js';

import { cargarUsuarios, submitUsuario, resetUsuarioForm,
         cerrarUserPanel, guardarPreferencias, marcarFavorito,
         initFavoritosSelect, bindUsuariosEvents } from './usuarios.js';

import { cargarResenas, submitResena, resetResenaForm,
         initStars, initResenaSelects, bindResenaEvents } from './resenas.js';

import { cargarListas, submitLista, cerrarDetalle as cerrarListaDetalle,
         agregarContenidoALista, initListasSelects, bindListasEvents } from './listas.js';

import { cargarRanking, cargarTendencias, cargarAuditoria } from './reportes.js';

// ============================================================
// NAVEGACIÓN POR TABS
// ============================================================

const TAB_LOADERS = {
  catalogo:   async () => { initCatalogoSelects(); await cargarTodosContenidos(); },
  contenidos: async () => { initContenidoChecks(); await cargarContenidosLista(); },
  usuarios:   async () => { initFavoritosSelect(); await cargarUsuarios(); },
  resenas:    async () => { initResenaSelects();   await cargarResenas(); },
  listas:     async () => { initListasSelects();   await cargarListas(); },
  generos:    async () => { await cargarGeneros(); },
  directores: async () => { await cargarDirectores(); },
  reportes:   () => { /* carga manual via botones */ },
};

async function activarTab(tab, pushHistory = true) {
  if (!TAB_LOADERS[tab]) tab = 'catalogo';
  document.querySelectorAll('.tab-btn').forEach(b => b.classList.toggle('active', b.dataset.tab === tab));
  document.querySelectorAll('.tab-pane').forEach(p => p.classList.toggle('active', p.id === `tab-${tab}`));

  if (pushHistory && window.location.pathname !== `/${tab}`) {
    history.pushState({ tab }, '', `/${tab}`);
  }

  // Refresca el estado antes de cargar el tab (mantiene datos frescos)
  await refreshState();
  if (TAB_LOADERS[tab]) TAB_LOADERS[tab]();
}

function initNav() {
  document.querySelectorAll('.tab-btn').forEach(btn => {
    btn.addEventListener('click', () => activarTab(btn.dataset.tab, true));
  });

  window.addEventListener('popstate', () => {
    const tab = window.location.pathname.replace(/^\/+/, '') || 'catalogo';
    activarTab(tab, false);
  });
}

// ============================================================
// EXPOSICIÓN EN window (para los onclick del HTML)
// Los módulos ES no ponen nada en el scope global por sí solos;
// los exponemos aquí de forma explícita y controlada.
// ============================================================

function exposeGlobals() {
  // Catálogo
  window.buscarContenidos               = buscarContenidos;
  window.cargarTodosContenidos          = cargarTodosContenidos;
  window.contenidosDuracionMayorPromedio = contenidosDuracionMayorPromedio;
  window.contenidosSinResenas           = contenidosSinResenas;

  // Contenidos
  window.submitContenido         = submitContenido;
  window.resetContenidoForm      = resetContenidoForm;
  window.demoTransaccionFallida  = demoTransaccionFallida;

  // Géneros
  window.submitGenero    = submitGenero;
  window.resetGeneroForm = resetGeneroForm;

  // Directores
  window.submitDirector    = submitDirector;
  window.resetDirectorForm = resetDirectorForm;

  // Usuarios
  window.submitUsuario      = submitUsuario;
  window.resetUsuarioForm   = resetUsuarioForm;
  window.cerrarUserPanel    = cerrarUserPanel;
  window.guardarPreferencias = guardarPreferencias;
  window.marcarFavorito     = marcarFavorito;

  // Reseñas
  window.submitResena   = submitResena;
  window.resetResenaForm = resetResenaForm;
  window.cargarResenas  = cargarResenas;

  // Listas
  window.submitLista            = submitLista;
  window.cerrarListaDetalle     = cerrarListaDetalle;
  window.agregarContenidoALista = agregarContenidoALista;

  // Reportes
  window.cargarRanking    = cargarRanking;
  window.cargarTendencias = cargarTendencias;
  window.cargarAuditoria  = cargarAuditoria;
}

// ============================================================
// REGISTRO DE EVENT DELEGATION (una sola vez al cargar)
// ============================================================

function initEventDelegation() {
  bindContenidosEvents();
  bindGenerosEvents();
  bindDirectoresEvents();
  bindUsuariosEvents();
  bindResenaEvents();
  bindListasEvents();
  initStars();
}

// ============================================================
// ARRANQUE
// ============================================================

async function init() {
  exposeGlobals();
  initEventDelegation();
  initNav();

  // Carga inicial: detecta ruta URL o usa Catálogo por defecto
  const initialTab = window.location.pathname.replace(/^\/+/, '') || 'catalogo';
  await activarTab(initialTab, initialTab === 'catalogo' && window.location.pathname === '/');
}

init();
