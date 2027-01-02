Add-Type -AssemblyName System.Drawing
$srcPath = "C:\Users\SCAD LAB\Downloads\ninora logo.png"
$img = [System.Drawing.Image]::FromFile($srcPath)

$densities = @(
    @{ Name = "mipmap-mdpi"; Size = 48 },
    @{ Name = "mipmap-hdpi"; Size = 72 },
    @{ Name = "mipmap-xhdpi"; Size = 96 },
    @{ Name = "mipmap-xxhdpi"; Size = 144 },
    @{ Name = "mipmap-xxxhdpi"; Size = 192 }
)

foreach ($d in $densities) {
    $dir = "app\src\main\res\" + $d.Name
    if (-not (Test-Path $dir)) { New-Item -ItemType Directory -Path $dir | Out-Null }
    $bmp = New-Object System.Drawing.Bitmap($d.Size, $d.Size)
    $graphics = [System.Drawing.Graphics]::FromImage($bmp)
    $graphics.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $graphics.DrawImage($img, 0, 0, $d.Size, $d.Size)
    $bmp.Save($dir + "\ic_launcher.png", [System.Drawing.Imaging.ImageFormat]::Png)
    $bmp.Save($dir + "\ic_launcher_round.png", [System.Drawing.Imaging.ImageFormat]::Png)
    $graphics.Dispose()
    $bmp.Dispose()
}
$img.Dispose()
Write-Host "Logo resized successfully!"
