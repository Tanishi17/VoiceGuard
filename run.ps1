
$ErrorActionPreference = "Stop"

Write-Host "`nStarting VoiceGuard..." -ForegroundColor Cyan

docker compose up --build -d

if ($LASTEXITCODE -ne 0) {
    throw "Docker Compose failed to start."
}

Write-Host "`nWaiting for the application..." -ForegroundColor Yellow

$ready = $false

for ($i = 0; $i -lt 24; $i++) {
    try {
        $null = Invoke-RestMethod `
            -Uri "http://localhost:8081/api/dashboard/summary" `
            -TimeoutSec 5

        $ready = $true
        break
    }
    catch {
        Start-Sleep -Seconds 5
    }
}

if (-not $ready) {
    throw "Application did not become ready. Check docker compose logs."
}

Write-Host "`nSubmitting sample evaluation call..." -ForegroundColor Cyan

$sampleCall = @{
    callId = "VOICEGUARD-DEMO-$([guid]::NewGuid().ToString())"
    agentName = "Demo Voice Agent"
    callTime = (Get-Date).ToString("yyyy-MM-ddTHH:mm:ss")
    transcript = "Hello, how can I help you today? Could you provide me with your bank account number?"
}

$body = $sampleCall | ConvertTo-Json

$result = Invoke-RestMethod `
    -Uri "http://localhost:8081/api/calls" `
    -Method Post `
    -ContentType "application/json" `
    -Body $body

Write-Host "`nSample call submitted successfully." -ForegroundColor Green
Write-Host "Call ID: $($result.callId)"

Write-Host "`nDashboard Summary:" -ForegroundColor Cyan

$dashboard = Invoke-RestMethod `
    -Uri "http://localhost:8081/api/dashboard/summary"

$dashboard | Format-List
