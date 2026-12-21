$MavenArguments = $args


$ErrorActionPreference = 'Stop'
$mavenVersion = '3.9.12'
$distributionName = "apache-maven-$mavenVersion"
$mavenHome = Join-Path $env:USERPROFILE ".m2\wrapper\dists\$distributionName"
$mavenCommand = Join-Path $mavenHome "$distributionName\bin\mvn.cmd"

if (-not (Test-Path -LiteralPath $mavenCommand -PathType Leaf)) {
    $null = New-Item -ItemType Directory -Path $mavenHome -Force
    $archive = Join-Path $mavenHome "$distributionName-bin.zip"
    $url = "https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/$mavenVersion/$distributionName-bin.zip"
    Write-Host "Downloading Apache Maven $mavenVersion..."
    Invoke-WebRequest -Uri $url -OutFile $archive
    Expand-Archive -LiteralPath $archive -DestinationPath $mavenHome -Force
}

if (-not (Test-Path -LiteralPath $mavenCommand -PathType Leaf)) {
    throw "Maven was not found at $mavenCommand after extraction."
}

& $mavenCommand @MavenArguments
exit $LASTEXITCODE
