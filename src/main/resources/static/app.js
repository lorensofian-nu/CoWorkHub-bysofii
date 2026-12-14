const API = '';
let perfil = null;

const $ = (id) => document.getElementById(id);
const mensaje = (texto) => { $('mensaje').textContent = texto || ''; };

async function api(ruta, opciones = {}) {
  const token = localStorage.getItem('token');
  const respuesta = await fetch(API + ruta, {
    ...opciones,
    headers: {
      'Content-Type': 'application/json',
      ...(token ? { Authorization: 'Bearer ' + token } : {}),
      ...(opciones.headers || {})
    }
  });
  const cuerpo = respuesta.status === 204 ? null : await respuesta.json().catch(() => null);
  if (!respuesta.ok) {
    throw new Error((cuerpo && cuerpo.error) || ('HTTP ' + respuesta.status));
  }
  return cuerpo;
}

function rellenarSelect(id, items, etiqueta, valor) {
  $(id).innerHTML = items.map(i => `<option value="${i[valor]}">${i[etiqueta]}</option>`).join('');
}

async function cargarCatalogos() {
  const [sedes, salas, servicios] = await Promise.all([
    api('/api/sedes'), api('/api/salas'), api('/api/servicios-adicionales')
  ]);
  rellenarSelect('sede', sedes, 'name', 'id');
  rellenarSelect('sala', salas, 'name', 'id');
  $('servicio').innerHTML = '<option value="">Sin servicio</option>' +
    servicios.map(s => `<option value="${s.id}">${s.name} ($${s.unitPrice})</option>`).join('');
}

async function listarReservas() {
  const params = perfil.memberId ? `?miembroId=${perfil.memberId}` : '';
  const reservas = await api('/api/reservas' + params);
  $('reservas').innerHTML = reservas.map(r =>
    `<li>#${r.id} sala ${r.roomId} — ${r.startTime} a ${r.endTime} — ${r.status} — total $${r.totalCost}
     ${r.status === 'PENDING' || r.status === 'CONFIRMED'
       ? `<button data-cancelar="${r.id}">Cancelar</button>` : ''}</li>`).join('');
  document.querySelectorAll('[data-cancelar]').forEach(b =>
    b.addEventListener('click', async () => {
      try {
        const c = await api(`/api/reservas/${b.dataset.cancelar}/cancelar`, { method: 'POST' });
        mensaje(`Reserva cancelada. Cargo: $${c.cancellationFee}`);
        listarReservas();
      } catch (e) { mensaje(e.message); }
    }));
}

async function mostrarConsumo() {
  if (!perfil.memberId) { $('consumo').textContent = ''; return; }
  const c = await api(`/api/miembros/${perfil.memberId}/consumo`);
  $('consumo').textContent =
    `Consumo del mes: incluidas ${c.includedHours} h, usadas ${c.usedHours} h, ` +
    `restantes ${c.remainingHours} h, excedentes ${c.overageHours} h.`;
}

$('login-form').addEventListener('submit', async (ev) => {
  ev.preventDefault();
  mensaje('');
  try {
    const login = await api('/auth/login', {
      method: 'POST',
      body: JSON.stringify({ username: $('username').value, password: $('password').value })
    });
    localStorage.setItem('token', login.token);
    perfil = await api('/auth/perfil');
    $('perfil').textContent = `${perfil.username} (${perfil.role})`;
    $('login-section').hidden = true;
    $('app-section').hidden = false;
    if (perfil.memberId) $('miembro-id').value = perfil.memberId;
    await cargarCatalogos();
    await listarReservas();
    await mostrarConsumo();
  } catch (e) { mensaje(e.message); }
});

$('disponibilidad-form').addEventListener('submit', async (ev) => {
  ev.preventDefault();
  try {
    const q = new URLSearchParams({
      sedeId: $('sede').value, fecha: $('fecha').value,
      horaInicio: $('hora-inicio').value, horaFin: $('hora-fin').value
    });
    const salas = await api('/api/disponibilidad?' + q);
    $('salas-libres').innerHTML = salas.map(s =>
      `<li>${s.name} — ${s.type}, capacidad ${s.capacity}, $${s.hourlyRate}/h</li>`).join('')
      || '<li>No hay salas libres en ese horario.</li>';
  } catch (e) { mensaje(e.message); }
});

$('reserva-form').addEventListener('submit', async (ev) => {
  ev.preventDefault();
  mensaje('');
  try {
    const servicios = $('servicio').value
      ? [{ serviceId: Number($('servicio').value), quantity: Number($('cantidad-servicio').value) }]
      : [];
    const creada = await api('/api/reservas', {
      method: 'POST',
      body: JSON.stringify({
        memberId: Number($('miembro-id').value),
        roomId: Number($('sala').value),
        startTime: $('inicio').value,
        endTime: $('fin').value,
        attendees: Number($('asistentes').value),
        services
      })
    });
    mensaje(`Reserva #${creada.id} creada. Total: $${creada.totalCost}`);
    listarReservas();
  } catch (e) { mensaje(e.message); }
});

$('listar-reservas').addEventListener('click', () =>
  listarReservas().catch(e => mensaje(e.message)));
