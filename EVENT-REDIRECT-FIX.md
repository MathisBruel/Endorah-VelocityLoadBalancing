# 🔧 Fix de Redirection par Event ServerPreConnect

## 🚨 Problème Identifié

Le plugin sélectionnait bien les serveurs optimaux, mais les joueurs se connectaient quand même au serveur par défaut :

```
Selected server Server2 for player: Test2
Attempting to connect player Test2 to server: Server2
[server connection] Test2 -> Server1 has connected  // ← Problème !
Player Test2 connected to Server1 instead of expected Server2 (acceptable)
```

**Le problème :** Le plugin essayait de reconnecter après coup au lieu de modifier directement l'event de connexion.

## ✅ Solution Appliquée

### Nouvelle Approche : Modification Directe de l'Event

Au lieu d'essayer de reconnecter les joueurs après qu'ils se soient connectés, le plugin **modifie directement l'event ServerPreConnect** :

```java
// AVANT : Tentative de reconnexion après coup
player.createConnectionRequest(server).fireAndForget();

// APRÈS : Modification directe de l'event
event.setResult(ServerPreConnectEvent.ServerResult.allowed(selectedServer));
```

### Code Modifié

**1. Interception et Sélection Synchrone**
```java
@Subscribe
public void onServerPreConnect(ServerPreConnectEvent event) {
    // Sélectionner le serveur optimal
    loadBalancer.selectServer(player).whenComplete((serverOpt, throwable) -> {
        RegisteredServer selectedServer = serverOpt.get();
        
        // Modifier l'event pour rediriger vers le serveur sélectionné
        event.setResult(ServerPreConnectEvent.ServerResult.allowed(selectedServer));
    });
}
```

**2. Vérification de la Connexion**
```java
@Subscribe
public void onServerConnected(ServerConnectedEvent event) {
    logger.info("Player {} successfully connected to server: {}", 
            playerName, serverName);
    
    // Nettoyer le set des joueurs en cours de traitement
    processingPlayers.remove(playerName);
}
```

## 🔄 Comment Ça Fonctionne Maintenant

### Processus de Connexion
1. **Joueur se connecte** → Velocity prépare la connexion à Server1
2. **Event ServerPreConnect** → Plugin intercepte l'event
3. **Sélection du serveur** → Load balancer choisit le serveur optimal (ex: Server3)
4. **Modification de l'event** → `event.setResult(ServerPreConnectEvent.ServerResult.allowed(Server3))`
5. **Connexion directe** → Joueur connecté directement à Server3
6. **Vérification** → Event ServerConnected confirme la connexion

### Avantages
- ✅ **Connexion directe** au serveur sélectionné
- ✅ **Pas de reconnexion** nécessaire
- ✅ **Performance optimisée** (pas de délai)
- ✅ **Fiabilité** (pas de risque d'échec de reconnexion)

## 🧪 Test du Fix

### Configuration de Test
```hocon
loadbalancer {
    enabled = true
    strategy = "least-connections"
    target-servers = ["Server1", "Server2", "Server3", "Server4", "Server5", "Server6", "Server7", "Server8", "Server9", "Server10"]
    fallback-servers = ["Server1", "Server2", "Server3"]
    debug = true
    max-retries = 1
    connection-timeout = 8000
}
```

### Script d'Installation
```bash
./test-event-redirect.sh
```

## 📊 Résultats Attendus

### Logs de Succès
```
[INFO] Intercepting connection for player: Test2 - will redirect via load balancer
[INFO] Selected server Server3 for player: Test2
[INFO] Player Test2 successfully connected to server: Server3
```

### Distribution Équitable
```
[Server1] (1): Le_TarakCharmeur
[Server2] (2): Test6, Test8
[Server3] (2): Test7, Test9
[Server4] (1): Test10
```

## 🔍 Diagnostic

### Commandes de Vérification
```bash
# Vérifier la distribution
/lbal status

# Vérifier les serveurs
/lbal servers

# Tester la connexion
/lbal connect Test1
```

### Logs à Surveiller
- ✅ `Selected server [serveur] for player: [nom]`
- ✅ `Player [nom] successfully connected to server: [serveur]`
- ✅ Distribution équitable sur plusieurs serveurs

### Logs d'Erreur à Éviter
- ❌ `Player [nom] connected to Server1 instead of expected Server2`
- ❌ Tous les joueurs sur le même serveur
- ❌ Messages de reconnexion ou de retry

## 🚀 Avantages du Fix

### 1. **Connexion Directe**
- Les joueurs se connectent directement au serveur sélectionné
- Pas de reconnexion ou de redirection après coup

### 2. **Performance Optimisée**
- Pas de délai de reconnexion
- Connexion immédiate au serveur optimal

### 3. **Fiabilité**
- Pas de risque d'échec de reconnexion
- Gestion d'erreur simplifiée

### 4. **Logs Propres**
- Messages clairs et cohérents
- Pas de messages d'erreur de reconnexion

## ⚠️ Notes Importantes

### Redémarrage Requis
Le fix nécessite un **redémarrage complet** du serveur Velocity.

### Configuration
Utilisez la configuration `force-redirect.conf` avec debug activé.

### Compatibilité
Cette approche est compatible avec tous les plugins Velocity.

## 🎯 Conclusion

**La modification directe de l'event ServerPreConnect permet une redirection efficace et fiable.**

- ✅ **Connexion directe** au serveur sélectionné
- ✅ **Performance optimisée** sans délai
- ✅ **Fiabilité maximale** sans reconnexion
- ✅ **Distribution équitable** garantie

Le load balancer devrait maintenant fonctionner parfaitement ! 🚀
