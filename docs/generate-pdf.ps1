# PowerShell script to convert Software Design Document to PDF
param(
    [string]$InputFile = "Software-Design-Document.md",
    [string]$OutputFile = "Software-Design-Document.pdf"
)

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Software Design Document - PDF Generator" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Check if input file exists
if (-not (Test-Path $InputFile)) {
    Write-Host "Error: $InputFile not found!" -ForegroundColor Red
    exit 1
}

# Check for Pandoc
try {
    $pandocVersion = pandoc --version
    Write-Host "Pandoc found!" -ForegroundColor Green
} catch {
    Write-Host "Pandoc is not installed!" -ForegroundColor Red
    Write-Host "Please install from: https://pandoc.org/installing.html" -ForegroundColor Yellow
    Write-Host "Or use Chocolatey: choco install pandoc" -ForegroundColor Yellow
    exit 1
}

Write-Host "Generating PDF from $InputFile..." -ForegroundColor Cyan
Write-Host "Output: $OutputFile" -ForegroundColor Cyan
Write-Host ""

try {
    pandoc $InputFile `
        --from markdown `
        --to pdf `
        --output $OutputFile `
        --toc `
        --toc-depth=3 `
        --number-sections `
        --highlight-style=tango `
        --variable geometry:margin=2.5cm `
        --variable fontsize=11pt `
        --metadata title="Software Design Document" `
        --metadata subtitle="Systeme de Gestion d Evenements" `
        --metadata author="Equipe Architecture" `
        --metadata date="1er fevrier 2026" `
        --verbose
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host ""
        Write-Host "PDF genere avec succes!" -ForegroundColor Green
        Write-Host "  File: $OutputFile" -ForegroundColor Green
        
        if (Test-Path $OutputFile) {
            $fileInfo = Get-Item $OutputFile
            $fileSizeMB = [math]::Round($fileInfo.Length / 1MB, 2)
            Write-Host "  Size: $fileSizeMB MB" -ForegroundColor Cyan
            
            Write-Host ""
            Write-Host "Ouverture du PDF..." -ForegroundColor Cyan
            Start-Process $OutputFile
        }
        
    } else {
        Write-Host "PDF generation failed!" -ForegroundColor Red
        Write-Host "Exit code: $LASTEXITCODE" -ForegroundColor Red
        exit 1
    }
    
} catch {
    Write-Host "Error generating PDF: $_" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Done!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
