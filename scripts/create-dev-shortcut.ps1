$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot
$desktop = [Environment]::GetFolderPath('Desktop')
$shortcut = (New-Object -ComObject WScript.Shell).CreateShortcut((Join-Path $desktop 'RemoteQueue Dev.lnk'))
$shortcut.TargetPath = Join-Path $env:WINDIR 'System32\WindowsPowerShell\v1.0\powershell.exe'
$shortcut.Arguments = '-NoProfile -ExecutionPolicy Bypass -File "' + (Join-Path $root 'scripts\dev.ps1') + '"'
$shortcut.WorkingDirectory = $root
$shortcut.Description = 'RemoteQueue Dev - rebuild and install Windows and Android on source changes'
$icon = Join-Path $root 'build\dev\Windows\DraftLink.exe'
if (Test-Path -LiteralPath $icon) { $shortcut.IconLocation = "$icon,0" }
$shortcut.Save()

$android = (New-Object -ComObject WScript.Shell).CreateShortcut((Join-Path $desktop 'RemoteQueue Android Dev.lnk'))
$android.TargetPath = $shortcut.TargetPath
$android.Arguments = '-NoProfile -ExecutionPolicy Bypass -WindowStyle Hidden -File "' + (Join-Path $root 'scripts\open-android-dev.ps1') + '" -ShowErrors'
$android.WorkingDirectory = $root
$android.Description = 'Open the emulator with the latest RemoteQueue Android Dev build'
if ($icon -and (Test-Path -LiteralPath $icon)) { $android.IconLocation = "$icon,0" }
$android.Save()
