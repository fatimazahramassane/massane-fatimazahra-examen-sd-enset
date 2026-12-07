$ErrorActionPreference = 'Stop'
Set-Location (Split-Path $PSScriptRoot -Parent)

$java = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME 'bin\java.exe' }
if (-not $java -or -not (Test-Path $java)) {
    $java = Join-Path $env:USERPROFILE '.jdks\temurin-17.0.18\bin\java.exe'
}
if (-not (Test-Path $java)) { throw 'Définissez JAVA_HOME vers un JDK 17.' }
$javaVersion = & $java --version
if ($LASTEXITCODE -ne 0 -or $javaVersion[0] -notmatch '\b17\.') {
    throw 'Le script nécessite un JDK 17.'
}

$services = [ordered]@{
    'discovery-service' = 8761
    'config-service' = 8888
    'beneficiary-service' = 8081
    'transfer-service' = 8082
    'api-gateway' = 8080
}
if ($env:OPENAI_API_KEY) { $services['chat-bot-service'] = 8085 }

foreach ($name in $services.Keys) {
    $jar = "$name\target\$name-0.0.1-SNAPSHOT.jar"
    if (-not (Test-Path $jar)) { throw "JAR manquant. Exécutez mvn package." }
    if (Get-NetTCPConnection -LocalPort $services[$name] -State Listen -ErrorAction SilentlyContinue) {
        throw "Le port $($services[$name]) est déjà occupé."
    }
}

docker info --format '{{.ServerVersion}}'
if ($LASTEXITCODE -ne 0) { throw 'Démarrez Docker Engine puis relancez le script.' }
$existing = docker ps -aq --filter 'name=^/massane-exam-axon$'
if (-not $existing) {
    docker run -d --name massane-exam-axon -e AXONIQ_AXONSERVER_STANDALONE=true `
        -p 127.0.0.1:8024:8024 -p 127.0.0.1:8124:8124 docker.axoniq.io/axoniq/axonserver:2025.2.5
} else {
    docker start massane-exam-axon
}
if ($LASTEXITCODE -ne 0) { throw 'Le démarrage d’Axon Server a échoué.' }

$portDeadline = (Get-Date).AddSeconds(150)
do {
    try { $axon = Invoke-RestMethod 'http://127.0.0.1:8024/actuator/health' -TimeoutSec 3 } catch { $axon = $null }
    if ($axon.status -eq 'UP') { break }
    Start-Sleep -Seconds 2
} while ((Get-Date) -lt $portDeadline)
if ($axon.status -ne 'UP') { throw 'Axon Server ne signale pas une disponibilité complète.' }

$logs = New-Item -ItemType Directory -Force 'target\services'
$processes = @{}

function Start-Group([string[]] $Names) {
    foreach ($name in $Names) {
        $jar = "$name\target\$name-0.0.1-SNAPSHOT.jar"
        $processes[$name] = Start-Process -FilePath $java `
            -ArgumentList @('-Xmx256m','-XX:ActiveProcessorCount=2','-XX:TieredStopAtLevel=1','-jar',$jar) `
            -WindowStyle Hidden -RedirectStandardOutput "$logs\$name.log" `
            -RedirectStandardError "$logs\$name.err.log" -PassThru
    }
    foreach ($name in $Names) {
        $app = $processes[$name]
        $deadline = (Get-Date).AddSeconds(150)
        do {
            Start-Sleep -Seconds 1
            if ($app.HasExited) { throw "$name a quitté. Consultez $logs\$name.log." }
            $available = Get-NetTCPConnection -LocalPort $services[$name] -State Listen -ErrorAction SilentlyContinue |
                Where-Object OwningProcess -eq $app.Id
        } until ($available -or (Get-Date) -gt $deadline)
        if (-not $available) { throw "Le délai de démarrage de $name est dépassé." }
        Write-Output "$name écoute sur $($services[$name]) (PID $($app.Id))."
    }
}

try {
    Start-Group @('discovery-service', 'config-service')
    Start-Group @('beneficiary-service', 'transfer-service', 'api-gateway')
} catch {
    foreach ($app in $processes.Values) { if (-not $app.HasExited) { $app.Kill() } }
    throw
}

if ($env:OPENAI_API_KEY) {
    try { Start-Group @('chat-bot-service') } catch { Write-Warning $_.Exception.Message }
} else {
    Write-Output 'Chatbot en attente de OPENAI_API_KEY. Les outils MCP sont accessibles.'
}
$processes.Values.Id | Set-Content -LiteralPath "$logs\pids.txt"
