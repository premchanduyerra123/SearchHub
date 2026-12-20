param(
    [Parameter(Mandatory = $true)][string]$AccessToken,
    [string]$BaseUrl = 'http://localhost:8082',
    [int]$Runs = 60
)
if ($Runs -lt 1) {
    throw 'Runs must be positive.'
}

$headers = @{ Authorization = "Bearer $AccessToken" }
$url = "$BaseUrl/api/products/search?page=0&size=20"
1..5 | ForEach-Object { $null = Invoke-RestMethod -Uri $url -Headers $headers }
$measurements = for ($i = 0; $i -lt $Runs; $i++) {
    $watch = [System.Diagnostics.Stopwatch]::StartNew()
    $null = Invoke-RestMethod -Uri $url -Headers $headers
    $watch.Stop()
    $watch.Elapsed.TotalMilliseconds
}
$sorted = @($measurements | Sort-Object)
function Percentile([double]$p) {
    $sorted[[Math]::Ceiling($p * $sorted.Count) - 1]
}

[PSCustomObject]@{
    Runs = $Runs
    P50Ms = (Percentile 0.50)
    P95Ms = (Percentile 0.95)
    MaxMs = $sorted[-1]
    Query = 'active products, page 0, size 20'
} | Format-List
