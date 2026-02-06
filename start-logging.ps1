# start-logging.ps1 - Script pour démarrer la stack de logging centralisé

Write-Host "=========================================" -ForegroundColor Cyan
Write-Host "📝 Démarrage du Logging Centralisé" -ForegroundColor Cyan
Write-Host "=========================================" -ForegroundColor Cyan
Write-Host ""

# Configuration
$COMPOSE_FILE = "docker-compose-logging.yml"

# Vérifier que Docker est disponible
if (!(Get-Command docker -ErrorAction SilentlyContinue)) {
    Write-Host "❌ Docker n'est pas installé ou n'est pas dans le PATH" -ForegroundColor Red
    exit 1
}

# Vérifier que docker-compose est disponible
if (!(Get-Command docker-compose -ErrorAction SilentlyContinue)) {
    Write-Host "❌ docker-compose n'est pas installé ou n'est pas dans le PATH" -ForegroundColor Red
    exit 1
}

Write-Host "🐳 Démarrage de la stack de logging..." -ForegroundColor Yellow

# Démarrer les services
docker-compose -f $COMPOSE_FILE up -d

if ($LASTEXITCODE -eq 0) {
    Write-Host ""
    Write-Host "✅ Stack de logging démarrée avec succès!" -ForegroundColor Green
    Write-Host ""
    
    # Attendre que les services soient prêts
    Write-Host "⏳ Attente que les services soient prêts..." -ForegroundColor Yellow
    Start-Sleep -Seconds 10
    
    # Vérifier Loki
    Write-Host ""
    Write-Host "Vérification de Loki..." -ForegroundColor Cyan
    try {
        $lokiResponse = Invoke-RestMethod -Uri "http://localhost:3100/ready" -Method Get -TimeoutSec 5
        Write-Host "✅ Loki est prêt" -ForegroundColor Green
    } catch {
        Write-Host "⚠️  Loki n'est pas encore prêt (peut prendre quelques secondes)" -ForegroundColor Yellow
    }
    
    # Vérifier Grafana
    Write-Host ""
    Write-Host "Vérification de Grafana..." -ForegroundColor Cyan
    try {
        $grafanaResponse = Invoke-WebRequest -Uri "http://localhost:3000" -Method Get -TimeoutSec 5 -UseBasicParsing
        if ($grafanaResponse.StatusCode -eq 200) {
            Write-Host "✅ Grafana est prêt" -ForegroundColor Green
        }
    } catch {
        Write-Host "⚠️  Grafana n'est pas encore prêt (peut prendre quelques secondes)" -ForegroundColor Yellow
    }
    
    Write-Host ""
    Write-Host "=========================================" -ForegroundColor Cyan
    Write-Host "📊 Accès aux Services" -ForegroundColor Cyan
    Write-Host "=========================================" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "🔹 Loki API       : http://localhost:3100" -ForegroundColor White
    Write-Host "🔹 Grafana        : http://localhost:3000" -ForegroundColor White
    Write-Host "   Credentials    : admin / admin123" -ForegroundColor Gray
    Write-Host ""
    Write-Host "=========================================" -ForegroundColor Cyan
    Write-Host "📝 Prochaines Étapes" -ForegroundColor Cyan
    Write-Host "=========================================" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "1. Ouvrir Grafana : http://localhost:3000" -ForegroundColor White
    Write-Host "2. Vérifier la datasource Loki (Configuration > Data Sources)" -ForegroundColor White
    Write-Host "3. Ouvrir le dashboard 'Microservices Logs'" -ForegroundColor White
    Write-Host "4. Démarrer vos microservices pour voir les logs" -ForegroundColor White
    Write-Host ""
    Write-Host "=========================================" -ForegroundColor Cyan
    Write-Host "🔧 Commandes Utiles" -ForegroundColor Cyan
    Write-Host "=========================================" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "Voir les logs          : docker-compose -f $COMPOSE_FILE logs -f" -ForegroundColor Gray
    Write-Host "Statut des services    : docker-compose -f $COMPOSE_FILE ps" -ForegroundColor Gray
    Write-Host "Arrêter la stack       : docker-compose -f $COMPOSE_FILE down" -ForegroundColor Gray
    Write-Host "Redémarrer un service  : docker-compose -f $COMPOSE_FILE restart loki" -ForegroundColor Gray
    Write-Host ""
    Write-Host "📚 Documentation complète : LOGGING.md" -ForegroundColor Cyan
    Write-Host ""
    
    # Ouvrir Grafana dans le navigateur
    Write-Host "🌐 Ouverture de Grafana dans le navigateur..." -ForegroundColor Yellow
    Start-Sleep -Seconds 2
    Start-Process "http://localhost:3000"
    
} else {
    Write-Host ""
    Write-Host "❌ Erreur lors du démarrage de la stack" -ForegroundColor Red
    Write-Host ""
    Write-Host "Vérifications à faire :" -ForegroundColor Yellow
    Write-Host "  1. Docker Desktop est démarré" -ForegroundColor Gray
    Write-Host "  2. Les ports 3000, 3100, 9080 sont disponibles" -ForegroundColor Gray
    Write-Host "  3. Les fichiers de configuration existent" -ForegroundColor Gray
    Write-Host ""
    Write-Host "Voir les logs : docker-compose -f $COMPOSE_FILE logs" -ForegroundColor Gray
    exit 1
}
