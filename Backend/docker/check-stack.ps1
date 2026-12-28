# Vérifie la plateforme Docker et écrit le rapport dans docker/check-log.txt
$log = Join-Path $PSScriptRoot "check-log.txt"
"=== $(Get-Date)" | Out-File $log -Encoding utf8
function Log($m) { $m | Out-File $log -Append -Encoding utf8; Write-Host $m }
Set-Location (Split-Path $PSScriptRoot)

Log "--- docker compose ps"
docker compose ps -a --format "{{.Service}}|{{.State}}|{{.Status}}" 2>&1 | ForEach-Object { Log $_ }

Log "--- qui écoute sur les ports 8888 / 8089 / 8761"
foreach ($port in 8888,8089,8761) {
  Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue | ForEach-Object {
    $p = Get-Process -Id $_.OwningProcess -ErrorAction SilentlyContinue
    Log ("{0} {1} -> pid {2} {3}" -f $port, $_.LocalAddress, $_.OwningProcess, $p.ProcessName)
  }
}
Log "--- logs gateway (fin)"
docker compose logs --tail 15 api-gateway 2>&1 | ForEach-Object { Log $_ }

Log "--- attente de l'enregistrement dans Eureka (max 5 min)"
for ($i = 0; $i -lt 30; $i++) {
  try {
    $a = Invoke-RestMethod -Uri "http://127.0.0.1:8761/eureka/apps" -Headers @{Accept="application/json"} -TimeoutSec 10
    $n = @($a.applications.application).Count
    Write-Host "  $n service(s) enregistrés..."
    if ($n -ge 8) { break }
  } catch { Write-Host "  Eureka pas encore prêt" }
  Start-Sleep -Seconds 10
}
Log "--- services enregistrés dans Eureka"
try {
  $apps = Invoke-RestMethod -Uri "http://127.0.0.1:8761/eureka/apps" -Headers @{Accept="application/json"} -TimeoutSec 10
  $apps.applications.application | ForEach-Object { Log ("{0} : {1}" -f $_.name, (($_.instance | ForEach-Object { $_.status }) -join ",")) }
} catch { Log "Eureka KO : $($_.Exception.Message)" }

Log "--- token Keycloak (admin / admin123)"
$token = $null
try {
  $t = Invoke-RestMethod -Method Post -Uri "http://127.0.0.1:8089/realms/EduManage/protocol/openid-connect/token" `
       -Body @{grant_type="password"; client_id="edumanage-frontend"; username="admin"; password="admin123"} -TimeoutSec 60
  $token = $t.access_token
  $payload = $token.Split(".")[1].Replace('-','+').Replace('_','/'); while ($payload.Length % 4) { $payload += "=" }
  $claims = [Text.Encoding]::UTF8.GetString([Convert]::FromBase64String($payload)) | ConvertFrom-Json
  Log "OK - iss=$($claims.iss) roles=$($claims.realm_access.roles -join ',')"
} catch { Log "Keycloak KO : $($_.Exception.Message)" }

Log "--- appels via la gateway (8888)"
$paths = "/api/reclamations","/api/users","/api/cours","/api/ouvrages","/api/evaluations","/api/factures","/api/notifications/me"
foreach ($p in $paths) {
  try {
    $h = @{}; if ($token) { $h.Authorization = "Bearer $token" }
    $r = Invoke-WebRequest -Uri "http://127.0.0.1:8888$p" -Headers $h -UseBasicParsing -TimeoutSec 15
    Log "$p -> $($r.StatusCode)"
  } catch {
    $code = $_.Exception.Response.StatusCode.value__
    Log "$p -> $code $($_.Exception.Message)"
  }
}

Log "--- conteneurs arrêtés : dernières lignes de log"
docker compose ps -a --format "{{.Service}}|{{.State}}" | Where-Object { $_ -notmatch "\|running" } | ForEach-Object {
  $s = $_.Split("|")[0]; Log "## $s"; docker compose logs --tail 25 $s 2>&1 | ForEach-Object { Log $_ }
}
