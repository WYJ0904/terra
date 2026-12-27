@echo off
setlocal
chcp 65001 >nul
set "ID=26.4.1-Fabric 0.20.1"
set "GAME=%APPDATA%\.minecraft\versions\%ID%"
set "JAR=Terra-1.0.0+mc26.4.1.jar"
pushd "%~dp0" || exit /b 1
if not exist "%GAME%\%ID%.json" goto missing
if not exist "%GAME%\mods\" goto missing
if not exist "%JAR%" goto missing
powershell.exe -NoProfile -Command "$ErrorActionPreference='Stop';function Get-TerraDigest($file){[BitConverter]::ToString([Security.Cryptography.SHA256]::Create().ComputeHash([IO.File]::ReadAllBytes($file))).Replace('-','')};$src=Get-Item -LiteralPath $env:JAR; $path=Join-Path $env:GAME 'mods';$dst=Join-Path $path $env:JAR; if((Get-TerraDigest $src.FullName) -ne 'A22E6F979C220E2E412A7A5A2AE2BF2C41459026FCCF9B2A3C6EB8BE5F74B4C1'){throw 'Unexpected jar hash'}; if(Test-Path -LiteralPath $dst){if((Get-TerraDigest $dst) -eq (Get-TerraDigest $src.FullName)){exit 0}; throw 'A different file already exists'}; if(Get-ChildItem -LiteralPath $path -Filter 'Terra-*.jar'){throw 'Check existing Terra versions first'}; [IO.File]::Copy($src.FullName,$dst,$false)"
if errorlevel 1 goto failed
echo Terra 1.0.0 installed in "%GAME%\mods"
echo 启动或重启此 Fabric 实例，创建新世界，在世界类型中选择 Terra。
goto done
:missing
echo 未找到对应游戏目录或同目录的 JAR。请查看中文安装说明。
goto failed
:failed
echo Installation stopped. No existing mod was overwritten.
popd
pause
exit /b 1
:done
popd
pause
exit /b 0
