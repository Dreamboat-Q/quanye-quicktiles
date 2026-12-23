param(
    [string]$SdkRoot = ''
)

$ErrorActionPreference = 'Stop'

if ([string]::IsNullOrWhiteSpace($SdkRoot)) {
    if ($env:ANDROID_HOME) {
        $SdkRoot = $env:ANDROID_HOME
    } elseif ($env:ANDROID_SDK_ROOT) {
        $SdkRoot = $env:ANDROID_SDK_ROOT
    } else {
        $SdkRoot = 'C:\Android\sdk'
    }
}
if (-not (Test-Path $SdkRoot)) {
    throw "Android SDK not found at '$SdkRoot'. Set ANDROID_HOME / ANDROID_SDK_ROOT or pass -SdkRoot."
}

$src = $PSScriptRoot
$root = if ((Split-Path -Leaf $PSScriptRoot) -eq 'source') { Split-Path -Parent $PSScriptRoot } else { $PSScriptRoot }
$out = Join-Path $root 'build'

$manifest = Get-Content (Join-Path $src 'AndroidManifest.xml') -Raw -Encoding UTF8
$m = [regex]::Match($manifest, 'android:versionName="([^"]+)"')
$version = if ($m.Success) { $m.Groups[1].Value } else { '1.0.0' }

$btDir = Get-ChildItem (Join-Path $SdkRoot 'build-tools') -Directory |
    Sort-Object { [version]($_.Name -replace '[^0-9.].*$', '') } -Descending |
    Select-Object -First 1
if (-not $btDir) { throw 'No Android build-tools found in SDK.' }
$bt = $btDir.FullName

$platform = Get-ChildItem (Join-Path $SdkRoot 'platforms') -Directory |
    Where-Object { $_.Name -match '^android-\d+$' } |
    Sort-Object { [int]($_.Name -replace 'android-', '') } -Descending |
    Select-Object -First 1
if (-not $platform) { throw 'No Android platform found in SDK.' }
$aj = Join-Path $platform.FullName 'android.jar'

Remove-Item -Recurse -Force "$out\gen", "$out\classes", "$out\dex" -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Path "$out\gen", "$out\classes", "$out\dex" -Force | Out-Null

& "$bt\aapt2.exe" compile --dir "$src\res" -o "$out\compiled_res.zip"
if ($LASTEXITCODE -ne 0) { throw 'aapt2 compile failed' }
& "$bt\aapt2.exe" link -o "$out\base.apk" -I $aj --manifest "$src\AndroidManifest.xml" "$out\compiled_res.zip" --java "$out\gen" --auto-add-overlay
if ($LASTEXITCODE -ne 0) { throw 'aapt2 link failed' }

$files = @()
$files += (Get-ChildItem -Recurse "$out\gen" -Filter *.java | ForEach-Object FullName)
$files += (Get-ChildItem -Recurse "$src\java" -Filter *.java | ForEach-Object FullName)
& javac -encoding UTF-8 -source 8 -target 8 -Xlint:-options -classpath $aj -d "$out\classes" $files
if ($LASTEXITCODE -ne 0) { throw 'javac failed' }

& "$bt\d8.bat" --release --lib $aj --min-api 29 --output "$out\dex" (Get-ChildItem -Recurse "$out\classes" -Filter *.class | ForEach-Object FullName)
if ($LASTEXITCODE -ne 0) { throw 'd8 failed' }

Copy-Item "$out\base.apk" "$out\unsigned.apk" -Force
python -c "import zipfile; z=zipfile.ZipFile(r'$out\unsigned.apk','a',zipfile.ZIP_DEFLATED); z.write(r'$out\dex\classes.dex','classes.dex'); z.close()"
if ($LASTEXITCODE -ne 0) { throw 'zip failed' }

& "$bt\zipalign.exe" -f 4 "$out\unsigned.apk" "$out\aligned.apk"
if ($LASTEXITCODE -ne 0) { throw 'zipalign failed' }

# 仅用于本地开发测试的签名密钥，不会提交到仓库；正式发布请替换为自己的签名。
if (-not (Test-Path "$out\qt.keystore")) {
    & keytool -genkeypair -keystore "$out\qt.keystore" -storepass android -keypass android -alias qt -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Quanye, OU=Tools, O=Local, L=Changsha, C=CN"
}

$apk = Join-Path $root "quicktiles-$version.apk"
& "$bt\apksigner.bat" sign --ks "$out\qt.keystore" --ks-pass pass:android --key-pass pass:android --out $apk "$out\aligned.apk"
if ($LASTEXITCODE -ne 0) { throw 'apksigner failed' }

& "$bt\apksigner.bat" verify --verbose $apk
Get-Item $apk | Select-Object FullName, Length, LastWriteTime
