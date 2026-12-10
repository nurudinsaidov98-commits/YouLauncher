param([string]$BaselineArchive)

$ErrorActionPreference = 'Stop'
$temp = if ($env:RUNNER_TEMP) { $env:RUNNER_TEMP } else { [IO.Path]::GetTempPath() }
$id = [Guid]::NewGuid().ToString('N')
$testFolder = if ($env:CI -eq 'true') { "YouLauncher update $id" } else { "YouLauncher update тест $id" }
$root = Join-Path $temp $testFolder
$demoRoot = Join-Path $temp "youlauncher-update-$id"
New-Item $root -ItemType Directory | Out-Null
New-Item $demoRoot -ItemType Directory | Out-Null
$previous = $BaselineArchive
if (!$previous) {
    $previous = Join-Path $root 'old.zip'
    Invoke-WebRequest -Uri 'https://github.com/nurudinsaidov98-commits/YouLauncher/releases/download/v1.3.1/YouLauncher-1.3.1-windows.zip' -OutFile $previous
}
if ((Get-FileHash $previous).Hash -ne '03e36176abb04375317c5ccbd07d55fcbf199533e75c0ecbb72cddf83b3f2e28') {
    throw 'Baseline archive SHA-256 mismatch'
}

$app = Join-Path $root 'YouLauncher-App'
Expand-Archive -LiteralPath $previous -DestinationPath $root
$exe = Join-Path $app 'YouLauncher.exe'
$programFiles = @('YouLauncher.exe', 'app/YouLauncher.cfg', 'runtime/bin/server/jvm.dll')
$originalProgram = $programFiles | ForEach-Object { Get-FileHash -LiteralPath (Join-Path $app $_) }
New-Item (Join-Path $app 'portable.txt') -ItemType File | Out-Null
$world = Join-Path $app 'data/instances/fixture/.minecraft/saves/fixture'
New-Item $world -ItemType Directory -Force | Out-Null
Set-Content (Join-Path $world 'level.dat') -Value 'world fixture'
Set-Content (Join-Path $app 'data/settings.json') -Value '{}'
Set-Content (Join-Path $app 'data/accounts.json') -Value '{"schema":1,"accounts":[]}'
$userFiles = Get-ChildItem (Join-Path $app 'data') -Recurse -File | Get-FileHash
$script = (Resolve-Path 'src/main/resources/apply-update.ps1').Path
$errorFile = Join-Path $root 'apply-update.error'
$candidate = (Resolve-Path 'YouLauncher-App').Path
$env:SKIKO_RENDER_API = 'SOFTWARE'

function Invoke-Update([bool]$fail) {
    $staging = Join-Path $root "incoming-$fail"
    New-Item $staging -ItemType Directory | Out-Null
    Copy-Item -LiteralPath $candidate -Destination $staging -Recurse
    $source = Join-Path $staging 'YouLauncher-App'
    if ($fail) { Copy-Item "$env:WINDIR/System32/where.exe" (Join-Path $source 'YouLauncher.exe') -Force }
    # The v1.3.1 JVM reads JAVA_TOOL_OPTIONS through the Windows ANSI code page.
    $bench = Join-Path $demoRoot "navigation-$fail.txt"
    $smokeData = Join-Path $demoRoot "demo-$fail"
    $env:JAVA_TOOL_OPTIONS = "-Dyoulauncher.demo=true `"-Dyoulauncher.benchNavigation=$bench`" `"-Dyoulauncher.home=$smokeData`""
    & powershell.exe -NoProfile -ExecutionPolicy Bypass -File $script -LauncherPid 2147483647 -Source $source -App $app -ErrorFile $errorFile
    if ($fail -and ($LASTEXITCODE -ne 1 -or !(Test-Path -LiteralPath $errorFile))) {
        throw 'Failed startup was not reported'
    }
    if (!$fail -and $LASTEXITCODE -ne 0) {
        $reason = if (Test-Path -LiteralPath $errorFile) { Get-Content -LiteralPath $errorFile -Raw }
        throw "Updated launcher did not confirm startup. $reason"
    }
    for ($i = 0; $i -lt 100 -and !(Test-Path -LiteralPath $bench); $i++) { Start-Sleep -Seconds 1 }
    if (!(Test-Path -LiteralPath $bench)) {
        $processes = Get-Process -Name YouLauncher -ErrorAction SilentlyContinue | Where-Object Path -eq $exe
        $processes | Select-Object Id, MainWindowTitle, Responding | Format-Table | Out-String | Write-Output
        throw "Launcher did not finish navigation (rollback: $fail)"
    }
    $running = Get-Process -Name YouLauncher -ErrorAction SilentlyContinue | Where-Object Path -eq $exe
    $running | ForEach-Object { if (!$_.WaitForExit(30000)) { throw 'Test launcher did not exit' } }
    foreach ($file in $userFiles) {
        if ((Get-FileHash -LiteralPath $file.Path).Hash -ne $file.Hash) {
            throw "User file changed: $($file.Path)"
        }
    }
    if (!(Test-Path -LiteralPath (Join-Path $app 'portable.txt'))) { throw 'Missing portable marker' }
}

Invoke-Update $true
foreach ($file in $originalProgram) {
    if ((Get-FileHash -LiteralPath $file.Path).Hash -ne $file.Hash) {
        throw "Previous program file was not restored: $($file.Path)"
    }
}
Invoke-Update $false
if ((Get-FileHash -LiteralPath $exe).Hash -ne (Get-FileHash (Join-Path $candidate 'YouLauncher.exe')).Hash) {
    throw 'Candidate launcher was not installed'
}
Write-Output 'Windows upgrade and rollback preserved the portable user data.'
