param(
    [string]$DbHost = 'localhost',
    [int]$DbPort = 3306,
    [string]$DbName = 'powerbank_data_structures',
    [string]$DbUser = 'root'
)

$ErrorActionPreference = 'Stop'

# This script normally lives under backend/src/main/java/datastructure. Some
# users copy the data-structure folder out of the repository, so do not assume
# that a fixed number of parent directories leads to the Maven project.
$backendRoot = $null
$candidate = [IO.DirectoryInfo]::new($PSScriptRoot)
while ($null -ne $candidate) {
    if (Test-Path -LiteralPath (Join-Path $candidate.FullName 'pom.xml') -PathType Leaf) {
        $backendRoot = $candidate.FullName
        break
    }
    $candidate = $candidate.Parent
}

# If the folder was copied beside the main repository (for example,
# G:\project\datastructure beside G:\project\PowerBankStations), locate the
# backend pom there. This lets the standalone copy reuse the project's actual
# dependency configuration and DataStructureGUI sources.
if (-not $backendRoot) {
    $parentDirectory = Split-Path -Parent $PSScriptRoot
    $backendCandidates = @(Get-ChildItem -LiteralPath $parentDirectory -Directory -ErrorAction SilentlyContinue |
        ForEach-Object {
            $pom = Join-Path $_.FullName 'backend\pom.xml'
            if (Test-Path -LiteralPath $pom -PathType Leaf) { Join-Path $_.FullName 'backend' }
        })

    if ($backendCandidates.Count -eq 1) {
        $backendRoot = $backendCandidates[0]
    }
}

if (-not $backendRoot) {
    throw "Cannot find the PowerBank Stations Maven project. Open the full project, or place this data-structure folder beside the project folder that contains backend\pom.xml."
}

$passwordFile = Join-Path $backendRoot '.datastructure-db-password.xml'
$hadDsPassword = Test-Path Env:DS_DB_PASSWORD
$oldDsPassword = $env:DS_DB_PASSWORD

try {
    $securePassword = $null
    if (-not [string]::IsNullOrWhiteSpace($env:DS_DB_PASSWORD)) {
        $securePassword = ConvertTo-SecureString $env:DS_DB_PASSWORD -AsPlainText -Force
    } elseif (-not [string]::IsNullOrWhiteSpace($env:DB_PASSWORD)) {
        $securePassword = ConvertTo-SecureString $env:DB_PASSWORD -AsPlainText -Force
        $securePassword | Export-Clixml -LiteralPath $passwordFile
    } elseif (Test-Path -LiteralPath $passwordFile -PathType Leaf) {
        $securePassword = Import-Clixml -LiteralPath $passwordFile
    } else {
        $securePassword = Read-Host 'MySQL password (saved encrypted for this Windows account)' -AsSecureString
        $securePassword | Export-Clixml -LiteralPath $passwordFile
    }

    $pointer = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($securePassword)
    try { $env:DS_DB_PASSWORD = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($pointer) }
    finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($pointer) }

    $env:DS_DB_HOST = $DbHost
    $env:DS_DB_PORT = [string]$DbPort
    $env:DS_DB_NAME = $DbName
    $env:DS_DB_USER = $DbUser
    Set-Location -LiteralPath $backendRoot
    mvn -DskipTests spring-boot:run '-Dspring-boot.run.main-class=datastructure.DataStructureGUI'
    if ($LASTEXITCODE -ne 0) { throw "GUI launcher failed with exit code $LASTEXITCODE." }
} finally {
    if ($hadDsPassword) { $env:DS_DB_PASSWORD = $oldDsPassword }
    else { Remove-Item Env:DS_DB_PASSWORD -ErrorAction SilentlyContinue }
}
