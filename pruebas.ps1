# Pruebas de la Vuelos API con curl.exe (requiere el stack arriba: docker compose up -d --build)
# Cada respuesta (encabezados + cuerpo + codigo HTTP) queda en evidencias\respuestas\NN-nombre.txt
$ErrorActionPreference = 'Stop'
$Base = 'http://localhost:8080'
$Raiz = $PSScriptRoot
$Dir = Join-Path $Raiz 'evidencias\respuestas'
New-Item -ItemType Directory -Force $Dir | Out-Null
$Utf8 = New-Object System.Text.UTF8Encoding($false)
$Tmp = Join-Path $env:TEMP 'vuelos-api-pruebas'
New-Item -ItemType Directory -Force $Tmp | Out-Null

function Invoke-Caso {
    param([string]$Num, [string]$Nombre, [string]$Metodo, [string]$Ruta, [string]$Version, [string]$Cuerpo)
    $archivo = Join-Path $Dir "$Num-$Nombre.txt"
    $salida = Join-Path $Tmp 'respuesta.txt'
    $curlArgs = @('-s', '-i', '-X', $Metodo, "$Base$Ruta", '-o', $salida, '-w', '%{http_code}|%{time_total}')
    if ($Version) { $curlArgs += @('-H', "X-API-VERSION: $Version") }
    if ($Cuerpo) {
        $json = Join-Path $Tmp 'cuerpo.json'
        [IO.File]::WriteAllText($json, $Cuerpo, $Utf8)
        $curlArgs += @('-H', 'Content-Type: application/json', '--data-binary', "@$json")
    }
    $meta = (& curl.exe @curlArgs)
    $codigo, $tiempo = $meta -split '\|'
    $encabezado = "### $Num - $Nombre`r`n### $Metodo $Base$Ruta`r`n### X-API-VERSION: $(if ($Version) { $Version } else { '(sin header)' })`r`n"
    if ($Cuerpo) { $encabezado += "### Cuerpo: $Cuerpo`r`n" }
    $respuesta = [IO.File]::ReadAllText($salida, $Utf8)
    $pie = "`r`n`r`n### HTTP $codigo  (tiempo: $tiempo s)`r`n"
    [IO.File]::WriteAllText($archivo, "$encabezado`r`n$respuesta$pie", $Utf8)
    Write-Host ("{0} {1,-40} HTTP {2}  {3}s" -f $Num, $Nombre, $codigo, $tiempo)
}

Write-Host 'Esperando a que la API este disponible...'
for ($i = 0; $i -lt 30; $i++) {
    $estado = & curl.exe -s -o NUL -w '%{http_code}' "$Base/actuator/health"
    if ($estado -eq '200') { break }
    Start-Sleep -Seconds 2
}

# Limpia la cache para que la primera consulta vaya a la BD
docker compose -f (Join-Path $Raiz 'docker-compose.yml') exec -T redis redis-cli FLUSHALL | Out-Null

$ahora = Get-Date
$salida = $ahora.AddDays(30).ToString('yyyy-MM-ddTHH:mm:ss')
$llegada = $ahora.AddDays(30).AddMinutes(55).ToString('yyyy-MM-ddTHH:mm:ss')
$vueloNuevo = "{`"numeroVuelo`":`"TO9310`",`"aerolineaId`":1,`"origen`":`"MJC`",`"destino`":`"CRT`",`"fechaHoraSalida`":`"$salida`",`"fechaHoraLlegada`":`"$llegada`",`"terminal`":`"T1`",`"puertaEmbarque`":`"A5`",`"estado`":`"PROGRAMADO`"}"
$vueloInvalido = '{"numeroVuelo":"","aerolineaId":1,"origen":"MJC","destino":"MJC","fechaHoraSalida":"2026-12-20T10:00:00","fechaHoraLlegada":"2026-12-20T09:00:00","terminal":"","puertaEmbarque":"A5"}'
$vueloSinAerolinea = "{`"numeroVuelo`":`"ZZ100`",`"aerolineaId`":999,`"origen`":`"MJC`",`"destino`":`"CRT`",`"fechaHoraSalida`":`"$salida`",`"fechaHoraLlegada`":`"$llegada`",`"terminal`":`"T1`",`"puertaEmbarque`":`"A1`"}"

Invoke-Caso '01' 'get-por-numero-vuelo'          GET  '/api/vuelos?numeroVuelo=TO1234' '1'
Invoke-Caso '02' 'get-por-aerolinea-nombre'      GET  '/api/vuelos?aerolinea=Rapido%20Ochoa' '1'
Invoke-Caso '03' 'get-por-aerolinea-codigo'      GET  '/api/vuelos?aerolinea=FB' '1'
Invoke-Caso '04' 'get-paginado-page0-size2'      GET  '/api/vuelos?page=0&size=2' '1'
Invoke-Caso '05' 'get-version-1'                 GET  '/api/vuelos?numeroVuelo=RO0457' '1'
Invoke-Caso '06' 'get-version-2'                 GET  '/api/vuelos?numeroVuelo=RO0457' '2'
Invoke-Caso '07' 'get-sin-header-400'            GET  '/api/vuelos' ''
Invoke-Caso '08' 'get-version-9-400'             GET  '/api/vuelos' '9'
Invoke-Caso '09' 'post-vuelo-201'                POST '/api/vuelos' '2' $vueloNuevo
Invoke-Caso '10' 'post-vuelo-duplicado-409'      POST '/api/vuelos' '2' $vueloNuevo
Invoke-Caso '11' 'post-vuelo-invalido-400'       POST '/api/vuelos' '1' $vueloInvalido
Invoke-Caso '12' 'post-aerolinea-inexistente-404' POST '/api/vuelos' '1' $vueloSinAerolinea
Invoke-Caso '13' 'get-vuelo-id-inexistente-404'  GET  '/api/vuelos/99999' '1'
Invoke-Caso '14' 'get-vuelo-por-id-200'          GET  '/api/vuelos/1' '2'
Invoke-Caso '15' 'get-aerolineas-paginado'       GET  '/api/aerolineas?page=0&size=2' '1'
Invoke-Caso '16' 'get-aerolinea-por-id'          GET  '/api/aerolineas/1' '1'
Invoke-Caso '17' 'post-aerolinea-codigo-repetido-409' POST '/api/aerolineas' '1' '{"codigoIata":"TO","nombre":"Transoriente Duplicada","pais":"Colombia"}'
Invoke-Caso '18' 'cache-consulta-1-bd'           GET  '/api/vuelos?aerolinea=Transoriente&page=0&size=5' '1'
Invoke-Caso '19' 'cache-consulta-2-redis'        GET  '/api/vuelos?aerolinea=Transoriente&page=0&size=5' '1'
Invoke-Caso '20' 'cache-consulta-3-redis'        GET  '/api/vuelos?aerolinea=Transoriente&page=0&size=5' '1'

$compose = Join-Path $Raiz 'docker-compose.yml'
$extra = Join-Path $Dir '21-evidencia-cache.txt'
$lineas = @('### Claves en Redis (docker compose exec redis redis-cli KEYS *)')
$lineas += (docker compose -f $compose exec -T redis redis-cli KEYS '*')
$lineas += ''
$lineas += '### TTL de la consulta cacheada (segundos)'
$lineas += (docker compose -f $compose exec -T redis redis-cli TTL 'vuelos-api::vuelos::num=null:aer=Transoriente:p0:s5:fechaHoraSalida: ASC')
$lineas += ''
$lineas += '### Logs "Consultando BD" de la API (cada linea = una consulta que NO vino de cache)'
$lineas += (docker compose -f $compose logs api --no-log-prefix 2>$null | Select-String 'Consultando BD' | Select-Object -Last 15 | ForEach-Object { $_.Line })
$lineas += ''
$lineas += '### Metricas de cache (actuator/prometheus)'
$lineas += ((& curl.exe -s "$Base/actuator/prometheus") -split "`n" | Where-Object { $_ -match '^cache_gets_total' })
[IO.File]::WriteAllLines($extra, [string[]]$lineas, $Utf8)

Write-Host ''
Write-Host 'Las consultas 18-20 son identicas: solo la 18 genera el log "Consultando BD" (ver 21-evidencia-cache.txt).'
Write-Host ''
Write-Host '> docker compose exec redis redis-cli KEYS *'
docker compose -f $compose exec redis redis-cli KEYS '*'
