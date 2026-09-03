param(
    [Parameter(Mandatory=$true)]
    [string[]]$Sources,
    [string]$OutputJar = ""
)

# 方案 A 单类更新：编译指定源文件，更新进成品 jar。
# 不改动未指定的类，只打补丁你改动的部分。默认输出到 build/out 副本。

$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
$javac = Join-Path $env:JAVA_HOME "bin\javac.exe"
$jar = Join-Path $env:JAVA_HOME "bin\jar.exe"
$proj = Split-Path $MyInvocation.MyCommand.Path -Parent
$srcRoot = Join-Path $proj "src\main\java"
$mods = "D:\minecraft\Plain Craft Launcher 2\.minecraft\versions\【云游四海】WAYFARING\mods"
$mcj = "D:\minecraft\修补mod\源码-可编译版\autotune-0.1.22.17\.gradle\loom-cache\minecraftMaven\net\minecraft\minecraft-merged-1f41cc418e\1.21.1-loom.mappings.1_21_1.layered+hash.40359-v2\minecraft-merged-1f41cc418e-1.21.1-loom.mappings.1_21_1.layered+hash.40359-v2.jar"
$gson = "D:\minecraft\Plain Craft Launcher 2\.minecraft\libraries\com\google\code\gson\gson\2.10.1\gson-2.10.1.jar"
$loader = "D:\minecraft\Plain Craft Launcher 2\.minecraft\libraries\net\fabricmc\fabric-loader\0.19.3\fabric-loader-0.19.3.jar"
$cloth = Join-Path $mods "cloth-config-15.0.140-fabric.jar"
$modmenu = Join-Path $mods "[模组菜单] modmenu-11.0.4.jar"

$classpath = @($mcj, $gson, $loader, $cloth, $modmenu) -join ";"
$classesDir = Join-Path $proj "build\patch-classes"
New-Item -ItemType Directory -Force -Path $classesDir | Out-Null

Write-Host "== 编译源文件 =="
$absSources = $Sources | ForEach-Object {
    if ([System.IO.Path]::IsPathRooted($_)) { $_ } else { Join-Path $srcRoot $_ }
}
& $javac -encoding UTF-8 -cp $classpath -d $classesDir $absSources
if ($LASTEXITCODE -ne 0) { throw "javac 编译失败" }

if ([string]::IsNullOrWhiteSpace($OutputJar)) {
    $clientJar = Join-Path $mods "plaincraft-autotune-0.1.22.17-auto-hardware-local.jar"
    $outDir = Join-Path $proj "build\out"
    New-Item -ItemType Directory -Force -Path $outDir | Out-Null
    $OutputJar = Join-Path $outDir (Split-Path $clientJar -Leaf)
    Copy-Item -LiteralPath $clientJar -Destination $OutputJar -Force
    Write-Host "== 未指定 -OutputJar，已输出到副本: $OutputJar =="
}

Write-Host "== 更新成品 jar: $OutputJar =="
& $jar uf $OutputJar -C $classesDir .
if ($LASTEXITCODE -ne 0) { throw "jar 更新失败" }
Write-Host "== 完成 =="
