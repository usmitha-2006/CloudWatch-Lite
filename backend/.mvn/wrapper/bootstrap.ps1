# Downloads Maven once (see maven-wrapper.properties) and prints the folder it lives in.
$ErrorActionPreference = 'Stop'
$ProgressPreference = 'SilentlyContinue'
$props = Get-Content (Join-Path $PSScriptRoot 'maven-wrapper.properties')
$url = (($props | Where-Object { $_ -like 'distributionUrl=*' }) -replace '^distributionUrl=', '').Trim()
$name = [IO.Path]::GetFileName($url) -replace '-bin\.zip$', ''
$userHome = if ($env:MAVEN_USER_HOME) { $env:MAVEN_USER_HOME } else { Join-Path $env:USERPROFILE '.m2' }
$root = Join-Path $userHome 'wrapper\dists'
$mavenHome = Join-Path $root $name
if (-not (Test-Path (Join-Path $mavenHome 'bin\mvn.cmd'))) {
  [Console]::Error.WriteLine("Downloading Maven $name ...")
  New-Item -ItemType Directory -Force -Path $root | Out-Null
  [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
  $zip = Join-Path ([IO.Path]::GetTempPath()) "$name.zip"
  Invoke-WebRequest -Uri $url -OutFile $zip -UseBasicParsing
  $tmp = Join-Path $root "$name.tmp"
  if (Test-Path $tmp) { Remove-Item -Recurse -Force $tmp }
  Expand-Archive -Path $zip -DestinationPath $tmp -Force
  if (Test-Path $mavenHome) { Remove-Item -Recurse -Force $mavenHome }
  Move-Item (Join-Path $tmp $name) $mavenHome
  Remove-Item -Recurse -Force $tmp
  Remove-Item -Force $zip
}
Write-Output $mavenHome
