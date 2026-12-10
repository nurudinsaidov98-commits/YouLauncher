param(
    [long]$LauncherPid,
    [string]$Source,
    [string]$App,
    [string]$ErrorFile
)

$ErrorActionPreference = 'Stop'
$paths = @('app', 'runtime', 'YouLauncher.exe')
$work = Join-Path $App ('.youlauncher-update-' + [Guid]::NewGuid().ToString('N'))
$staged = Join-Path $work 'staged'
$backup = Join-Path $work 'backup'
$stagingRoot = [IO.Path]::GetDirectoryName($Source)
$ready = Join-Path $stagingRoot 'ready'
$executable = Join-Path $App 'YouLauncher.exe'
$originals = [System.Collections.Generic.List[string]]::new()
$installed = [System.Collections.Generic.List[string]]::new()
$candidate = $null
$lock = $null
$keepBackup = $false

try {
    $running = Get-Process -Id $LauncherPid -ErrorAction SilentlyContinue
    if ($running -and -not $running.WaitForExit(60000)) { throw 'Launcher did not close in time.' }

    $lock = [IO.File]::Open((Join-Path $App '.youlauncher-update.lock'), 'OpenOrCreate', 'ReadWrite', 'None')
    $null = [IO.Directory]::CreateDirectory($staged)
    $null = [IO.Directory]::CreateDirectory($backup)
    foreach ($name in $paths) {
        Copy-Item -LiteralPath (Join-Path $Source $name) -Destination (Join-Path $staged $name) -Recurse
    }

    foreach ($name in $paths) {
        $target = Join-Path $App $name
        $old = Join-Path $backup $name
        if (Test-Path -LiteralPath $target) {
            Move-Item -LiteralPath $target -Destination $old
            $originals.Add($name)
        }
        Move-Item -LiteralPath (Join-Path $staged $name) -Destination $target
        $installed.Add($name)
    }

    $previousSignal = $env:YOULAUNCHER_UPDATE_READY
    try {
        $env:YOULAUNCHER_UPDATE_READY = $ready
        $candidate = Start-Process -FilePath $executable -WorkingDirectory $App -PassThru
    } finally {
        $env:YOULAUNCHER_UPDATE_READY = $previousSignal
    }
    $timeout = [Diagnostics.Stopwatch]::StartNew()
    while (-not (Test-Path -LiteralPath $ready)) {
        if ($candidate.HasExited -or $timeout.ElapsedMilliseconds -ge 60000) {
            throw 'The updated launcher did not open its window.'
        }
        Start-Sleep -Milliseconds 200
    }
    Remove-Item -LiteralPath $ErrorFile -ErrorAction SilentlyContinue
} catch {
    $reason = $_.Exception.Message
    try {
        if ($candidate -and -not $candidate.HasExited) {
            $candidate.Kill()
            if (-not $candidate.WaitForExit(10000)) { throw 'Updated launcher did not exit.' }
        }
        foreach ($name in $installed) {
            Remove-Item -LiteralPath (Join-Path $App $name) -Recurse -Force
        }
        foreach ($name in $originals) {
            Move-Item -LiteralPath (Join-Path $backup $name) -Destination (Join-Path $App $name)
        }
    } catch {
        $keepBackup = $true
        $reason += " Recovery files: $backup. $($_.Exception.Message)"
    }
    [IO.File]::WriteAllText($ErrorFile, $reason)
    if (-not $keepBackup -and -not ($running -and -not $running.HasExited) -and $lock -and (Test-Path -LiteralPath $executable)) {
        Start-Process -FilePath $executable -WorkingDirectory $App
    }
    exit 1
} finally {
    if (-not $keepBackup) { Remove-Item -LiteralPath $work -Recurse -Force -ErrorAction SilentlyContinue }
    if ($lock) { $lock.Dispose() }
    # The script may be running from this directory. The extracted app itself is safe to remove.
    Remove-Item -LiteralPath $stagingRoot -Recurse -Force -ErrorAction SilentlyContinue
}
