import { useEffect, useState } from 'react'
import Tablero from './components/Tablero.jsx'
import Aerolineas from './components/Aerolineas.jsx'
import IndicadorHttp from './components/IndicadorHttp.jsx'

const PAGINAS = [
  { ruta: '/', titulo: 'Tablero de vuelos' },
  { ruta: '/aerolineas', titulo: 'Aerolíneas' }
]

export default function App() {
  const [ruta, setRuta] = useState(window.location.pathname)
  const [version, setVersion] = useState(() => localStorage.getItem('x-api-version') ?? '2')

  useEffect(() => {
    const alVolver = () => setRuta(window.location.pathname)
    window.addEventListener('popstate', alVolver)
    return () => window.removeEventListener('popstate', alVolver)
  }, [])

  useEffect(() => {
    localStorage.setItem('x-api-version', version)
  }, [version])

  function navegar(evento, destino) {
    evento.preventDefault()
    if (destino !== ruta) {
      window.history.pushState(null, '', destino)
      setRuta(destino)
    }
  }

  return (
    <div className="app">
      <header className="encabezado">
        <div className="marca">
          <img src="/avion.svg" alt="" width="40" height="40" />
          <div>
            <h1>Aeropuerto Internacional María José Córdova (MJC)</h1>
            <p>Información de vuelos en tiempo real</p>
          </div>
        </div>
        <div className="controles-globales">
          <nav>
            {PAGINAS.map((p) => (
              <a
                key={p.ruta}
                href={p.ruta}
                className={ruta === p.ruta ? 'activo' : ''}
                onClick={(e) => navegar(e, p.ruta)}
              >
                {p.titulo}
              </a>
            ))}
          </nav>
          <label className="selector-version">
            Versión API
            <select value={version} onChange={(e) => setVersion(e.target.value)} aria-label="Versión de la API">
              <option value="1">v1</option>
              <option value="2">v2</option>
            </select>
          </label>
        </div>
      </header>

      <main>{ruta === '/aerolineas' ? <Aerolineas version={version} /> : <Tablero version={version} />}</main>

      <IndicadorHttp />
    </div>
  )
}
