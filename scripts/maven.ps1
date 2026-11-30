param([Parameter(ValueFromRemainingArguments=$true)][string[]] $MavenArguments)
$ErrorActionPreference='Stop'
$projectRoot=Split-Path $PSScriptRoot -Parent
$mavenCommand=Get-Command mvn.cmd -ErrorAction SilentlyContinue
if($mavenCommand){$mavenPath=$mavenCommand.Source}
else {
    $candidates=@("C:\Program Files\Apache NetBeans\java\maven\bin\mvn.cmd","C:\Program Files\NetBeans 8.0.2\java\maven\bin\mvn.bat")
    $mavenPath=$candidates | Where-Object {Test-Path -LiteralPath $_} | Select-Object -First 1
}
if(-not $mavenPath){throw 'Instale Maven 3.6.3+ e Java 17+ ou execute pelo NetBeans.'}
Push-Location $projectRoot
try {& $mavenPath @MavenArguments; $result=$LASTEXITCODE} finally {Pop-Location}
exit $result
