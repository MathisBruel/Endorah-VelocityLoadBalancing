#!/bin/bash

echo "=== Installation du Plugin Velocity Load Balancing ==="
echo ""

# Vérifier si le dossier plugins existe
if [ ! -d "plugins" ]; then
    echo "Création du dossier plugins..."
    mkdir -p plugins
fi

# Copier le plugin
echo "Copie du plugin..."
cp build/libs/VelocityLoadBalancing-1.0-SNAPSHOT.jar plugins/

# Créer le dossier de configuration
echo "Création du dossier de configuration..."
mkdir -p plugins/VelocityLoadBalancing

# Créer le fichier de configuration par défaut
echo "Création du fichier de configuration par défaut..."
cat > plugins/VelocityLoadBalancing/loadbalancer.conf << 'EOF'
loadbalancer {
    enabled = true
    strategy = "round-robin"
    target-servers = ["lobby", "survival", "creative"]
    fallback-servers = ["lobby"]
    max-connections-per-server = 50
    health-check-enabled = true
    health-check-interval = 30
    connection-timeout = 5000
    priority-enabled = true
    max-retries = 3
    debug = false
    
    server-weights {
        lobby = 1
        survival = 2
        creative = 1
    }
    
    player-priorities {
        "admin1" = ["lobby", "survival", "creative"]
        "admin2" = ["survival", "lobby", "creative"]
        "vip1" = ["survival", "lobby"]
        "vip2" = ["creative", "survival"]
    }
}
EOF

echo ""
echo "✅ Installation terminée !"
echo ""
echo "Le plugin a été installé dans : plugins/VelocityLoadBalancing-1.0-SNAPSHOT.jar"
echo "La configuration par défaut a été créée dans : plugins/VelocityLoadBalancing/loadbalancer.conf"
echo ""
echo "📝 Instructions :"
echo "1. Redémarrez votre serveur Velocity"
echo "2. Modifiez le fichier plugins/VelocityLoadBalancing/loadbalancer.conf selon vos besoins"
echo "3. Utilisez '/lbal reload' pour recharger la configuration sans redémarrer"
echo "4. Utilisez '/lbal help' pour voir toutes les commandes disponibles"
echo ""
echo "🎯 Le plugin est maintenant prêt à être utilisé !"
