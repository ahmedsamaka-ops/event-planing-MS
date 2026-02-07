# start-monitoring.ps1 - Script pour démarrer la stack de monitoring (Prometheus + Grafana)

Write-Host "=========================================" -ForegroundColor Cyan
Write-Host "📊 Démarrage du Monitoring Stack" -ForegroundColor Cyan
Write-Host "=========================================" -ForegroundColor Cyan
Write-Host ""

# Configuration
$COMPOSE_FILE = "docker-compose-monitoring.yml"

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

Write-Host "🐳 Démarrage de la stack de monitoring..." -ForegroundColor Yellow

# Démarrer les services
docker-compose -f $COMPOSE_FILE up -d

if ($LASTEXITCODE -eq 0) {
    Write-Host ""
    Write-Host "✅ Stack de monitoring démarrée avec succès!" -ForegroundColor Green
    Write-Host ""
    
    # Attendre que les services soient prêts
    Write-Host "⏳ Attente que les services soient prêts..." -ForegroundColor Yellow
    Start-Sleep -Seconds 10
    
    # Vérifier Prometheus
    Write-Host ""
    Write-Host "Vérification de Prometheus..." -ForegroundColor Cyan
    try {
        $prometheusResponse = Invoke-WebRequest -Uri "http://localhost:9090/-/healthy" -Method Get -TimeoutSec 5 -UseBasicParsing
        if ($prometheusResponse.StatusCode -eq 200) {
            Write-Host "✅ Prometheus est prêt" -ForegroundColor Green
        }
    } catch {
        Write-Host "⚠️  Prometheus n'est pas encore prêt (peut prendre quelques secondes)" -ForegroundColor Yellow
    }
    
    # Vérifier Grafana
    Write-Host ""
    Write-Host "Vérification de Grafana..." -ForegroundColor Cyan
    try {
        $grafanaResponse = Invoke-WebRequest -Uri "http://localhost:3001" -Method Get -TimeoutSec 5 -UseBasicParsing
        if ($grafanaResponse.StatusCode -eq 200) {
            Write-Host "✅ Grafana est prêt" -ForegroundColor Green
        }
    } catch {
        Write-Host "⚠️  Grafana n'est pas encore prêt (peut prendre quelques secondes)" -ForegroundColor Yellow
    }
    
    # Vérifier Alertmanager
    Write-Host ""
    Write-Host "Vérification d'Alertmanager..." -ForegroundColor Cyan
    try {
        $alertmanagerResponse = Invoke-WebRequest -Uri "http://localhost:9093/-/healthy" -Method Get -TimeoutSec 5 -UseBasicParsing
        if ($alertmanagerResponse.StatusCode -eq 200) {
            Write-Host "✅ Alertmanager est prêt" -ForegroundColor Green
        }
    } catch {
        Write-Host "⚠️  Alertmanager n'est pas encore prêt" -ForegroundColor Yellow
    }
    
    Write-Host ""
    Write-Host "=========================================" -ForegroundColor Cyan
    Write-Host "📊 Accès aux Services" -ForegroundColor Cyan
    Write-Host "=========================================" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "🔹 Prometheus     : http://localhost:9090" -ForegroundColor White
    Write-Host "🔹 Grafana        : http://localhost:3001" -ForegroundColor White
    Write-Host "   Credentials    : admin / admin123" -ForegroundColor Gray
    Write-Host "🔹 Alertmanager   : http://localhost:9093" -ForegroundColor White
    Write-Host "🔹 Node Exporter  : http://localhost:9100/metrics" -ForegroundColor White
    Write-Host ""
    Write-Host "=========================================" -ForegroundColor Cyan
    Write-Host "🎯 Vérification des Targets" -ForegroundColor Cyan
    Write-Host "=========================================" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "Vérifier que tous les services sont UP:" -ForegroundColor Yellow
    Write-Host "http://localhost:9090/targets" -ForegroundColor White
    Write-Host ""
    Write-Host "Services à monitorer:" -ForegroundColor Cyan
    Write-Host "  ✓ discovery-server    (8761)" -ForegroundColor Gray
    Write-Host "  ✓ api-gateway         (8080)" -ForegroundColor Gray
    Write-Host "  ✓ auth-service        (8085)" -ForegroundColor Gray
    Write-Host "  ✓ event-service       (8082)" -ForegroundColor Gray
    Write-Host "  ✓ reservation-service (8083)" -ForegroundColor Gray
    Write-Host "  ✓ client-service      (8084)" -ForegroundColor Gray
    Write-Host ""
    Write-Host "=========================================" -ForegroundColor Cyan
    Write-Host "📝 Prochaines Étapes" -ForegroundColor Cyan
    Write-Host "=========================================" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "1. Vérifier Prometheus targets : http://localhost:9090/targets" -ForegroundColor White
    Write-Host "2. Ouvrir Grafana : http://localhost:3001" -ForegroundColor White
    Write-Host "3. Vérifier la datasource Prometheus (Configuration > Data Sources)" -ForegroundColor White
    Write-Host "4. Importer/créer les dashboards" -ForegroundColor White
    Write-Host "5. Vérifier les alertes : http://localhost:9093" -ForegroundColor White
    Write-Host ""
    Write-Host "=========================================" -ForegroundColor Cyan
    Write-Host "🔧 Commandes Utiles" -ForegroundColor Cyan
    Write-Host "=========================================" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "Voir les logs          : docker-compose -f $COMPOSE_FILE logs -f" -ForegroundColor Gray
    Write-Host "Statut des services    : docker-compose -f $COMPOSE_FILE ps" -ForegroundColor Gray
    Write-Host "Arrêter la stack       : docker-compose -f $COMPOSE_FILE down" -ForegroundColor Gray
    Write-Host "Redémarrer Prometheus  : docker-compose -f $COMPOSE_FILE restart prometheus" -ForegroundColor Gray
    Write-Host "Recharger config       : curl -X POST http://localhost:9090/-/reload" -ForegroundColor Gray
    Write-Host ""
    Write-Host "📚 Documentation complète : MONITORING.md" -ForegroundColor Cyan
    Write-Host ""
    
    # Ouvrir Prometheus dans le navigateur
    Write-Host "🌐 Ouverture de Prometheus dans le navigateur..." -ForegroundColor Yellow
    Start-Sleep -Seconds 2
    Start-Process "http://localhost:9090/targets"
    
    # Ouvrir Grafana après 3 secondes
    Start-Sleep -Seconds 3
    Write-Host "🌐 Ouverture de Grafana dans le navigateur..." -ForegroundColor Yellow
    Start-Process "http://localhost:3001"
    
} else {
    Write-Host ""
    Write-Host "❌ Erreur lors du démarrage de la stack" -ForegroundColor Red
    Write-Host ""
    Write-Host "Vérifications à faire :" -ForegroundColor Yellow
    Write-Host "  1. Docker Desktop est démarré" -ForegroundColor Gray
    Write-Host "  2. Les ports 9090, 3001, 9093, 9100 sont disponibles" -ForegroundColor Gray
    Write-Host "  3. Les fichiers de configuration existent" -ForegroundColor Gray
    Write-Host ""
    Write-Host "Voir les logs : docker-compose -f $COMPOSE_FILE logs" -ForegroundColor Gray
    exit 1
}
