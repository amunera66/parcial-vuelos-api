import { useEffect, useState } from 'react'
import { pedir } from '../api.js'
import { CIUDADES, ESTADOS } from '../datos.js'

const INICIAL = {
  numeroVuelo: '',
  aerolineaId: '',
  origen: 'MJC',
  destino: 'CRT',
  fechaHoraSalida: '',
  fechaHoraLlegada: '',
  terminal: 'T1',
  puertaEmbarque: '',
  estado: 'PROGRAMADO'
}

// datetime-local entrega "yyyy-MM-ddTHH:mm"; la API espera también los segundos.
const conSegundos = (valor) => (valor && valor.length === 16 ? `${valor}:00` : valor)

export default function FormVuelo({ version, onCreado }) {
  const [form, setForm] = useState(INICIAL)
  const [aerolineas, setAerolineas] = useState([])
  const [resultado, setResultado] = useState(null)
  const [enviando, setEnviando] = useState(false)

  useEffect(() => {
    pedir('/api/aerolineas?size=100&sort=nombre', { version, silencioso: true }).then((r) => {
      const lista = r.datos?._embedded?.aerolineas ?? []
      setAerolineas(lista)
      setForm((f) => (f.aerolineaId || lista.length === 0 ? f : { ...f, aerolineaId: String(lista[0].id) }))
    })
  }, [version])

  const cambiar = (campo) => (e) => setForm({ ...form, [campo]: e.target.value })

  async function enviar(e) {
    e.preventDefault()
    setEnviando(true)
    const cuerpo = {
      ...form,
      numeroVuelo: form.numeroVuelo.trim().toUpperCase(),
      aerolineaId: form.aerolineaId ? Number(form.aerolineaId) : null,
      fechaHoraSalida: conSegundos(form.fechaHoraSalida) || null,
      fechaHoraLlegada: conSegundos(form.fechaHoraLlegada) || null
    }
    const r = await pedir('/api/vuelos', { version, metodo: 'POST', cuerpo })
    setEnviando(false)
    if (r.status === 201) {
      setResultado({ tipo: 'exito', texto: `Vuelo ${r.datos.numeroVuelo} programado correctamente (id ${r.datos.id}).` })
      onCreado?.()
    } else {
      setResultado({ tipo: 'error', texto: `Error ${r.status}: ${r.datos?.mensaje ?? 'respuesta inesperada'}` })
    }
  }

  return (
    <section className="panel formulario">
      <h2>Programar vuelo</h2>
      <form onSubmit={enviar}>
        <div className="campos">
          <label>
            Número de vuelo
            <input value={form.numeroVuelo} onChange={cambiar('numeroVuelo')} placeholder="TO9310" />
          </label>
          <label>
            Aerolínea
            <select value={form.aerolineaId} onChange={cambiar('aerolineaId')}>
              {aerolineas.map((a) => (
                <option key={a.id} value={a.id}>
                  {a.nombre} ({a.codigoIata})
                </option>
              ))}
            </select>
          </label>
          <label>
            Origen
            <select value={form.origen} onChange={cambiar('origen')}>
              {Object.entries(CIUDADES).map(([codigo, ciudad]) => (
                <option key={codigo} value={codigo}>
                  {ciudad} ({codigo})
                </option>
              ))}
            </select>
          </label>
          <label>
            Destino
            <select value={form.destino} onChange={cambiar('destino')}>
              {Object.entries(CIUDADES).map(([codigo, ciudad]) => (
                <option key={codigo} value={codigo}>
                  {ciudad} ({codigo})
                </option>
              ))}
            </select>
          </label>
          <label>
            Salida
            <input type="datetime-local" value={form.fechaHoraSalida} onChange={cambiar('fechaHoraSalida')} />
          </label>
          <label>
            Llegada
            <input type="datetime-local" value={form.fechaHoraLlegada} onChange={cambiar('fechaHoraLlegada')} />
          </label>
          <label>
            Terminal
            <input value={form.terminal} onChange={cambiar('terminal')} placeholder="T1" />
          </label>
          <label>
            Puerta de embarque
            <input value={form.puertaEmbarque} onChange={cambiar('puertaEmbarque')} placeholder="A5" />
          </label>
          <label>
            Estado
            <select value={form.estado} onChange={cambiar('estado')}>
              {Object.entries(ESTADOS).map(([valor, { texto }]) => (
                <option key={valor} value={valor}>
                  {texto}
                </option>
              ))}
            </select>
          </label>
        </div>
        <button type="submit" className="primario" disabled={enviando}>
          {enviando ? 'Enviando…' : 'Programar vuelo'}
        </button>
      </form>
      {resultado && (
        <p className={`mensaje ${resultado.tipo}`} role="status" data-testid="resultado-vuelo">
          {resultado.texto}
        </p>
      )}
    </section>
  )
}
