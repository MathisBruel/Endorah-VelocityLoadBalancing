# 📁 Exemples de Configuration - Velocity Load Balancing

Ce dossier contient plusieurs exemples de configuration pour différents types d'utilisation du plugin Velocity Load Balancing.

## 📋 Fichiers Disponibles

### 🔧 `basic.conf`
**Configuration basique pour un serveur simple**
- Stratégie : Round Robin
- 2 serveurs : lobby, survival
- Pas de priorisation des joueurs
- Configuration minimale pour débuter

### 🚀 `advanced.conf`
**Configuration avancée pour un serveur complexe**
- Stratégie : Weighted Round Robin
- 5 serveurs : lobby, survival, creative, minigames, pvp
- Système de priorisation complet
- Poids personnalisés pour chaque serveur
- Exemples de priorités pour différents types de joueurs

### 🏭 `production.conf`
**Configuration optimisée pour la production**
- Stratégie : Least Connections
- Optimisé pour la performance
- Limites de connexions ajustées
- Configuration stable et fiable

### 🐛 `debug.conf`
**Configuration pour le débogage et les tests**
- Debug activé
- Serveurs de test
- Logs détaillés
- Configuration pour diagnostiquer les problèmes

### ⚡ `minimal.conf`
**Configuration minimale**
- Configuration la plus simple possible
- Un seul serveur
- Toutes les fonctionnalités avancées désactivées
- Parfait pour tester l'installation

## 🎯 Comment Utiliser Ces Exemples

### 1. Choisir un Exemple
Sélectionnez le fichier qui correspond le mieux à votre configuration :

```bash
# Pour un serveur simple
cp examples/basic.conf plugins/VelocityLoadBalancing/loadbalancer.conf

# Pour un serveur avancé
cp examples/advanced.conf plugins/VelocityLoadBalancing/loadbalancer.conf

# Pour la production
cp examples/production.conf plugins/VelocityLoadBalancing/loadbalancer.conf
```

### 2. Personnaliser la Configuration
Modifiez le fichier copié selon vos besoins :

```bash
# Éditer la configuration
nano plugins/VelocityLoadBalancing/loadbalancer.conf
```

### 3. Appliquer les Changements
```bash
# Recharger sans redémarrer
/lbal reload

# Ou redémarrer le serveur
```

## 📝 Personnalisation des Exemples

### Modifier les Serveurs
Remplacez les noms de serveurs par vos serveurs réels :

```hocon
# Avant
target-servers = ["lobby", "survival", "creative"]

# Après
target-servers = ["hub", "world", "build"]
```

### Ajouter des Priorités
Ajoutez vos joueurs dans les priorités :

```hocon
player-priorities {
    "VotrePseudo" = ["lobby", "survival", "creative"]
    "AdminDuServeur" = ["survival", "lobby", "creative"]
}
```

### Ajuster les Limites
Modifiez les limites selon votre serveur :

```hocon
max-connections-per-server = 100  # Pour un serveur puissant
max-connections-per-server = 25   # Pour un serveur limité
```

## 🔄 Migration Entre Exemples

### De Basic vers Advanced
1. Copiez `advanced.conf`
2. Modifiez les noms de serveurs
3. Ajustez les priorités des joueurs
4. Testez la configuration

### De Debug vers Production
1. Copiez `production.conf`
2. Désactivez le debug : `debug = false`
3. Ajustez les limites de connexions
4. Supprimez les serveurs de test

## ⚠️ Points d'Attention

### Vérifications Avant Utilisation
- ✅ Les serveurs existent sur votre réseau
- ✅ Les noms de serveurs sont corrects
- ✅ Les pseudos des joueurs sont exacts
- ✅ La syntaxe HOCON est valide

### Tests Recommandés
1. **Testez d'abord** avec `minimal.conf`
2. **Passez à** `basic.conf` si tout fonctionne
3. **Évoluez vers** `advanced.conf` selon vos besoins
4. **Utilisez** `production.conf` pour la mise en production

## 🆘 Dépannage

### Erreurs Courantes
- **Serveur introuvable** : Vérifiez les noms dans `target-servers`
- **Syntaxe invalide** : Vérifiez les accolades et virgules
- **Plugin ne démarre pas** : Utilisez `debug.conf` pour diagnostiquer

### Logs de Débogage
Activez le debug temporairement :
```hocon
debug = true
```

Puis consultez les logs du serveur pour identifier les problèmes.

## 📞 Support

Si vous avez des questions sur ces exemples :
1. Consultez la documentation complète : `CONFIGURATION.md`
2. Activez le debug pour diagnostiquer
3. Testez avec `minimal.conf` d'abord
