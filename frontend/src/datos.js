// Diccionario código → ciudad (los códigos son inventados para el ejercicio).
export const CIUDADES = {
  MJC: 'María José Córdova',
  CRT: 'Cereté',
  SNT: 'El Santuario',
  CLD: 'Caldas',
  SHG: 'Sahagún',
  LRC: 'Lorica',
  YRM: 'Yarumal',
  PBR: 'Puerto Berrío',
  SNS: 'Sonsón'
}

export const ESTADOS = {
  PROGRAMADO: { texto: 'Programado', clase: 'programado' },
  EN_HORARIO: { texto: 'En horario', clase: 'en-horario' },
  RETRASADO: { texto: 'Retrasado', clase: 'retrasado' },
  ABORDANDO: { texto: 'Abordando', clase: 'abordando' },
  DESPEGADO: { texto: 'Despegó', clase: 'despegado' },
  ATERRIZADO: { texto: 'Aterrizó', clase: 'aterrizado' },
  CANCELADO: { texto: 'Cancelado', clase: 'cancelado' }
}

export function nombreCiudad(codigo) {
  return CIUDADES[codigo] ?? codigo
}

const formatoFecha = new Intl.DateTimeFormat('es-CO', {
  day: '2-digit',
  month: 'short',
  hour: '2-digit',
  minute: '2-digit',
  hour12: false
})

export function formatearFecha(iso) {
  if (!iso) return '—'
  const fecha = new Date(iso)
  return Number.isNaN(fecha.getTime()) ? iso : formatoFecha.format(fecha)
}

export function formatearDuracion(minutos) {
  if (minutos === undefined || minutos === null) return '—'
  const h = Math.floor(minutos / 60)
  const m = minutos % 60
  return h > 0 ? `${h} h ${String(m).padStart(2, '0')} min` : `${m} min`
}
