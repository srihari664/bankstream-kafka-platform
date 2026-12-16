param(
    [Parameter(Mandatory = $true)]
    [ValidateSet('start', 'stop', 'status', 'smoke')]
    [string]$Action
)
$ErrorActionPreference = 'Stop'
$compose = Join-Path $PSScriptRoot 'compose.yaml'
$base = @('compose', '-f', $compose, '--profile', 'dev')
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
        exit $LASTEXITCODE
    }
}
