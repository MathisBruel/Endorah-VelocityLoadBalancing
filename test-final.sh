#!/bin/bash

echo "=== Test Final du Load Balancing Optimisé ==="
echo ""

# Couleurs
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

echo -e "${BLUE}1. Compilation du plugin optimisé...${NC}"
./gradlew build

if [ $? -eq 0 ]; then
    echo -e "${GREEN}✅ Compilation réussie${NC}"
else
    echo -e "${RED}❌ Erreur de compilation${NC}"
    exit 1
fi

echo ""
echo -e "${BLUE}2. Installation du plugin optimisé...${NC}"
cp build/libs/VelocityLoadBalancing-1.0-SNAPSHOT.jar plugins/

echo -e "${BLUE}3. Application de la configuration optimisée...${NC}"
cp examples/optimized.conf plugins/VelocityLoadBalancing/loadbalancer.conf

echo ""
echo -e "${GREEN}✅ Plugin optimisé installé !${NC}"
echo ""
echo -e "${YELLOW}📊 Résultats Attendus :${NC}"
echo "✅ Distribution équitable des joueurs sur tous les serveurs"
echo "✅ Plus de boucles de connexion/déconnexion"
echo "✅ Moins de logs de debug (debug = false)"
echo "✅ Connexions stables et rapides"
echo "✅ Health checks fonctionnels"
echo ""
echo -e "${YELLOW}🎯 Distribution Cible :${NC}"
echo "Server1: 1-2 joueurs"
echo "Server2: 1-2 joueurs"
echo "Server3: 1-2 joueurs"
echo "Server4: 1-2 joueurs"
echo "Server5: 1-2 joueurs"
echo "etc..."
echo ""
echo -e "${YELLOW}📝 Instructions :${NC}"
echo "1. Redémarrez votre serveur Velocity"
echo "2. Connectez 10+ joueurs de test"
echo "3. Vérifiez la distribution avec: /lbal status"
echo "4. Les joueurs devraient être répartis équitablement"
echo ""
echo -e "${YELLOW}🔍 Logs à Surveiller :${NC}"
echo "- 'Selected server [serveur] for player: [nom]'"
echo "- 'Successfully connected player [nom] to server: [serveur]'"
echo "- Plus de messages 'ALREADY_CONNECTED' répétés"
echo "- Plus de messages 'No fallback servers available'"
echo ""
echo -e "${GREEN}🎉 Le load balancing devrait maintenant fonctionner parfaitement !${NC}"
