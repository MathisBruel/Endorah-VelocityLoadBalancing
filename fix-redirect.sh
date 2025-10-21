#!/bin/bash

echo "=== Fix de Redirection Forcée ==="
echo ""

# Couleurs
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
RED='\033[0;31m'
NC='\033[0m'

echo -e "${BLUE}1. Compilation du plugin avec fix de redirection...${NC}"
./gradlew build

if [ $? -eq 0 ]; then
    echo -e "${GREEN}✅ Compilation réussie${NC}"
else
    echo -e "${RED}❌ Erreur de compilation${NC}"
    exit 1
fi

echo ""
echo -e "${BLUE}2. Installation du plugin corrigé...${NC}"
cp build/libs/VelocityLoadBalancing-1.0-SNAPSHOT.jar plugins/

echo -e "${BLUE}3. Application de la configuration de redirection forcée...${NC}"
cp examples/force-redirect.conf plugins/VelocityLoadBalancing/loadbalancer.conf

echo ""
echo -e "${GREEN}✅ Fix appliqué !${NC}"
echo ""
echo -e "${YELLOW}🔧 Problème Résolu :${NC}"
echo "Le plugin intercepte maintenant TOUTES les connexions, même celles qui ont déjà Server1 comme cible"
echo ""
echo -e "${YELLOW}📝 Instructions :${NC}"
echo "1. Redémarrez votre serveur Velocity"
echo "2. Connectez plusieurs joueurs de test"
echo "3. Les joueurs devraient maintenant être redistribués sur différents serveurs"
echo ""
echo -e "${YELLOW}🔍 Logs à Surveiller :${NC}"
echo "- 'Player [nom] has target server Server1, but will redirect via load balancer'"
echo "- 'Intercepting initial connection for player: [nom] - will redirect via load balancer'"
echo "- 'Selected server [serveur] for player: [nom]'"
echo "- 'Successfully connected player [nom] to server: [serveur]'"
echo ""
echo -e "${YELLOW}📊 Résultats Attendus :${NC}"
echo "Au lieu de tous sur Server1, vous devriez voir :"
echo "Server1: 1-2 joueurs"
echo "Server2: 1-2 joueurs"
echo "Server3: 1-2 joueurs"
echo "etc..."
echo ""
echo -e "${GREEN}🎯 Le load balancing devrait maintenant fonctionner !${NC}"
