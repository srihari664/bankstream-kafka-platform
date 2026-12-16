param(
    [ValidateSet('worker', 'plugins', 'connectors')]
    [string]$View = 'connectors'
)
$ErrorActionPreference = 'Stop'
$path = switch ($View) {
    'worker' { '/' }
    'plugins' { '/connector-plugins' }
    'connectors' { '/connectors' }
}
try {
    $response = Invoke-WebRequest -Uri "http://127.0.0.1:18083$path" -UseBasicParsing -TimeoutSec 10
    Write-Output $response.Content
} catch {
    Write-Error "Kafka Connect inspection failed: $($_.Exception.Message)"
    exit 1
}
