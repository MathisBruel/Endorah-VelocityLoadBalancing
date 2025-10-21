# 🔧 Dépannage - Problèmes de Load Balancing

## 🚨 Problème : Boucles de Connexion Infinies

### Symptômes Observés
```
[server connection] Test6 -> Server3 has connected
[server connection] Test6 -> Server3 has disconnected
Failed to connect player Test6 to server Server3: java.io.IOException: Unexpectedly disconnected from remote server
Connection result for player Test6 to server Server3: CONNECTION_IN_PROGRESS
No fallback servers available for player: Test6
```

### Causes Identifiées

1. **Interception de Toutes les Connexions** : Le plugin interceptait toutes les connexions, même les redirections
2. **Connexions Multiples Concurrentes** : Le même joueur tentait plusieurs connexions simultanément
3. **Pas de Serveurs de Fallback** : Configuration sans serveurs de secours
4. **Gestion des Erreurs Incomplète** : Les erreurs de connexion créaient des boucles infinies

## ✅ Solutions Appliquées

### 1. **Interception Sélective**
```java
// AVANT : Interceptait toutes les connexions
// Intercepter TOUTES les connexions pour les rediriger via notre load balancer

// APRÈS : Intercepte seulement les connexions initiales
// Ne traiter que les connexions initiales (pas de serveur cible défini)
if (event.getResult().getServer().isPresent()) {
    logger.info("Player {} already has target server, skipping load balancing", playerName);
    return;
}
```

### 2. **Gestion des Connexions Améliorée**
```java
// AVANT : Utilisation de connect().whenComplete() qui créait des conflits
player.createConnectionRequest(server).connect().whenComplete((result, throwable) -> {

// APRÈS : Utilisation de fireAndForget() + vérification différée
player.createConnectionRequest(server).fireAndForget();
// Vérifier la connexion après un délai
proxyServer.getScheduler().buildTask(pluginContainer, () -> {
    if (player.getCurrentServer().isPresent()) {
        // Connexion réussie
    }
}).delay(3, TimeUnit.SECONDS).schedule();
```

### 3. **Configuration avec Serveurs de Fallback**
```hocon
# Configuration corrigée
fallback-servers = ["Server1", "Server2", "Server3"]
max-retries = 2
connection-timeout = 10000
priority-enabled = false  # Désactivé pour simplifier les tests
```

### 4. **Nettoyage des Joueurs en Cours de Traitement**
```java
// Nettoyage automatique du set des joueurs en cours de traitement
processingPlayers.remove(playerName);
```

## 🧪 Tests de Validation

### Configuration de Test
Utilisez `examples/test-fix.conf` :
```hocon
loadbalancer {
    enabled = true
    strategy = "least-connections"
    target-servers = ["Server1", "Server2", "Server3", "Server4", "Server5", "Server6", "Server7", "Server8", "Server9", "Server10"]
    fallback-servers = ["Server1", "Server2", "Server3"]
    max-connections-per-server = 15
    connection-timeout = 10000
    priority-enabled = false
    max-retries = 2
    debug = true
}
```

### Logs de Succès Attendus
```
[INFO] Intercepting initial connection for player: Test1 - will redirect via load balancer
[INFO] Selected server Server3 for player: Test1
[INFO] Attempting to connect player Test1 to server: Server3
[INFO] Successfully connected player Test1 to server: Server3
```

### Logs d'Erreur à Éviter
```
❌ [server connection] Test1 -> Server3 has connected
❌ [server connection] Test1 -> Server3 has disconnected
❌ Connection result for player Test1 to server Server3: CONNECTION_IN_PROGRESS
❌ No fallback servers available for player: Test1
❌ Retrying connection for player Test1 (attempt 2)
❌ Failed to connect player Test1 to server Server3 after 3 attempts
```

## 🔍 Diagnostic

### Commandes de Diagnostic
```bash
# Vérifier le statut du plugin
/lbal status

# Vérifier la configuration
./config-manager.sh validate

# Tester la connexion manuelle
/lbal connect Test1
```

### Vérifications Système
1. **Serveurs Disponibles** : Tous les serveurs Server1-Server10 existent-ils ?
2. **Connectivité** : Les serveurs sont-ils accessibles depuis Velocity ?
3. **Conflits de Plugins** : Y a-t-il d'autres plugins qui gèrent les connexions ?

## 🚀 Application du Fix

### 1. Compilation et Installation
```bash
./test-fix.sh
```

### 2. Redémarrage Complet
```bash
# Arrêter complètement le serveur Velocity
# Redémarrer le serveur
```

### 3. Test Progressif
1. **Test avec 1 joueur** : Vérifier qu'il se connecte sans boucle
2. **Test avec 2-3 joueurs** : Vérifier la distribution
3. **Test avec 10+ joueurs** : Vérifier la stabilité

## 📊 Résultats Attendus

### Avant le Fix
- ❌ Tous les joueurs sur Server1
- ❌ Boucles de connexion/déconnexion
- ❌ Erreurs "No fallback servers available"
- ❌ Messages "CONNECTION_IN_PROGRESS" répétés

### Après le Fix
- ✅ Distribution équitable sur tous les serveurs
- ✅ Connexions stables sans boucles
- ✅ Serveurs de fallback fonctionnels
- ✅ Logs propres et cohérents

## 🆘 Dépannage Avancé

### Si les Boucles Persistent
1. **Vérifier les Conflits** : Désactiver temporairement d'autres plugins
2. **Logs Détaillés** : Activer `debug = true` et analyser les logs
3. **Configuration Minimale** : Tester avec `examples/minimal.conf`

### Si la Distribution Ne Fonctionne Pas
1. **Vérifier la Stratégie** : Tester avec `strategy = "round-robin"`
2. **Vérifier les Serveurs** : S'assurer que tous les serveurs sont HEALTHY
3. **Vérifier les Limites** : Augmenter `max-connections-per-server`

### Si les Erreurs de Connexion Persistent
1. **Augmenter les Timeouts** : `connection-timeout = 15000`
2. **Réduire les Tentatives** : `max-retries = 1`
3. **Vérifier la Réseau** : Latence entre Velocity et les serveurs

## 📝 Notes Techniques

### Pourquoi le Fix Fonctionne
1. **Interception Sélective** : Évite les conflits avec les redirections existantes
2. **Gestion Asynchrone** : Utilise `fireAndForget()` pour éviter les blocages
3. **Vérification Différée** : Contrôle la connexion après un délai raisonnable
4. **Nettoyage Automatique** : Évite l'accumulation de joueurs en cours de traitement

### Performance
- **Impact Minimal** : Le fix n'ajoute pas de latence significative
- **Gestion Mémoire** : Nettoyage automatique des structures de données
- **Stabilité** : Évite les boucles infinies et les fuites mémoire

---

**Le fix devrait résoudre complètement les boucles de connexion et permettre une distribution équitable des joueurs !** 🎯
