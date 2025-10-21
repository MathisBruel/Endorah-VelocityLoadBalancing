#!/bin/bash

echo "=== Test du Fix du Load Balancing ==="
echo ""

# Couleurs
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

echo -e "${BLUE}1. Compilation du plugin avec le fix...${NC}"
./gradlew build

if [ $? -eq 0 ]; then
    echo -e "${GREEN}✅ Compilation réussie${NC}"
else
    echo -e "${RED}❌ Erreur de compilation${NC}"
    exit 1
fi

echo ""
echo -e "${BLUE}2. Installation du plugin mis à jour...${NC}"
cp build/libs/VelocityLoadBalancing-1.0-SNAPSHOT.jar plugins/

echo -e "${BLUE}3. Application de la configuration de test...${NC}"
cp examples/test-fix.conf plugins/VelocityLoadBalancing/loadbalancer.conf

echo ""
echo -e "${GREEN}✅ Plugin mis à jour avec le fix !${NC}"
echo ""
echo -e "${YELLOW}📝 Instructions de test :${NC}"
echo "1. Redémarrez votre serveur Velocity"
echo "2. Connectez plusieurs joueurs de test"
echo "3. Vérifiez les logs pour voir la distribution"
echo "4. Les joueurs devraient maintenant être distribués sur différents serveurs"
echo ""
echo -e "${YELLOW}🔍 Logs à surveiller :${NC}"
echo "- 'Intercepting initial connection for player: [nom] - will redirect via load balancer'"
echo "- 'Selected server [serveur] for player: [nom]'"
echo "- 'Successfully connected player [nom] to server: [serveur]'"
echo ""
echo -e "${YELLOW}🚫 Logs d'erreur à éviter :${NC}"
echo "- Plus de boucles de connexion/déconnexion"
echo "- Plus de messages 'CONNECTION_IN_PROGRESS' répétés"
echo "- Plus de 'No fallback servers available'"
echo ""
echo -e "${YELLOW}⚠️  Si le problème persiste :${NC}"
echo "1. Vérifiez que tous vos serveurs Server1-Server10 existent"
echo "2. Vérifiez que les serveurs sont accessibles"
echo "3. Consultez les logs d'erreur pour plus de détails"
echo "4. Redémarrez complètement le serveur Velocity"
