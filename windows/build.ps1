param([string]$SigningThumbprint, [string]$AndroidApk, [switch]$StageLocalUpdate)

$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot
$build = Join-Path $root 'build'
$dist = Join-Path $build 'Windows'
New-Item -ItemType Directory -Force $dist | Out-Null
$node = (Get-Command node.exe).Source
$nodeSignature = Get-AuthenticodeSignature $node
if ($nodeSignature.Status -ne 'Valid' -or $nodeSignature.SignerCertificate.Subject -notmatch 'O=OpenJS Foundation(?:,|$)') {
    throw 'La firma de Node.js no es válida o no pertenece a OpenJS Foundation.'
}
$version = (& $node -p 'process.versions.node')
if ($version -notmatch '^24\.\d+\.\d+$') { throw 'Se necesita Node.js 24 para empaquetar el programa.' }
Copy-Item $node $dist -Force
Invoke-WebRequest -UseBasicParsing "https://raw.githubusercontent.com/nodejs/node/v$version/LICENSE" -OutFile "$dist\LICENSE-node.txt"
Invoke-WebRequest -UseBasicParsing 'https://raw.githubusercontent.com/codebude/QRCoder/v1.6.0/LICENSE.txt' -OutFile "$dist\LICENSE-QR.txt"
Invoke-WebRequest -UseBasicParsing 'https://api.nuget.org/v3-flatcontainer/qrcoder/1.6.0/qrcoder.1.6.0.nupkg' -OutFile "$build\qr.zip"
if ((Get-FileHash "$build\qr.zip").Hash -ne 'D84BFFE9DECF1FA2B8755610407959F998209029C3B6B95A1B282CEB9983A36F') { throw 'QRCoder checksum failed' }
Expand-Archive "$build\qr.zip" "$build\qr" -Force
Copy-Item "$build\qr\lib\net40\QRCoder.dll" $dist -Force
foreach ($file in 'bridge.mjs','league.mjs','loadout.mjs','pairing.mjs','valorant.mjs') {
    Copy-Item (Join-Path $root $file) $dist -Force
}
$mobileFiles = 'DraftLink.apk','update-manifest.json'
if ($AndroidApk) {
    $apk = (Resolve-Path -LiteralPath $AndroidApk).Path
    $aapt = Get-ChildItem "$env:LOCALAPPDATA\Android\Sdk\build-tools" -Filter aapt.exe -Recurse |
        Sort-Object FullName -Descending | Select-Object -First 1
    if (!$aapt) { throw 'No se encontró aapt.exe.' }
    $badging = & $aapt.FullName dump badging $apk
    if ($LASTEXITCODE -or $badging[0] -notmatch "package: name='dev.draftlink' versionCode='\d+' versionName='(\d+\.\d+\.\d+)'") {
        throw 'El APK no corresponde a RemoteQueue.'
    }
    $tag = $Matches[1]
    Copy-Item -LiteralPath $apk -Destination (Join-Path $dist 'DraftLink.apk') -Force
    $info = @{tag=$tag;hash=(Get-FileHash -LiteralPath $apk -Algorithm SHA256).Hash.ToLowerInvariant();size=(Get-Item -LiteralPath $apk).Length}
    [IO.File]::WriteAllText((Join-Path $dist 'update-manifest.json'),($info | ConvertTo-Json -Compress))
} else {
    foreach ($file in $mobileFiles) {
        $path = Join-Path $dist $file
        if (Test-Path -LiteralPath $path) { Remove-Item -LiteralPath $path }
    }
}
& "$env:WINDIR\Microsoft.NET\Framework64\v4.0.30319\csc.exe" /nologo /target:winexe /codepage:65001 /optimize+ "/out:$dist\DraftLink.exe" "/r:$dist\QRCoder.dll" /r:System.Security.dll /r:System.Web.Extensions.dll /r:System.IO.Compression.dll /r:System.IO.Compression.FileSystem.dll "$PSScriptRoot\Tray.cs" "$PSScriptRoot\TrayDesign.cs" "$PSScriptRoot\Updates.cs"
if ($LASTEXITCODE) { throw 'Windows build failed' }
if ($SigningThumbprint) {
    if ($SigningThumbprint -notmatch '^[0-9a-fA-F]{40}$') { throw 'Huella de certificado no válida.' }
    $certificate = Get-Item "Cert:\CurrentUser\My\$SigningThumbprint"
    $signature = Set-AuthenticodeSignature -FilePath "$dist\DraftLink.exe" -Certificate $certificate -HashAlgorithm SHA256 -TimestampServer 'http://timestamp.digicert.com'
    if ($signature.Status -ne 'Valid') { throw 'No se pudo verificar la firma de DraftLink.' }
}
Add-Type -AssemblyName System.IO.Compression.FileSystem
$archive = Join-Path $build 'DraftLink-Windows.zip'
$temporary = "$archive.tmp"
$files = 'DraftLink.exe','node.exe','QRCoder.dll','bridge.mjs','league.mjs','loadout.mjs',
    'pairing.mjs','valorant.mjs','LICENSE-node.txt','LICENSE-QR.txt'
if ($AndroidApk) { $files += $mobileFiles }
try {
    $stream = [IO.File]::Open($temporary,[IO.FileMode]::Create)
    try {
        $zip = [IO.Compression.ZipArchive]::new($stream,[IO.Compression.ZipArchiveMode]::Create)
        try {
            foreach ($file in $files) {
                [IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip,(Join-Path $dist $file),
                    "Windows/$file",[IO.Compression.CompressionLevel]::Optimal) | Out-Null
            }
        } finally { $zip.Dispose() }
    } finally { $stream.Dispose() }
    Move-Item -LiteralPath $temporary -Destination $archive -Force
} finally {
    if (Test-Path -LiteralPath $temporary) { Remove-Item -LiteralPath $temporary }
}
if ($StageLocalUpdate) {
    $incoming = Join-Path $env:LOCALAPPDATA 'DraftLink\updates\incoming'
    New-Item -ItemType Directory -Force $incoming | Out-Null
    $version = (Get-Item (Join-Path $dist 'DraftLink.exe')).VersionInfo.FileVersion -replace '\.0$',''
    $info = @{tag=$version;hash=(Get-FileHash -LiteralPath $archive -Algorithm SHA256).Hash;size=(Get-Item $archive).Length}
    Copy-Item -LiteralPath $archive -Destination (Join-Path $incoming 'DraftLink-Windows.zip') -Force
    [IO.File]::WriteAllText((Join-Path $incoming 'manifest.json'),($info | ConvertTo-Json -Compress))
}
