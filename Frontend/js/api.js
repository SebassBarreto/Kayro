// ============================================================
// js/api.js — HTTP client centralizado
// ============================================================

export const BASE_URL = 'http://localhost:8080';

/**
 * Extrae el mensaje de error legible de la respuesta del backend.
 * El backend siempre devuelve { mensaje, status, error, timestamp }.
 */
async function extractError(res) {
  try {
    const data = await res.json();
    return data.mensaje || data.error || `Error ${res.status}`;
  } catch {
    return `Error ${res.status}`;
  }
}

/**
 * Wrapper de fetch: lanza { status, mensaje } si la respuesta no es 2xx.
 * @param {string} path   - Ruta relativa, ej: '/contenidos'
 * @param {RequestInit} options
 * @returns {Promise<any>} JSON parseado, o null para 204 No Content
 */
export async function api(path, options = {}) {
  const url = `${BASE_URL}${path}`;
  const headers = {
    'Content-Type': 'application/json',
    ...(options.headers ?? {}),
  };

  const res = await fetch(url, { ...options, headers });

  if (!res.ok) {
    const mensaje = await extractError(res);
    throw { status: res.status, mensaje };
  }

  if (res.status === 204) return null;

  try {
    return await res.json();
  } catch {
    return null;
  }
}
