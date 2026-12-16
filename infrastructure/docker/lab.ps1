param(
    [Parameter(Mandatory = $true)]
    [ValidateSet('start', 'stop', 'status', 'smoke')]
    [string]$Action,
    [ValidateSet('dev', 'connect')]
    [string]$Profile = 'dev'
)
$ErrorActionPreference = 'Stop'
$compose = Join-Path $PSScriptRoot 'compose.yaml'
$base = @('compose', '-f', $compose, '--profile', 'dev')
if ($Profile -eq 'connect' -or $Action -eq 'stop') {
    $base += @('--profile', 'connect')
}
switch ($Action) {
    'start' { & docker @base up -d --wait --wait-timeout 240; exit $LASTEXITCODE }
    'stop' { & docker @base down; exit $LASTEXITCODE }
    'status' { & docker @base ps -a; exit $LASTEXITCODE }
    'smoke' {
        & docker @base exec -T kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:29092 --list
        if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
        & docker @base exec -T postgres psql -U bankstream -d bankstream -c 'SELECT 1;'
        if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
        & docker @base exec -T -e MYSQL_PWD=local-lab-only mysql mysql -u bankstream reporting -e 'SELECT 1;'
        if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
        if ($Profile -eq 'connect') {
            & curl.exe -fsS --max-time 10 http://localhost:18083/connectors
            if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
            & curl.exe -fsS --max-time 10 http://localhost:18081/subjects
            if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
        }
        exit 0
    }
}
