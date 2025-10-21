#!/bin/bash

echo "=== Test de Redirection par Event ServerPreConnect ==="
echo ""

# Couleurs
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
RED='\033[0;31m'
NC='\033[0m'

echo -e "${BLUE}1. Compilation du plugin avec redirection par event...${NC}"
./gradlew build

if [ $? -eq 0 ]; then
    echo -e "${GREEN}✅ Compilation réussie${NC}"
else
    echo -e "${RED}❌ Erreur de compilation${NC}"
    exit 1
fi

echo ""
echo -e "${BLUE}2. Installation du plugin avec nouvelle approche...${NC}"
cp build/libs/VelocityLoadBalancing-1.0-SNAPSHOT.jar plugins/

echo -e "${BLUE}3. Application de la configuration de test...${NC}"
cp examples/force-redirect.conf plugins/VelocityLoadBalancing/loadbalancer.conf

echo ""
echo -e "${GREEN}✅ Plugin avec redirection par event installé !${NC}"
echo ""
echo -e "${YELLOW}🔧 Nouvelle Approche :${NC}"
echo "Le plugin modifie maintenant directement l'event ServerPreConnect"
echo "au lieu d'essayer de reconnecter après coup"
echo ""
echo -e "${YELLOW}📝 Instructions :${NC}"
echo "1. Redémarrez votre serveur Velocity"
echo "2. Connectez plusieurs joueurs de test"
echo "3. Les joueurs devraient maintenant être connectés aux serveurs sélectionnés"
echo ""
echo -e "${YELLOW}🔍 Logs à Surveiller :${NC}"
echo "- 'Intercepting connection for player: [nom] - will redirect via load balancer'"
echo "- 'Selected server [serveur] for player: [nom]'"
echo "- 'Player [nom] successfully connected to server: [serveur]'"
echo ""
echo -e "${YELLOW}📊 Résultats Attendus :${NC}"
echo "Au lieu de tous sur Server1, vous devriez voir :"
echo "Server1: 1-2 joueurs"
echo "Server2: 1-2 joueurs"
echo "Server3: 1-2 joueurs"
echo "etc..."
echo ""
echo -e "${YELLOW}🚫 Logs d'Erreur à Éviter :${NC}"
echo "- 'Player [nom] connected to Server1 instead of expected Server2'"
echo "- Tous les joueurs sur le même serveur"
echo ""
echo -e "${GREEN}🎯 Cette approche devrait enfin fonctionner !${NC}"
