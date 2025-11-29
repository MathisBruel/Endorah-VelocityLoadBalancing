# Velocity LoadBalancing

Un système avancé de répartition de charge pour les proxys Minecraft Velocity.

## 📝 Description

**Velocity LoadBalancing** est une solution d'infrastructure conçue pour gérer les pics de trafic importants sur les réseaux de serveurs Minecraft. Il distribue intelligemment les connexions entrantes vers plusieurs serveurs backend disponibles, assurant stabilité et fluidité.

## 💡 Contexte

Développé au sein d'**Endorah**, ce projet est né de la nécessité de supporter des milliers de connexions simultanées lors d'événements majeurs. Il garantit que l'infrastructure ne sature pas en répartissant la charge de manière dynamique.

## ✨ Fonctionnalités

- **Load Balancing** : Algorithmes de répartition (Round Robin, Least Connections).
- **Failover** : Redirection automatique en cas de panne d'un serveur backend.
- **Performance** : Optimisé pour Velocity, le proxy Minecraft le plus performant.
- **Scalabilité** : Permet d'ajouter des nœuds backend à la volée.

## 🛠️ Stack Technique

- **Langage** : Java
- **Plateforme** : Velocity Proxy
- **Build System** : Gradle

## 🚀 Installation

1. Compilez le plugin : `./gradlew build`
2. Placez le `.jar` dans le dossier `plugins/` de votre proxy Velocity.
3. Configurez les serveurs backend dans `velocity.toml` et la configuration du plugin.

## 👤 Auteur

**Mathis Bruel** pour **Endorah**
