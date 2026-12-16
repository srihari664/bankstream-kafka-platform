$ErrorActionPreference = 'Stop'
$root = $PSScriptRoot
$local = Join-Path $root '.local'
$repo = Join-Path $local 'maven-repository'
$tempDir = Join-Path $local 'tmp'
$projectHome = Join-Path $local 'home'
New-Item -ItemType Directory -Force -Path $repo, $tempDir, $projectHome | Out-Null
$env:TEMP = $tempDir
$env:TMP = $tempDir
$env:USERPROFILE = $projectHome
$env:HOME = $projectHome
$env:MAVEN_OPTS = "-Duser.home=`"$projectHome`" -Djava.io.tmpdir=`"$tempDir`""
$env:MAVEN_ARGS = ''
$env:MAVEN_USER_HOME = Join-Path $local 'maven-wrapper'
Push-Location $root
try {
    & (Join-Path $root 'mvnw.cmd') "-Dmaven.repo.local=$repo" --no-transfer-progress @args
    exit $LASTEXITCODE
} finally {
    Pop-Location
}
