# Uygulamayı exe olarak üretir: dist\GameImageAnalysis\GameImageAnalysis.exe
# Çalıştırma: powershell -ExecutionPolicy Bypass -File build-exe.ps1
#
# Exe, yanındaki app ve runtime klasörleriyle çalışır; Java da içindedir. Yeniden üretilince yalnızca bunlar yenilenir,
# exe'nin data (kayıtlar, API kimliği) ve logs klasörlerine dokunulmaz.

$ErrorActionPreference = 'Stop'

$name = 'GameImageAnalysis'
$mainClass = 'App'
$icon = "$PSScriptRoot\resources\app\icon.ico"
$libs = "$PSScriptRoot\target\exe\libs"       # exe'ye girecek jar'lar
$staging = "$PSScriptRoot\target\exe\image"   # jpackage'ın çıktısı
$app = "$PSScriptRoot\dist\$name"

# Son çalıştırılan programın hata kodu varsa durur
function Assert-Success($step) {
    if ($LASTEXITCODE -ne 0) { throw "$step başarısız oldu (kod $LASTEXITCODE)." }
}

# JDK: JAVA_HOME'da jpackage yoksa kurulu JDK'lerin en yenisi
$jdk = @($env:JAVA_HOME) + @(Get-ChildItem 'C:\Program Files\Java\jdk-*' -ErrorAction SilentlyContinue |
        Sort-Object { [int]($_.Name -replace '^jdk-(\d+).*', '$1') } -Descending | ForEach-Object FullName) |
        Where-Object { $_ -and (Test-Path "$_\bin\jpackage.exe") } | Select-Object -First 1
if (-not $jdk) { throw 'JDK bulunamadı (22 ya da üstü gerekli).' }
$env:JAVA_HOME = $jdk

# Maven: PATH'teki, yoksa IntelliJ IDEA ya da NetBeans ile gelen
$maven = @(Get-Command mvn.cmd -ErrorAction SilentlyContinue | ForEach-Object Source) +
        @(Get-ChildItem 'C:\Program Files\JetBrains\*\plugins\maven\lib\maven3\bin\mvn.cmd',
                'C:\Program Files\*NetBeans*\netbeans\java\maven\bin\mvn.cmd',
                'C:\Program Files\Apache NetBeans\java\maven\bin\mvn.cmd' -ErrorAction SilentlyContinue |
                ForEach-Object FullName) | Select-Object -First 1
if (-not $maven) { throw 'Maven bulunamadı.' }

if (Get-Process $name -ErrorAction SilentlyContinue | Where-Object { $_.Path -eq "$app\$name.exe" }) {
    throw "$name.exe çalışıyor; kapatıp yeniden deneyin."
}

Write-Host '1/3 Derleniyor...'
& $maven -q -f "$PSScriptRoot\pom.xml" clean package dependency:copy-dependencies '-DincludeScope=runtime' "-DoutputDirectory=$libs"
Assert-Success 'Derleme'
$jar = Get-ChildItem "$PSScriptRoot\target\*.jar" | Select-Object -First 1
Copy-Item $jar.FullName $libs

Write-Host '2/3 Exe üretiliyor...'
& "$jdk\bin\jpackage.exe" --type app-image --name $name --icon $icon --input $libs --main-jar $jar.Name --main-class $mainClass --dest $staging
Assert-Success 'jpackage'

Write-Host '3/3 Yerleştiriliyor...'
New-Item -ItemType Directory -Force $app | Out-Null
foreach ($part in "$name.exe", 'app', 'runtime') {
    if (Test-Path "$app\$part") { Remove-Item "$app\$part" -Recurse -Force }
    Move-Item "$staging\$name\$part" $app
}
# İlk üretimde projedeki kayıtlar ve API kimliği kopyalanır; sonrakilerde exe'nin kendi verisi korunur
if (-not (Test-Path "$app\data") -and (Test-Path "$PSScriptRoot\data")) {
    Copy-Item "$PSScriptRoot\data" "$app\data" -Recurse
}

Write-Host "Hazır: $app\$name.exe"
