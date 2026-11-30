$ErrorActionPreference='Stop'
& "$PSScriptRoot\maven.ps1" spring-boot:run
exit $LASTEXITCODE
