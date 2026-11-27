import { rutaRelativa } from '../api.js'

const TAMANOS = [5, 10, 20, 50]

// Usa los enlaces HATEOAS (_links.first/prev/next/last) que devuelve la API.
export default function Paginacion({ links = {}, pagina, etiqueta, tamano, onIr, onTamano }) {
  const total = pagina?.totalElements ?? 0
  const totalPaginas = Math.max(pagina?.totalPages ?? 1, 1)
  const actual = (pagina?.number ?? 0) + 1

  const boton = (rel, texto) => (
    <button type="button" disabled={!links[rel]} onClick={() => onIr(rutaRelativa(links[rel].href))}>
      {texto}
    </button>
  )

  return (
    <div className="paginacion">
      <div className="botones">
        {boton('first', '« Primera')}
        {boton('prev', '‹ Anterior')}
        <span className="pagina-actual">
          Página {actual} de {totalPaginas}
        </span>
        {boton('next', 'Siguiente ›')}
        {boton('last', 'Última »')}
      </div>
      <div className="info">
        <span>
          {total} {etiqueta}
        </span>
        <label>
          Por página
          <select value={tamano} onChange={(e) => onTamano(Number(e.target.value))}>
            {TAMANOS.map((t) => (
              <option key={t} value={t}>
                {t}
              </option>
            ))}
          </select>
        </label>
      </div>
    </div>
  )
}
