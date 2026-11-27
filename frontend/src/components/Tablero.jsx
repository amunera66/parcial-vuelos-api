import { useEffect, useRef, useState } from 'react'
import { pedir } from '../api.js'
import { ESTADOS, formatearDuracion, formatearFecha, nombreCiudad } from '../datos.js'
import Paginacion from './Paginacion.jsx'
import FormVuelo from './FormVuelo.jsx'

function construirRuta(filtro, tamano) {
  const params = new URLSearchParams({ page: '0', size: String(tamano) })
  if (filtro.texto.trim()) params.set(filtro.tipo, filtro.texto.trim())
  return `/api/vuelos?${params}`
}

export default function Tablero({ version }) {
  const [tamano, setTamano] = useState(10)
  const [filtro, setFiltro] = useState({ tipo: 'numeroVuelo', texto: '' })
  const [borrador, setBorrador] = useState({ tipo: 'numeroVuelo', texto: '' })
  const [ruta, setRuta] = useState(() => construirRuta({ tipo: 'numeroVuelo', texto: '' }, 10))
  const [respuesta, setRespuesta] = useState(null)
  const [cargando, setCargando] = useState(true)
  const [recarga, setRecarga] = useState(0)
  const recargaSilenciosa = useRef(false)

  useEffect(() => {
    let vigente = true
    setCargando(true)
    const silencioso = recargaSilenciosa.current
    recargaSilenciosa.current = false
    pedir(ruta, { version, silencioso }).then((r) => {
      if (vigente) {
        setRespuesta(r)
        setCargando(false)
      }
    })
    return () => {
      vigente = false
    }
  }, [ruta, version, recarga])

  function buscar(e) {
    e.preventDefault()
    setFiltro(borrador)
    setRuta(construirRuta(borrador, tamano))
  }

  function limpiar() {
    const vacio = { tipo: borrador.tipo, texto: '' }
    setBorrador(vacio)
    setFiltro(vacio)
    setRuta(construirRuta(vacio, tamano))
  }

  function cambiarTamano(nuevo) {
    setTamano(nuevo)
    setRuta(construirRuta(filtro, nuevo))
  }

  const vuelos = respuesta?.datos?._embedded?.vuelos ?? []

  return (
    <div className="tablero">
      <section className="panel">
        <form className="busqueda" onSubmit={buscar}>
          <select
            value={borrador.tipo}
            onChange={(e) => setBorrador({ ...borrador, tipo: e.target.value })}
            aria-label="Buscar por"
          >
            <option value="numeroVuelo">Número de vuelo</option>
            <option value="aerolinea">Aerolínea (nombre o código)</option>
          </select>
          <input
            type="search"
            value={borrador.texto}
            placeholder={borrador.tipo === 'numeroVuelo' ? 'Ej. TO1234' : 'Ej. Rápido Ochoa o FB'}
            onChange={(e) => setBorrador({ ...borrador, texto: e.target.value })}
            aria-label="Texto de búsqueda"
          />
          <button type="submit" className="primario">
            Buscar
          </button>
          <button type="button" onClick={limpiar}>
            Ver todos
          </button>
        </form>

        {respuesta && !respuesta.ok ? (
          <p className="mensaje error">
            Error {respuesta.status}: {respuesta.datos?.mensaje ?? 'no se pudo consultar la API'}
          </p>
        ) : (
          <div className={`tabla-contenedor ${cargando ? 'cargando' : ''}`}>
            <table className="tabla-vuelos">
              <thead>
                <tr>
                  <th>Vuelo</th>
                  <th>Aerolínea</th>
                  <th>Origen</th>
                  <th>Destino</th>
                  <th>Salida</th>
                  <th>Llegada</th>
                  <th>Duración</th>
                  <th>Terminal</th>
                  <th>Puerta</th>
                  <th>Estado</th>
                </tr>
              </thead>
              <tbody>
                {vuelos.map((v) => (
                  <FilaVuelo key={v.id} vuelo={v} />
                ))}
                {!cargando && vuelos.length === 0 && (
                  <tr>
                    <td colSpan={10} className="vacio">
                      No hay vuelos que coincidan con la búsqueda.
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        )}

        {respuesta?.ok && (
          <Paginacion
            links={respuesta.datos?._links}
            pagina={respuesta.datos?.page}
            etiqueta="vuelos en total"
            tamano={tamano}
            onIr={setRuta}
            onTamano={cambiarTamano}
          />
        )}
      </section>

      <FormVuelo version={version} onCreado={() => {
          recargaSilenciosa.current = true
          setRecarga((n) => n + 1)
        }} />
    </div>
  )
}

function FilaVuelo({ vuelo }) {
  // v1 trae la aerolínea como código (texto); v2 la trae anidada con nombre y la duración.
  const anidada = typeof vuelo.aerolinea === 'object' && vuelo.aerolinea !== null
  const codigo = anidada ? vuelo.aerolinea.codigoIata : vuelo.aerolinea
  const nombre = anidada ? vuelo.aerolinea.nombre : '—'
  const estado = ESTADOS[vuelo.estado] ?? { texto: vuelo.estado, clase: 'programado' }

  return (
    <tr>
      <td className="numero">{vuelo.numeroVuelo}</td>
      <td>
        {nombre} <span className="codigo">{codigo}</span>
      </td>
      <td>
        {nombreCiudad(vuelo.origen)} <span className="codigo">{vuelo.origen}</span>
      </td>
      <td>
        {nombreCiudad(vuelo.destino)} <span className="codigo">{vuelo.destino}</span>
      </td>
      <td className="hora">{formatearFecha(vuelo.fechaHoraSalida)}</td>
      <td className="hora">{formatearFecha(vuelo.fechaHoraLlegada)}</td>
      <td>{formatearDuracion(vuelo.duracionMinutos)}</td>
      <td>{vuelo.terminal}</td>
      <td>{vuelo.puertaEmbarque}</td>
      <td>
        <span className={`estado ${estado.clase}`}>{estado.texto}</span>
      </td>
    </tr>
  )
}
