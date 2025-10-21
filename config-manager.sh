#!/bin/bash

# Script de gestion des configurations pour Velocity Load Balancing
# Usage: ./config-manager.sh [commande]

CONFIG_DIR="plugins/VelocityLoadBalancing"
CONFIG_FILE="$CONFIG_DIR/loadbalancer.conf"
EXAMPLES_DIR="examples"

# Couleurs pour l'affichage
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Fonction d'affichage d'aide
show_help() {
    echo -e "${BLUE}=== Gestionnaire de Configuration - Velocity Load Balancing ===${NC}"
    echo ""
    echo "Usage: $0 [commande]"
    echo ""
    echo "Commandes disponibles :"
    echo "  ${GREEN}list${NC}       - Lister toutes les configurations d'exemple"
    echo "  ${GREEN}use <nom>${NC}  - Utiliser une configuration d'exemple"
    echo "  ${GREEN}backup${NC}     - Sauvegarder la configuration actuelle"
    echo "  ${GREEN}restore${NC}    - Restaurer la dernière sauvegarde"
    echo "  ${GREEN}validate${NC}   - Valider la syntaxe de la configuration"
    echo "  ${GREEN}status${NC}     - Afficher le statut de la configuration"
    echo "  ${GREEN}edit${NC}       - Éditer la configuration actuelle"
    echo "  ${GREEN}help${NC}       - Afficher cette aide"
    echo ""
    echo "Exemples :"
    echo "  $0 use basic"
    echo "  $0 backup"
    echo "  $0 validate"
}

# Fonction pour lister les configurations disponibles
list_configs() {
    echo -e "${BLUE}=== Configurations d'Exemple Disponibles ===${NC}"
    echo ""
    
    if [ ! -d "$EXAMPLES_DIR" ]; then
        echo -e "${RED}Erreur: Dossier examples/ introuvable${NC}"
        return 1
    fi
    
    for conf_file in "$EXAMPLES_DIR"/*.conf; do
        if [ -f "$conf_file" ]; then
            basename_file=$(basename "$conf_file" .conf)
            echo -e "${GREEN}$basename_file${NC}"
            
            # Afficher une description basée sur le nom du fichier
            case "$basename_file" in
                "basic")
                    echo "  Configuration basique pour un serveur simple"
                    ;;
                "advanced")
                    echo "  Configuration avancée avec priorisation des joueurs"
                    ;;
                "production")
                    echo "  Configuration optimisée pour la production"
                    ;;
                "debug")
                    echo "  Configuration pour le débogage et les tests"
                    ;;
                "minimal")
                    echo "  Configuration minimale pour les tests"
                    ;;
                *)
                    echo "  Configuration personnalisée"
                    ;;
            esac
            echo ""
        fi
    done
}

# Fonction pour utiliser une configuration d'exemple
use_config() {
    local config_name="$1"
    local example_file="$EXAMPLES_DIR/${config_name}.conf"
    
    if [ -z "$config_name" ]; then
        echo -e "${RED}Erreur: Nom de configuration requis${NC}"
        echo "Usage: $0 use <nom>"
        list_configs
        return 1
    fi
    
    if [ ! -f "$example_file" ]; then
        echo -e "${RED}Erreur: Configuration '$config_name' introuvable${NC}"
        list_configs
        return 1
    fi
    
    # Créer le dossier de configuration s'il n'existe pas
    mkdir -p "$CONFIG_DIR"
    
    # Sauvegarder la configuration actuelle si elle existe
    if [ -f "$CONFIG_FILE" ]; then
        backup_config
    fi
    
    # Copier la nouvelle configuration
    cp "$example_file" "$CONFIG_FILE"
    
    echo -e "${GREEN}✅ Configuration '$config_name' appliquée avec succès${NC}"
    echo -e "${YELLOW}📝 N'oubliez pas de redémarrer le serveur ou d'utiliser '/lbal reload'${NC}"
}

# Fonction pour sauvegarder la configuration actuelle
backup_config() {
    if [ ! -f "$CONFIG_FILE" ]; then
        echo -e "${RED}Erreur: Aucune configuration à sauvegarder${NC}"
        return 1
    fi
    
    local backup_file="$CONFIG_FILE.backup.$(date +%Y%m%d_%H%M%S)"
    cp "$CONFIG_FILE" "$backup_file"
    
    echo -e "${GREEN}✅ Configuration sauvegardée: $backup_file${NC}"
}

# Fonction pour restaurer la dernière sauvegarde
restore_config() {
    local latest_backup=$(ls -t "$CONFIG_FILE".backup.* 2>/dev/null | head -1)
    
    if [ -z "$latest_backup" ]; then
        echo -e "${RED}Erreur: Aucune sauvegarde trouvée${NC}"
        return 1
    fi
    
    cp "$latest_backup" "$CONFIG_FILE"
    echo -e "${GREEN}✅ Configuration restaurée depuis: $latest_backup${NC}"
}

# Fonction pour valider la syntaxe de la configuration
validate_config() {
    if [ ! -f "$CONFIG_FILE" ]; then
        echo -e "${RED}Erreur: Fichier de configuration introuvable${NC}"
        return 1
    fi
    
    echo -e "${BLUE}=== Validation de la Configuration ===${NC}"
    
    # Vérifications basiques de syntaxe
    local errors=0
    
    # Vérifier les accolades équilibrées
    local open_braces=$(grep -o '{' "$CONFIG_FILE" | wc -l)
    local close_braces=$(grep -o '}' "$CONFIG_FILE" | wc -l)
    
    if [ "$open_braces" -ne "$close_braces" ]; then
        echo -e "${RED}❌ Erreur: Accolades non équilibrées ($open_braces ouverts, $close_braces fermés)${NC}"
        errors=$((errors + 1))
    fi
    
    # Vérifier la présence des paramètres requis
    local required_params=("enabled" "strategy" "target-servers" "fallback-servers")
    
    for param in "${required_params[@]}"; do
        if ! grep -q "$param" "$CONFIG_FILE"; then
            echo -e "${RED}❌ Erreur: Paramètre requis '$param' manquant${NC}"
            errors=$((errors + 1))
        fi
    done
    
    if [ $errors -eq 0 ]; then
        echo -e "${GREEN}✅ Configuration valide${NC}"
    else
        echo -e "${RED}❌ Configuration invalide ($errors erreur(s))${NC}"
        return 1
    fi
}

# Fonction pour afficher le statut de la configuration
show_status() {
    echo -e "${BLUE}=== Statut de la Configuration ===${NC}"
    echo ""
    
    if [ ! -f "$CONFIG_FILE" ]; then
        echo -e "${RED}❌ Fichier de configuration introuvable${NC}"
        echo "Utilisez '$0 use <nom>' pour appliquer une configuration d'exemple"
        return 1
    fi
    
    echo -e "${GREEN}📁 Fichier: $CONFIG_FILE${NC}"
    echo -e "${GREEN}📅 Modifié: $(stat -c %y "$CONFIG_FILE")${NC}"
    echo ""
    
    # Afficher les paramètres principaux
    echo -e "${YELLOW}Paramètres principaux:${NC}"
    grep -E "^\s*(enabled|strategy|target-servers|fallback-servers)" "$CONFIG_FILE" | sed 's/^/  /'
    echo ""
    
    # Afficher les statistiques
    local target_servers=$(grep "target-servers" "$CONFIG_FILE" | grep -o '\['.*'\]' | tr -d '[],"' | wc -w)
    local fallback_servers=$(grep "fallback-servers" "$CONFIG_FILE" | grep -o '\['.*'\]' | tr -d '[],"' | wc -w)
    local priorities=$(grep -c '"[^"]*"' "$CONFIG_FILE" | grep -v target-servers | grep -v fallback-servers || echo 0)
    
    echo -e "${YELLOW}Statistiques:${NC}"
    echo "  Serveurs cibles: $target_servers"
    echo "  Serveurs de fallback: $fallback_servers"
    echo "  Priorités de joueurs: $priorities"
}

# Fonction pour éditer la configuration
edit_config() {
    if [ ! -f "$CONFIG_FILE" ]; then
        echo -e "${RED}Erreur: Fichier de configuration introuvable${NC}"
        echo "Utilisez '$0 use <nom>' pour appliquer une configuration d'exemple"
        return 1
    fi
    
    # Sauvegarder avant édition
    backup_config
    
    # Déterminer l'éditeur à utiliser
    local editor="${EDITOR:-nano}"
    
    echo -e "${YELLOW}Édition de la configuration avec $editor...${NC}"
    $editor "$CONFIG_FILE"
    
    echo -e "${GREEN}✅ Édition terminée${NC}"
    echo -e "${YELLOW}📝 N'oubliez pas de redémarrer le serveur ou d'utiliser '/lbal reload'${NC}"
}

# Fonction principale
main() {
    case "$1" in
        "list")
            list_configs
            ;;
        "use")
            use_config "$2"
            ;;
        "backup")
            backup_config
            ;;
        "restore")
            restore_config
            ;;
        "validate")
            validate_config
            ;;
        "status")
            show_status
            ;;
        "edit")
            edit_config
            ;;
        "help"|"--help"|"-h"|"")
            show_help
            ;;
        *)
            echo -e "${RED}Erreur: Commande inconnue '$1'${NC}"
            echo ""
            show_help
            exit 1
            ;;
    esac
}

# Exécuter la fonction principale
main "$@"
