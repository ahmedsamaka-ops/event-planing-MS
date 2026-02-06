#!/bin/bash
# test-resilience.sh - Script de test manuel pour vérifier les patterns de résilience

echo "========================================="
echo "Test de Résilience - Resilience4j"
echo "========================================="
echo ""

# Configuration
EVENT_SERVICE="http://localhost:8082"
RESERVATION_SERVICE="http://localhost:8083"
GATEWAY="http://localhost:8080"

# Couleurs
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Fonction pour obtenir un token
get_token() {
    echo "🔐 Récupération du token d'authentification..."
    TOKEN=$(curl -s -X POST http://localhost:8085/api/auth/login \
        -H "Content-Type: application/json" \
        -d '{"username":"admin","password":"admin123"}' | jq -r '.accessToken')
    
    if [ "$TOKEN" != "null" ] && [ ! -z "$TOKEN" ]; then
        echo -e "${GREEN}✅ Token obtenu${NC}"
    else
        echo -e "${RED}❌ Échec de l'authentification${NC}"
        exit 1
    fi
}

# Test 1: Circuit Breaker en état CLOSED (normal)
test_circuit_breaker_closed() {
    echo ""
    echo "========================================="
    echo "TEST 1: Circuit Breaker CLOSED (Normal)"
    echo "========================================="
    
    echo "Appel à /api/events/1/statistics..."
    RESPONSE=$(curl -s -w "\n%{http_code}" \
        -H "Authorization: Bearer $TOKEN" \
        "$EVENT_SERVICE/api/events/1/statistics")
    
    HTTP_CODE=$(echo "$RESPONSE" | tail -n1)
    
    if [ "$HTTP_CODE" = "200" ]; then
        echo -e "${GREEN}✅ Test réussi - Circuit CLOSED fonctionnel${NC}"
    else
        echo -e "${YELLOW}⚠️  Code HTTP: $HTTP_CODE${NC}"
    fi
    
    # Vérifier l'état du circuit breaker
    echo ""
    echo "État du circuit breaker:"
    curl -s -H "Authorization: Bearer $TOKEN" \
        "$EVENT_SERVICE/actuator/circuitbreakers" | jq '.circuitBreakers.reservationService.state'
}

# Test 2: Fallback (Service down)
test_fallback() {
    echo ""
    echo "========================================="
    echo "TEST 2: Fallback (Simuler service down)"
    echo "========================================="
    echo "⚠️  ATTENTION: Ce test nécessite que reservation-service soit arrêté"
    read -p "Arrêter reservation-service et appuyer sur Entrée..."
    
    echo "Appel avec service down..."
    RESPONSE=$(curl -s -w "\n%{http_code}" \
        -H "Authorization: Bearer $TOKEN" \
        "$EVENT_SERVICE/api/events/1/statistics")
    
    HTTP_CODE=$(echo "$RESPONSE" | tail -n1)
    BODY=$(echo "$RESPONSE" | head -n -1)
    
    echo "Réponse:"
    echo "$BODY" | jq '.'
    
    # Vérifier que reservationCount = 0 (fallback)
    RESERVATION_COUNT=$(echo "$BODY" | jq '.reservationCount')
    
    if [ "$RESERVATION_COUNT" = "0" ] && [ "$HTTP_CODE" = "200" ]; then
        echo -e "${GREEN}✅ Fallback fonctionnel (reservationCount = 0)${NC}"
    else
        echo -e "${RED}❌ Fallback non déclenché${NC}"
    fi
}

# Test 3: Circuit Breaker OPEN (défaillances répétées)
test_circuit_breaker_open() {
    echo ""
    echo "========================================="
    echo "TEST 3: Circuit Breaker OPEN"
    echo "========================================="
    echo "Envoi de 10 requêtes pour ouvrir le circuit..."
    
    for i in {1..10}; do
        curl -s -H "Authorization: Bearer $TOKEN" \
            "$EVENT_SERVICE/api/events/1/statistics" > /dev/null
        echo -n "."
    done
    
    echo ""
    echo "État du circuit breaker après 10 échecs:"
    STATE=$(curl -s -H "Authorization: Bearer $TOKEN" \
        "$EVENT_SERVICE/actuator/circuitbreakers" | jq -r '.circuitBreakers.reservationService.state')
    
    echo "État: $STATE"
    
    if [ "$STATE" = "OPEN" ] || [ "$STATE" = "HALF_OPEN" ]; then
        echo -e "${GREEN}✅ Circuit breaker OPEN/HALF_OPEN comme attendu${NC}"
    else
        echo -e "${YELLOW}⚠️  État: $STATE (peut nécessiter plus d'appels)${NC}"
    fi
}

# Test 4: Rate Limiter
test_rate_limiter() {
    echo ""
    echo "========================================="
    echo "TEST 4: Rate Limiter (10 requêtes/sec)"
    echo "========================================="
    echo "⚠️  Redémarrer reservation-service avant ce test"
    read -p "Appuyer sur Entrée pour continuer..."
    
    echo "Envoi de 15 requêtes simultanées (limite: 10/sec)..."
    
    SUCCESS=0
    FAILED=0
    
    for i in {1..15}; do
        HTTP_CODE=$(curl -s -w "%{http_code}" -o /dev/null \
            -H "Authorization: Bearer $TOKEN" \
            "$EVENT_SERVICE/api/events/1/statistics")
        
        if [ "$HTTP_CODE" = "200" ]; then
            ((SUCCESS++))
        else
            ((FAILED++))
        fi
    done
    
    echo ""
    echo "Résultats:"
    echo "  - Succès: $SUCCESS"
    echo "  - Échecs: $FAILED"
    
    if [ $FAILED -gt 0 ]; then
        echo -e "${GREEN}✅ Rate Limiter actif (certaines requêtes rejetées)${NC}"
    else
        echo -e "${YELLOW}⚠️  Toutes les requêtes ont réussi (Rate Limiter peut nécessiter ajustement)${NC}"
    fi
}

# Test 5: Gateway Circuit Breaker
test_gateway_circuit_breaker() {
    echo ""
    echo "========================================="
    echo "TEST 5: Gateway Circuit Breaker"
    echo "========================================="
    echo "⚠️  Arrêter event-service pour ce test"
    read -p "Appuyer sur Entrée pour continuer..."
    
    echo "Appel via le gateway avec service down..."
    RESPONSE=$(curl -s -w "\n%{http_code}" \
        -H "Authorization: Bearer $TOKEN" \
        "$GATEWAY/api/events/1")
    
    HTTP_CODE=$(echo "$RESPONSE" | tail -n1)
    BODY=$(echo "$RESPONSE" | head -n -1)
    
    echo "Réponse fallback du gateway:"
    echo "$BODY" | jq '.'
    
    if [ "$HTTP_CODE" = "503" ]; then
        echo -e "${GREEN}✅ Gateway fallback fonctionnel (503 Service Unavailable)${NC}"
    else
        echo -e "${YELLOW}⚠️  Code HTTP: $HTTP_CODE${NC}"
    fi
}

# Test 6: Métriques Actuator
test_actuator_metrics() {
    echo ""
    echo "========================================="
    echo "TEST 6: Métriques Actuator Resilience4j"
    echo "========================================="
    
    echo "Métriques disponibles:"
    curl -s -H "Authorization: Bearer $TOKEN" \
        "$EVENT_SERVICE/actuator/metrics" | \
        jq -r '.names[] | select(startswith("resilience4j"))'
    
    echo ""
    echo "État détaillé circuit breaker:"
    curl -s -H "Authorization: Bearer $TOKEN" \
        "$EVENT_SERVICE/actuator/circuitbreakers" | jq '.circuitBreakers.reservationService'
    
    echo ""
    echo "État rate limiters:"
    curl -s -H "Authorization: Bearer $TOKEN" \
        "$EVENT_SERVICE/actuator/ratelimiters" | jq '.'
}

# Menu principal
show_menu() {
    echo ""
    echo "========================================="
    echo "Menu de Test"
    echo "========================================="
    echo "1. Test 1: Circuit Breaker CLOSED"
    echo "2. Test 2: Fallback (service down)"
    echo "3. Test 3: Circuit Breaker OPEN"
    echo "4. Test 4: Rate Limiter"
    echo "5. Test 5: Gateway Circuit Breaker"
    echo "6. Test 6: Métriques Actuator"
    echo "7. Exécuter tous les tests"
    echo "0. Quitter"
    echo ""
    read -p "Choisir un test (0-7): " choice
    
    case $choice in
        1) test_circuit_breaker_closed ;;
        2) test_fallback ;;
        3) test_circuit_breaker_open ;;
        4) test_rate_limiter ;;
        5) test_gateway_circuit_breaker ;;
        6) test_actuator_metrics ;;
        7)
            test_circuit_breaker_closed
            test_fallback
            test_circuit_breaker_open
            test_rate_limiter
            test_gateway_circuit_breaker
            test_actuator_metrics
            ;;
        0) exit 0 ;;
        *) echo -e "${RED}Choix invalide${NC}" ;;
    esac
    
    show_menu
}

# Point d'entrée
main() {
    get_token
    show_menu
}

# Vérifier si jq est installé
if ! command -v jq &> /dev/null; then
    echo -e "${RED}❌ Erreur: jq n'est pas installé${NC}"
    echo "Installation : sudo apt-get install jq (Linux) ou brew install jq (Mac)"
    exit 1
fi

main
