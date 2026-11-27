import { useEffect, useState } from 'react'
import { escucharRespuestas } from '../api.js'

function claseDeEstado(status) {
  if (status >= 200 && status < 300) return 'ok'
  if (status >= 400 && status < 500) return 'cliente'
  return 'error'
}

export default function IndicadorHttp() {
  const [ultima, setUltima] = useState(null)

  useEffect(() => escucharRespuestas(setUltima), [])

  if (!ultima) return null
  return (
    <div className={`indicador-http ${claseDeEstado(ultima.status)}`} data-testid="indicador-http" title="Última respuesta de la API">
      <strong>HTTP {ultima.status || 'sin conexión'}</strong>
      <span>{ultima.ms} ms</span>
      <span className="ruta">
        {ultima.metodo} {ultima.ruta}
      </span>
      <span>v{ultima.version}</span>
    </div>
  )
}
