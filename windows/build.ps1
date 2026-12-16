$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot
$build = Join-Path $root 'build'
$dist = Join-Path $build 'Windows'
New-Item -ItemType Directory -Force $dist | Out-Null
$version = (& node.exe -p 'process.versions.node')
if ($version -notmatch '^24\.\d+\.\d+$') { throw 'Se necesita Node.js 24 para empaquetar el programa.' }
Copy-Item (Get-Command node.exe).Source $dist -Force
Invoke-WebRequest -UseBasicParsing "https://raw.githubusercontent.com/nodejs/node/v$version/LICENSE" -OutFile "$dist\LICENSE-node.txt"
Invoke-WebRequest -UseBasicParsing 'https://raw.githubusercontent.com/codebude/QRCoder/v1.6.0/LICENSE.txt' -OutFile "$dist\LICENSE-QR.txt"
Invoke-WebRequest -UseBasicParsing 'https://api.nuget.org/v3-flatcontainer/qrcoder/1.6.0/qrcoder.1.6.0.nupkg' -OutFile "$build\qr.zip"
if ((Get-FileHash "$build\qr.zip").Hash -ne 'D84BFFE9DECF1FA2B8755610407959F998209029C3B6B95A1B282CEB9983A36F') { throw 'QRCoder checksum failed' }
Expand-Archive "$build\qr.zip" "$build\qr" -Force
Copy-Item "$build\qr\lib\net40\QRCoder.dll" $dist -Force
foreach ($file in 'bridge.mjs','league.mjs','loadout.mjs','pairing.mjs','valorant.mjs') {
    Copy-Item (Join-Path $root $file) $dist -Force
}
& "$env:WINDIR\Microsoft.NET\Framework64\v4.0.30319\csc.exe" /nologo /target:winexe /codepage:65001 /optimize+ "/out:$dist\DraftLink.exe" "/r:$dist\QRCoder.dll" /r:System.Security.dll /r:System.Web.Extensions.dll /r:System.IO.Compression.dll /r:System.IO.Compression.FileSystem.dll "$PSScriptRoot\Tray.cs" "$PSScriptRoot\Updates.cs"
if ($LASTEXITCODE) { throw 'Windows build failed' }
Compress-Archive -Path $dist -DestinationPath "$build\DraftLink-Windows.zip" -Force
