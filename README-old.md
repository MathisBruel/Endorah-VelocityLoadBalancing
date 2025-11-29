# Velocity Load Balancing Plugin

Un plugin de load balancing complet et paramétrable pour Velocity Paper, permettant de distribuer automatiquement les joueurs entre plusieurs serveurs selon des stratégies configurables.

## Fonctionnalités

### 🚀 Stratégies de Load Balancing
- **Round Robin** : Distribution équitable entre les serveurs
- **Least Connections** : Sélection du serveur avec le moins de joueurs connectés
- **Weighted Round Robin** : Distribution pondérée selon des poids configurables
- **Random** : Sélection aléatoire d'un serveur

### ⚙️ Configuration Flexible
- Configuration HOCON complète et modifiable
- Activation/désactivation du load balancer
- Configuration des serveurs cibles et de fallback
- Limitation du nombre de connexions par serveur
- Système de health check configurable

### 👥 Système de Priorisation
- Priorisation par pseudo de joueur
- Configuration de serveurs préférés par joueur
- Gestion des priorités en temps réel

### 🛠️ Commandes de Gestion
- `/lbal status` - Afficher le statut du load balancer
- `/lbal strategy [nom]` - Changer la stratégie de load balancing
- `/lbal priority add <joueur> <serveurs>` - Ajouter une priorité pour un joueur
- `/lbal priority remove <joueur>` - Supprimer une priorité
- `/lbal priority list` - Lister toutes les priorités
- `/lbal reload` - Recharger la configuration
- `/lbal connect <joueur>` - Connecter un joueur manuellement

## Installation

### Méthode Automatique (Recommandée)
1. Compilez le plugin : `./gradlew build`
2. Exécutez le script d'installation : `./install.sh`
3. Redémarrez votre serveur Velocity

### Gestion des Configurations
Utilisez le script de gestion des configurations pour faciliter la maintenance :

```bash
# Lister les configurations disponibles
./config-manager.sh list

# Utiliser une configuration d'exemple
./config-manager.sh use basic

# Sauvegarder la configuration actuelle
./config-manager.sh backup

# Valider la syntaxe de la configuration
./config-manager.sh validate

# Éditer la configuration
./config-manager.sh edit
```

### Méthode Manuelle
1. Téléchargez le plugin et placez-le dans le dossier `plugins` de votre serveur Velocity
2. Créez le dossier `plugins/VelocityLoadBalancing/`
3. Créez le fichier `plugins/VelocityLoadBalancing/loadbalancer.conf` avec la configuration par défaut
4. Redémarrez le serveur

## Configuration

### 📋 Documentation Complète
- **[CONFIGURATION.md](CONFIGURATION.md)** - Documentation détaillée de tous les paramètres
- **[examples/](examples/)** - Exemples de configuration pour différents scénarios

### Fichier de Configuration

Le fichier `loadbalancer.conf` contient toute la configuration du plugin :

```hocon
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
```

### Paramètres de Configuration

- **enabled** : Active/désactive le load balancer
- **strategy** : Stratégie de load balancing à utiliser
- **target-servers** : Liste des serveurs cibles pour le load balancing
- **fallback-servers** : Serveurs de secours en cas d'échec
- **max-connections-per-server** : Nombre maximum de connexions par serveur
- **health-check-enabled** : Active les vérifications de santé des serveurs
- **health-check-interval** : Intervalle entre les vérifications (en secondes)
- **connection-timeout** : Timeout de connexion (en millisecondes)
- **priority-enabled** : Active le système de priorisation
- **max-retries** : Nombre maximum de tentatives de connexion
- **debug** : Active les logs de débogage

## Utilisation

### Commandes de Base

```bash
# Voir le statut du load balancer
/lbal status

# Changer la stratégie
/lbal strategy least-connections

# Recharger la configuration
/lbal reload
```

### Gestion des Priorités

```bash
# Ajouter une priorité pour un joueur
/lbal priority add PlayerName survival,lobby,creative

# Supprimer une priorité
/lbal priority remove PlayerName

# Lister toutes les priorités
/lbal priority list
```

### Connexion Manuelle

```bash
# Connecter un joueur manuellement
/lbal connect PlayerName
```

## Stratégies Disponibles

1. **round-robin** : Distribution équitable en alternance
2. **least-connections** : Serveur avec le moins de joueurs
3. **weighted-round-robin** : Distribution pondérée
4. **random** : Sélection aléatoire

## Système de Priorisation

Le système de priorisation permet de définir des serveurs préférés pour des joueurs spécifiques. Les joueurs avec des priorités configurées seront toujours dirigés vers leurs serveurs préférés en premier, dans l'ordre défini.

## Health Check

Le plugin effectue des vérifications de santé régulières sur tous les serveurs configurés. Les serveurs non répondants sont automatiquement exclus du load balancing jusqu'à ce qu'ils redeviennent disponibles.

## Permissions

- `lbal.admin` : Permission pour utiliser toutes les commandes du plugin

## Support et Contribution

Ce plugin est développé pour être entièrement paramétrable et adapté à tous les besoins de load balancing sur Velocity Paper.

## Version

Version actuelle : 1.0-SNAPSHOT

Compatible avec Velocity 3.4.0+
