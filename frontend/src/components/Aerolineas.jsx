import { useEffect, useRef, useState } from 'react'
import { pedir } from '../api.js'
import Paginacion from './Paginacion.jsx'

const rutaInicial = (tamano) => `/api/aerolineas?page=0&size=${tamano}`
const VACIO = { codigoIata: '', nombre: '', pais: 'Colombia' }

export default function Aerolineas({ version }) {
  const [tamano, setTamano] = useState(10)
  const [ruta, setRuta] = useState(rutaInicial(10))
  const [respuesta, setRespuesta] = useState(null)
  const [recarga, setRecarga] = useState(0)
  const [form, setForm] = useState(VACIO)
  const [resultado, setResultado] = useState(null)
  const recargaSilenciosa = useRef(false)

  useEffect(() => {
    let vigente = true
    const silencioso = recargaSilenciosa.current
    recargaSilenciosa.current = false
    pedir(ruta, { version, silencioso }).then((r) => vigente && setRespuesta(r))
    return () => {
      vigente = false
    }
  }, [ruta, version, recarga])

  async function registrar(e) {
    e.preventDefault()
    const cuerpo = { ...form, codigoIata: form.codigoIata.trim().toUpperCase() }
    const r = await pedir('/api/aerolineas', { version, metodo: 'POST', cuerpo })
    if (r.status === 201) {
      setResultado({ tipo: 'exito', texto: `Aerolínea ${r.datos.nombre} (${r.datos.codigoIata}) registrada con id ${r.datos.id}.` })
      setForm(VACIO)
      recargaSilenciosa.current = true
      setRecarga((n) => n + 1)
    } else {
      setResultado({ tipo: 'error', texto: `Error ${r.status}: ${r.datos?.mensaje ?? 'respuesta inesperada'}` })
    }
  }

  const lista = respuesta?.datos?._embedded?.aerolineas ?? []
  const cambiar = (campo) => (e) => setForm({ ...form, [campo]: e.target.value })

  return (
    <div className="tablero">
      <section className="panel">
        <h2>Aerolíneas</h2>
        {respuesta && !respuesta.ok ? (
          <p className="mensaje error">
            Error {respuesta.status}: {respuesta.datos?.mensaje}
          </p>
        ) : (
          <div className="tabla-contenedor">
            <table className="tabla-vuelos">
              <thead>
                <tr>
                  <th>Id</th>
                  <th>Código</th>
                  <th>Nombre</th>
                  <th>País</th>
                </tr>
              </thead>
              <tbody>
                {lista.map((a) => (
                  <tr key={a.id}>
                    <td>{a.id}</td>
                    <td className="numero">{a.codigoIata}</td>
                    <td>{a.nombre}</td>
                    <td>{a.pais}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
        {respuesta?.ok && (
          <Paginacion
            links={respuesta.datos?._links}
            pagina={respuesta.datos?.page}
            etiqueta="aerolíneas en total"
            tamano={tamano}
            onIr={setRuta}
            onTamano={(t) => {
              setTamano(t)
              setRuta(rutaInicial(t))
            }}
          />
        )}
      </section>

      <section className="panel formulario">
        <h2>Registrar aerolínea</h2>
        <form onSubmit={registrar}>
          <div className="campos">
            <label>
              Código IATA (2 caracteres)
              <input value={form.codigoIata} maxLength={2} onChange={cambiar('codigoIata')} placeholder="CO" />
            </label>
            <label>
              Nombre
              <input value={form.nombre} onChange={cambiar('nombre')} placeholder="Coonorte" />
            </label>
            <label>
              País
              <input value={form.pais} onChange={cambiar('pais')} />
            </label>
          </div>
          <button type="submit" className="primario">
            Registrar aerolínea
          </button>
        </form>
        {resultado && (
          <p className={`mensaje ${resultado.tipo}`} role="status" data-testid="resultado-aerolinea">
            {resultado.texto}
          </p>
        )}
      </section>
    </div>
  )
}
