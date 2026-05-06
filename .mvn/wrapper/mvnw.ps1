param(
    [Parameter(ValueFromRemainingArguments = $true)]
    [string[]]$WrapperArgs
)

$script:ErrorActionPreference = 'Stop'

$wrapperDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$projectDir = Split-Path -Parent (Split-Path -Parent $wrapperDir)
$wrapperJar = Join-Path $wrapperDir 'maven-wrapper.jar'
$wrapperProps = Join-Path $wrapperDir 'maven-wrapper.properties'

if (-not (Test-Path $wrapperProps)) {
    Write-Error "Maven wrapper properties file not found: $wrapperProps"
}

if (-not (Test-Path $wrapperJar)) {
    Write-Host '[INFO] Maven wrapper JAR not found. Downloading...'
    $wrapperUrl = (Get-Content $wrapperProps | Where-Object { $_ -like 'wrapperUrl=*' } | Select-Object -First 1)
    if (-not $wrapperUrl) {
        throw 'wrapperUrl is missing in maven-wrapper.properties'
    }

    $url = $wrapperUrl.Substring('wrapperUrl='.Length)
    Invoke-WebRequest -UseBasicParsing -Uri $url -OutFile $wrapperJar
}

$javaExe = $null
if ($env:JAVA_HOME -and (Test-Path (Join-Path $env:JAVA_HOME 'bin/java.exe'))) {
    $javaExe = Join-Path $env:JAVA_HOME 'bin/java.exe'
} else {
    $javaExe = (Get-Command java).Source
}

if (-not $javaExe) {
    throw 'Java runtime not found. Install JDK 21+ or set JAVA_HOME.'
}

& $javaExe -classpath $wrapperJar "-Dmaven.multiModuleProjectDirectory=$projectDir" org.apache.maven.wrapper.MavenWrapperMain @WrapperArgs
exit $LASTEXITCODE
