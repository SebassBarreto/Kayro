// ============================================================
// js/reportes.js — Sección: Reportes
// ============================================================

import { api } from './api.js';
import { toast, loading, empty, errorBlock, escapeHtml, starsHtml, genericTable } from './utils.js';

// ---- Ranking ----

export async function cargarRanking() {
  const limite = document.getElementById('ranking-limite').value || 10;
  const el = document.getElementById('ranking-tabla');
  el.innerHTML = loading();
  try {
    const data = await api(`/reportes/ranking?limite=${limite}`);
    if (!data?.length) { el.innerHTML = empty('Sin datos.'); return; }
    const cols = Object.keys(data[0]);
    el.innerHTML = `<div class="table-wrap"><table>
      <thead><tr>
        <th>#</th>
        ${cols.map(c => `<th>${escapeHtml(c)}</th>`).join('')}
      </tr></thead>
      <tbody>
        ${data.map((row, i) => `<tr>
          <td><strong>#${i + 1}</strong></td>
          ${cols.map(c => {
            const val = row[c];
            if (typeof val === 'number' && c.toLowerCase().includes('cal'))
              return `<td>${starsHtml(Math.round(val))} <small style="color:var(--muted)">(${val})</small></td>`;
            return `<td>${escapeHtml(String(val ?? '—'))}</td>`;
          }).join('')}
        </tr>`).join('')}
      </tbody>
    </table></div>`;
  } catch (e) {
    el.innerHTML = errorBlock(e.mensaje);
  }
}

// ---- Tendencias ----

function formatMes(val) {
  if (!val) return val;
  const match = String(val).match(/^(\d{4})-(\d{2})/);
  if (!match) return val;
  const date = new Date(Number(match[1]), Number(match[2]) - 1, 1);
  return date.toLocaleDateString('es-ES', { month: 'long', year: 'numeric' });
}

export async function cargarTendencias() {
  const desde = document.getElementById('tend-desde').value;
  const hasta = document.getElementById('tend-hasta').value;
  const el    = document.getElementById('tendencias-tabla');

  if (!desde || !hasta) { toast('Selecciona fecha de inicio y fin', 'error'); return; }
  el.innerHTML = loading();
  try {
    const data = await api(`/reportes/tendencias?desde=${desde}&hasta=${hasta}`);
    const formatted = data?.map(r => ({ ...r, mes: formatMes(r.mes) }));
    el.innerHTML = formatted?.length ? genericTable(formatted) : empty('Sin datos en ese rango.');
  } catch (e) {
    el.innerHTML = errorBlock(e.mensaje);
  }
}

// ---- Auditoría ----

export async function cargarAuditoria() {
  const el = document.getElementById('auditoria-tabla');
  el.innerHTML = loading();
  try {
    const data = await api('/reportes/auditoria');
    el.innerHTML = data?.length ? genericTable(data) : empty('No hay registros de auditoría.');
  } catch (e) {
    el.innerHTML = errorBlock(e.mensaje);
  }
}
