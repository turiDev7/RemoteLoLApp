param(
    [Parameter(Mandatory=$true)][string]$InputDirectory,
    [Parameter(Mandatory=$true)][string]$Manifest,
    [Parameter(Mandatory=$true)][string]$OutputDirectory
)
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing
$ids = Get-Content -LiteralPath $Manifest -Raw | ConvertFrom-Json
$codec = [Drawing.Imaging.ImageCodecInfo]::GetImageEncoders() | Where-Object MimeType -eq 'image/jpeg'
$parameters = [Drawing.Imaging.EncoderParameters]::new(1)
$parameters.Param[0] = [Drawing.Imaging.EncoderParameter]::new([Drawing.Imaging.Encoder]::Quality,85L)
try {
    for ($start=0; $start -lt $ids.Count; $start+=96) {
        $sheet = [Drawing.Bitmap]::new(2048,1344)
        $graphics = [Drawing.Graphics]::FromImage($sheet)
        try {
            $graphics.Clear([Drawing.Color]::FromArgb(18,38,51))
            $graphics.InterpolationMode = [Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
            for ($tile=0; $tile -lt 96 -and $start+$tile -lt $ids.Count; $tile++) {
                $id = $ids[$start+$tile]
                if ($id -notmatch '^[0-9a-f-]{36}$') { throw 'Invalid chroma ID' }
                $image = [Drawing.Image]::FromFile((Join-Path $InputDirectory ($id+'.png')))
                try {
                    $scale = [Math]::Min(244.0/$image.Width,96.0/$image.Height)
                    $width = [Math]::Max(1,[int]($image.Width*$scale))
                    $height = [Math]::Max(1,[int]($image.Height*$scale))
                    $x = ($tile%8)*256 + [int]((256-$width)/2)
                    $y = [int][Math]::Floor($tile/8)*112 + [int]((112-$height)/2)
                    $graphics.DrawImage($image,$x,$y,$width,$height)
                } finally { $image.Dispose() }
            }
            $name = 'collection-{0:D2}.jpg' -f [int]($start/96)
            $sheet.Save((Join-Path $OutputDirectory $name),$codec,$parameters)
        } finally { $graphics.Dispose(); $sheet.Dispose() }
    }
} finally { $parameters.Dispose() }
