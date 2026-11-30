$ErrorActionPreference='Stop'
Push-Location (Join-Path (Split-Path $PSScriptRoot -Parent) 'frontend')
try {
    if(-not(Test-Path -LiteralPath 'node_modules')){npm.cmd install;if($LASTEXITCODE -ne 0){exit $LASTEXITCODE}}
    npm.cmd run dev
} finally {Pop-Location}
