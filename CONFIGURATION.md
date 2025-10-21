# 📋 Documentation Complète de Configuration - Velocity Load Balancing

## 📖 Vue d'Ensemble

Le plugin Velocity Load Balancing utilise un fichier de configuration HOCON (Human-Optimized Config Object Notation) pour définir tous les paramètres du load balancing. Cette configuration est stockée dans le fichier `plugins/VelocityLoadBalancing/loadbalancer.conf`.

---

## 🗂️ Structure de la Configuration

```hocon
loadbalancer {
    // Paramètres principaux
    enabled = true
    strategy = "round-robin"
    target-servers = ["lobby", "survival", "creative"]
    fallback-servers = ["lobby"]
    
    // Limites et timeouts
    max-connections-per-server = 50
    connection-timeout = 5000
    max-retries = 3
    
    // Health check
    health-check-enabled = true
    health-check-interval = 30
    
    // Système de priorisation
    priority-enabled = true
    debug = false
    
    // Poids des serveurs
    server-weights {
        lobby = 1
        survival = 2
        creative = 1
    }
    
    // Priorités des joueurs
    player-priorities {
        "admin1" = ["lobby", "survival", "creative"]
        "vip1" = ["survival", "lobby"]
    }
}
```

---

## ⚙️ Paramètres Détaillés

### 🔧 Paramètres Principaux

#### `enabled` (boolean)
- **Description** : Active ou désactive complètement le load balancer
- **Valeurs possibles** : `true`, `false`
- **Défaut** : `true`
- **Exemple** : `enabled = true`

#### `strategy` (string)
- **Description** : Définit la stratégie de load balancing utilisée
- **Valeurs possibles** :
  - `"round-robin"` : Distribution équitable en alternance
  - `"least-connections"` : Serveur avec le moins de joueurs connectés
  - `"weighted-round-robin"` : Distribution pondérée selon les poids
  - `"random"` : Sélection aléatoire d'un serveur
- **Défaut** : `"round-robin"`
- **Exemple** : `strategy = "least-connections"`

#### `target-servers` (array of strings)
- **Description** : Liste des serveurs cibles pour le load balancing
- **Format** : Liste de noms de serveurs
- **Défaut** : `["lobby"]`
- **Exemple** : `target-servers = ["lobby", "survival", "creative", "minigames"]`

#### `fallback-servers` (array of strings)
- **Description** : Serveurs de secours utilisés en cas d'échec du load balancing
- **Format** : Liste de noms de serveurs
- **Défaut** : `["lobby"]`
- **Exemple** : `fallback-servers = ["lobby", "maintenance"]`

---

### 📊 Limites et Timeouts

#### `max-connections-per-server` (integer)
- **Description** : Nombre maximum de connexions autorisées par serveur
- **Valeurs** : Entier positif
- **Défaut** : `50`
- **Exemple** : `max-connections-per-server = 100`

#### `connection-timeout` (integer)
- **Description** : Timeout de connexion en millisecondes
- **Valeurs** : Entier positif (millisecondes)
- **Défaut** : `5000`
- **Exemple** : `connection-timeout = 10000`

#### `max-retries` (integer)
- **Description** : Nombre maximum de tentatives de connexion en cas d'échec
- **Valeurs** : Entier positif
- **Défaut** : `3`
- **Exemple** : `max-retries = 5`

---

### 🏥 Health Check

#### `health-check-enabled` (boolean)
- **Description** : Active ou désactive la vérification de santé des serveurs
- **Valeurs possibles** : `true`, `false`
- **Défaut** : `true`
- **Exemple** : `health-check-enabled = true`

#### `health-check-interval` (integer)
- **Description** : Intervalle entre les vérifications de santé en secondes
- **Valeurs** : Entier positif (secondes)
- **Défaut** : `30`
- **Exemple** : `health-check-interval = 60`

---

### 🎯 Système de Priorisation

#### `priority-enabled` (boolean)
- **Description** : Active ou désactive le système de priorisation par pseudo
- **Valeurs possibles** : `true`, `false`
- **Défaut** : `true`
- **Exemple** : `priority-enabled = true`

#### `debug` (boolean)
- **Description** : Active les logs de débogage détaillés
- **Valeurs possibles** : `true`, `false`
- **Défaut** : `false`
- **Exemple** : `debug = true`

---

### ⚖️ Poids des Serveurs

#### `server-weights` (object)
- **Description** : Définit les poids relatifs des serveurs pour la stratégie `weighted-round-robin`
- **Format** : Objet avec nom de serveur → poids
- **Défaut** : `{lobby = 1}`
- **Exemple** :
```hocon
server-weights {
    lobby = 1
    survival = 3
    creative = 2
    minigames = 1
}
```

**Note** : Les poids plus élevés signifient plus de connexions. Un serveur avec un poids de 3 recevra 3 fois plus de connexions qu'un serveur avec un poids de 1.

---

### 👥 Priorités des Joueurs

#### `player-priorities` (object)
- **Description** : Définit les serveurs préférés pour des joueurs spécifiques
- **Format** : Objet avec pseudo → liste de serveurs (dans l'ordre de préférence)
- **Défaut** : `{}`
- **Exemple** :
```hocon
player-priorities {
    "admin1" = ["lobby", "survival", "creative"]
    "admin2" = ["survival", "lobby", "creative"]
    "vip1" = ["survival", "lobby"]
    "vip2" = ["creative", "survival"]
    "moderator1" = ["lobby", "survival"]
}
```

**Note** : Les serveurs sont listés dans l'ordre de préférence. Le premier serveur disponible sera sélectionné.

---

## 🎛️ Exemples de Configuration

### Configuration Basique
```hocon
loadbalancer {
    enabled = true
    strategy = "round-robin"
    target-servers = ["lobby", "survival"]
    fallback-servers = ["lobby"]
    max-connections-per-server = 50
    health-check-enabled = true
    health-check-interval = 30
    priority-enabled = false
    debug = false
    
    server-weights {
        lobby = 1
        survival = 1
    }
    
    player-priorities {
    }
}
```

### Configuration Avancée
```hocon
loadbalancer {
    enabled = true
    strategy = "weighted-round-robin"
    target-servers = ["lobby", "survival", "creative", "minigames", "pvp"]
    fallback-servers = ["lobby", "maintenance"]
    max-connections-per-server = 100
    connection-timeout = 10000
    max-retries = 5
    health-check-enabled = true
    health-check-interval = 15
    priority-enabled = true
    debug = true
    
    server-weights {
        lobby = 2
        survival = 4
        creative = 2
        minigames = 3
        pvp = 1
    }
    
    player-priorities {
        "admin1" = ["lobby", "survival", "creative", "minigames", "pvp"]
        "admin2" = ["survival", "lobby", "creative", "minigames", "pvp"]
        "vip1" = ["survival", "creative", "lobby"]
        "vip2" = ["minigames", "survival", "lobby"]
        "moderator1" = ["lobby", "survival", "creative"]
        "moderator2" = ["lobby", "minigames", "survival"]
        "builder1" = ["creative", "survival", "lobby"]
        "pvp_player1" = ["pvp", "lobby", "survival"]
    }
}
```

### Configuration pour Serveur de Test
```hocon
loadbalancer {
    enabled = true
    strategy = "random"
    target-servers = ["test1", "test2", "test3"]
    fallback-servers = ["test1"]
    max-connections-per-server = 10
    connection-timeout = 3000
    max-retries = 2
    health-check-enabled = true
    health-check-interval = 10
    priority-enabled = true
    debug = true
    
    server-weights {
        test1 = 1
        test2 = 1
        test3 = 1
    }
    
    player-priorities {
        "tester1" = ["test1", "test2", "test3"]
        "tester2" = ["test2", "test1", "test3"]
    }
}
```

---

## 🔄 Rechargement de Configuration

### Méthodes de Rechargement

1. **Redémarrage du serveur** (recommandé pour les changements majeurs)
2. **Commande `/lbal reload`** (pour les changements mineurs)

### Changements qui nécessitent un redémarrage
- Modification des serveurs cibles
- Changement de stratégie
- Modification des poids des serveurs

### Changements qui peuvent être rechargés
- Activation/désactivation du debug
- Modification des priorités des joueurs
- Changement des timeouts

---

## 🐛 Dépannage

### Problèmes Courants

#### Le plugin ne fonctionne pas
- Vérifiez que `enabled = true`
- Vérifiez que les serveurs dans `target-servers` existent
- Consultez les logs avec `debug = true`

#### Les joueurs ne sont pas dirigés vers les bons serveurs
- Vérifiez la stratégie sélectionnée
- Vérifiez les priorités des joueurs
- Vérifiez que les serveurs sont disponibles

#### Erreurs de connexion
- Vérifiez les serveurs de fallback
- Augmentez `connection-timeout` si nécessaire
- Augmentez `max-retries` si nécessaire

### Logs de Débogage

Activez `debug = true` pour obtenir des logs détaillés :
```
[DEBUG] Selecting server for player: PlayerName
[DEBUG] Available servers: [lobby, survival]
[DEBUG] Selected server lobby for player: PlayerName
[DEBUG] Health check for lobby: HEALTHY
```

---

## 📝 Bonnes Pratiques

### Configuration Recommandée pour Production
```hocon
loadbalancer {
    enabled = true
    strategy = "least-connections"
    target-servers = ["lobby", "survival", "creative"]
    fallback-servers = ["lobby"]
    max-connections-per-server = 75
    connection-timeout = 5000
    max-retries = 3
    health-check-enabled = true
    health-check-interval = 30
    priority-enabled = true
    debug = false
    
    server-weights {
        lobby = 2
        survival = 3
        creative = 1
    }
    
    player-priorities {
        // Configurez selon vos besoins
    }
}
```

### Conseils
1. **Testez toujours** les nouvelles configurations sur un serveur de test
2. **Utilisez des poids équilibrés** pour éviter la surcharge
3. **Configurez des serveurs de fallback** fiables
4. **Activez le debug** temporairement pour diagnostiquer les problèmes
5. **Surveillez les logs** régulièrement

---

## 🔗 Commandes de Gestion

### Commandes Principales
- `/lbal status` - Afficher le statut actuel
- `/lbal strategy [nom]` - Changer la stratégie
- `/lbal reload` - Recharger la configuration
- `/lbal priority add <joueur> <serveurs>` - Ajouter une priorité
- `/lbal priority remove <joueur>` - Supprimer une priorité
- `/lbal priority list` - Lister les priorités

### Exemples d'Utilisation
```
/lbal strategy least-connections
/lbal priority add Admin123 lobby,survival,creative
/lbal priority remove VIP456
/lbal reload
```

---

## 📞 Support

Si vous rencontrez des problèmes avec la configuration :

1. **Activez le debug** : `debug = true`
2. **Consultez les logs** du serveur
3. **Vérifiez la syntaxe** HOCON
4. **Testez avec une configuration minimale**

La configuration HOCON est sensible aux erreurs de syntaxe. Assurez-vous que :
- Les accolades `{}` sont équilibrées
- Les virgules `,` sont correctement placées
- Les guillemets `""` sont utilisés pour les chaînes
- L'indentation est cohérente
