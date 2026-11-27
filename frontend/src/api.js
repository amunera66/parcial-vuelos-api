// Cliente HTTP mínimo: envía siempre X-API-VERSION, mide el tiempo y avisa la última respuesta.

const oyentes = new Set()

export function escucharRespuestas(fn) {
  oyentes.add(fn)
  return () => oyentes.delete(fn)
}

// silencioso: recargas automáticas que no deben tapar en el indicador la respuesta que vio el usuario.
export async function pedir(ruta, { version, metodo = 'GET', cuerpo, silencioso = false } = {}) {
  const headers = { 'X-API-VERSION': version, Accept: 'application/hal+json, application/json' }
  if (cuerpo !== undefined) headers['Content-Type'] = 'application/json'

  const inicio = performance.now()
  let status = 0
  let datos = null
  try {
    const resp = await fetch(ruta, {
      method: metodo,
      headers,
      body: cuerpo !== undefined ? JSON.stringify(cuerpo) : undefined
    })
    status = resp.status
    const texto = await resp.text()
    try {
      datos = texto ? JSON.parse(texto) : null
    } catch {
      datos = { mensaje: texto }
    }
  } catch (error) {
    datos = { mensaje: 'No se pudo conectar con la API: ' + error.message }
  }
  const ms = Math.round(performance.now() - inicio)
  if (!silencioso) oyentes.forEach((fn) => fn({ status, ms, metodo, ruta, version }))
  return { status, ok: status >= 200 && status < 300, datos }
}

// Los enlaces HATEOAS vienen absolutos (http://host/api/...); se usan como ruta relativa
// para que siempre pasen por el proxy del frontend.
export function rutaRelativa(href) {
  const url = new URL(href, window.location.origin)
  return url.pathname + url.search
}
