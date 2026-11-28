$ErrorActionPreference = "Stop"
Write-Host "ScholarSphere setup: PostgreSQL connection" -ForegroundColor Cyan
Write-Host "Enter the password for PostgreSQL user 'postgres'. It will be written to the four local service properties files."
$secure = Read-Host "PostgreSQL password" -AsSecureString
$ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)
try { $dbPassword = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr) }
finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr) }
$services = @("auth-service", "content-service", "access-service", "usage-service")
foreach ($service in $services) {
  $path = Join-Path $PSScriptRoot ("backend\" + $service + "\src\main\resources\application.properties")
  if (!(Test-Path $path)) { throw "Could not find $path. Extract the ZIP fully, then run this script from the scholarsphere folder." }
  $content = Get-Content -LiteralPath $path -Raw
  $escaped = $dbPassword.Replace('\', '\\')
  $content = [regex]::Replace($content, '(?m)^spring\.datasource\.password=.*$', [System.Text.RegularExpressions.MatchEvaluator]{ param($m) 'spring.datasource.password=' + $escaped })
  Set-Content -LiteralPath $path -Value $content -Encoding UTF8
  Write-Host "Updated $service" -ForegroundColor Green
}
Write-Host "Setup complete. Import the six backend service folders into STS as Maven projects." -ForegroundColor Green
Write-Host "Start Eureka, Auth, Content, Access, Usage, then API Gateway." -ForegroundColor Cyan
