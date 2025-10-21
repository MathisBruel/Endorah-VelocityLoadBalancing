package fr.mathis_bruel.endorah.velocityLoadBalancing.command;

import com.velocitypowered.api.command.SimpleCommand;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import fr.mathis_bruel.endorah.velocityLoadBalancing.LoadBalancer;
import fr.mathis_bruel.endorah.velocityLoadBalancing.config.LoadBalancerConfig;
import fr.mathis_bruel.endorah.velocityLoadBalancing.priority.PlayerPriorityManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.slf4j.Logger;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class LoadBalancerCommand implements SimpleCommand {
    private final LoadBalancer loadBalancer;
    private final LoadBalancerConfig config;
    private final PlayerPriorityManager priorityManager;
    private final ProxyServer proxyServer;
    private final Logger logger;
    
    public LoadBalancerCommand(LoadBalancer loadBalancer, LoadBalancerConfig config, 
                              PlayerPriorityManager priorityManager, ProxyServer proxyServer, Logger logger) {
        this.loadBalancer = loadBalancer;
        this.config = config;
        this.priorityManager = priorityManager;
        this.proxyServer = proxyServer;
        this.logger = logger;
    }
    
    @Override
    public void execute(Invocation invocation) {
        String[] args = invocation.arguments();
        String source = invocation.source().toString();
        
        if (args.length == 0) {
            sendHelp(invocation);
            return;
        }
        
        switch (args[0].toLowerCase()) {
            case "status":
                showStatus(invocation);
                break;
            case "strategy":
                if (args.length >= 2) {
                    setStrategy(invocation, args[1]);
                } else {
                    showCurrentStrategy(invocation);
                }
                break;
            case "priority":
                if (args.length >= 3) {
                    if ("add".equals(args[1])) {
                        addPriority(invocation, args);
                    } else if ("remove".equals(args[1])) {
                        removePriority(invocation, args[2]);
                    } else if ("list".equals(args[1])) {
                        listPriorities(invocation);
                    } else {
                        sendHelp(invocation);
                    }
                } else {
                    sendHelp(invocation);
                }
                break;
            case "reload":
                reloadConfig(invocation);
                break;
            case "connect":
                if (args.length >= 2) {
                    connectPlayer(invocation, args[1]);
                } else {
                    sendHelp(invocation);
                }
                break;
            default:
                sendHelp(invocation);
                break;
        }
    }
    
    private void sendHelp(Invocation invocation) {
        invocation.source().sendMessage(Component.text("=== Load Balancer Commands ===", NamedTextColor.GOLD));
        invocation.source().sendMessage(Component.text("/lbal status - Afficher le statut du load balancer", NamedTextColor.YELLOW));
        invocation.source().sendMessage(Component.text("/lbal strategy [nom] - Afficher ou changer la stratégie", NamedTextColor.YELLOW));
        invocation.source().sendMessage(Component.text("/lbal priority add <joueur> <serveur1,serveur2,...> - Ajouter une priorité", NamedTextColor.YELLOW));
        invocation.source().sendMessage(Component.text("/lbal priority remove <joueur> - Supprimer une priorité", NamedTextColor.YELLOW));
        invocation.source().sendMessage(Component.text("/lbal priority list - Lister les priorités", NamedTextColor.YELLOW));
        invocation.source().sendMessage(Component.text("/lbal reload - Recharger la configuration", NamedTextColor.YELLOW));
        invocation.source().sendMessage(Component.text("/lbal connect <joueur> - Connecter un joueur", NamedTextColor.YELLOW));
    }
    
    private void showStatus(Invocation invocation) {
        invocation.source().sendMessage(Component.text("=== Load Balancer Status ===", NamedTextColor.GOLD));
        invocation.source().sendMessage(Component.text("Enabled: " + config.isEnabled(), NamedTextColor.YELLOW));
        invocation.source().sendMessage(Component.text("Strategy: " + loadBalancer.getCurrentStrategy(), NamedTextColor.YELLOW));
        invocation.source().sendMessage(Component.text("Target Servers: " + config.getTargetServers(), NamedTextColor.YELLOW));
        invocation.source().sendMessage(Component.text("Fallback Servers: " + config.getFallbackServers(), NamedTextColor.YELLOW));
        
        invocation.source().sendMessage(Component.text("\nServer Health:", NamedTextColor.GOLD));
        loadBalancer.getServerHealth().forEach((server, healthy) -> 
                invocation.source().sendMessage(Component.text("  " + server + ": " + (healthy ? "HEALTHY" : "UNHEALTHY"), 
                        healthy ? NamedTextColor.GREEN : NamedTextColor.RED)));
    }
    
    private void showCurrentStrategy(Invocation invocation) {
        invocation.source().sendMessage(Component.text("Current strategy: " + loadBalancer.getCurrentStrategy(), NamedTextColor.YELLOW));
    }
    
    private void setStrategy(Invocation invocation, String strategyName) {
        loadBalancer.updateStrategy(strategyName);
        invocation.source().sendMessage(Component.text("Strategy updated to: " + strategyName, NamedTextColor.GREEN));
    }
    
    private void addPriority(Invocation invocation, String[] args) {
        if (args.length < 4) {
            invocation.source().sendMessage(Component.text("Usage: /lbal priority add <joueur> <serveur1,serveur2,...>", NamedTextColor.RED));
            return;
        }
        
        String playerName = args[2];
        String[] servers = args[3].split(",");
        
        priorityManager.addPlayerPriority(playerName, List.of(servers));
        invocation.source().sendMessage(Component.text("Priority added for " + playerName + ": " + List.of(servers), NamedTextColor.GREEN));
    }
    
    private void removePriority(Invocation invocation, String playerName) {
        priorityManager.removePlayerPriority(playerName);
        invocation.source().sendMessage(Component.text("Priority removed for " + playerName, NamedTextColor.GREEN));
    }
    
    private void listPriorities(Invocation invocation) {
        invocation.source().sendMessage(Component.text("=== Player Priorities ===", NamedTextColor.GOLD));
        
        priorityManager.getAllPlayerPriorities().forEach((player, servers) -> 
                invocation.source().sendMessage(Component.text(player + ": " + servers, NamedTextColor.YELLOW)));
    }
    
    private void reloadConfig(Invocation invocation) {
        try {
            LoadBalancerConfig newConfig = LoadBalancerConfig.load();
            loadBalancer.reloadConfig(newConfig);
            priorityManager.reloadConfig(newConfig);
            invocation.source().sendMessage(Component.text("Configuration reloaded successfully!", NamedTextColor.GREEN));
        } catch (Exception e) {
            invocation.source().sendMessage(Component.text("Failed to reload configuration: " + e.getMessage(), NamedTextColor.RED));
            logger.error("Failed to reload configuration", e);
        }
    }
    
    private void connectPlayer(Invocation invocation, String playerName) {
        Player player = proxyServer.getPlayer(playerName).orElse(null);
        if (player == null) {
            invocation.source().sendMessage(Component.text("Player " + playerName + " not found", NamedTextColor.RED));
            return;
        }
        
        loadBalancer.selectServer(player).whenComplete((serverOpt, throwable) -> {
            if (throwable != null || serverOpt.isEmpty()) {
                invocation.source().sendMessage(Component.text("Failed to select server for " + playerName, NamedTextColor.RED));
                return;
            }
            
            player.createConnectionRequest(serverOpt.get()).fireAndForget();
            invocation.source().sendMessage(Component.text("Connecting " + playerName + " to " + 
                    serverOpt.get().getServerInfo().getName(), NamedTextColor.GREEN));
        });
    }
    
    @Override
    public List<String> suggest(Invocation invocation) {
        String[] args = invocation.arguments();
        
        if (args.length == 1) {
            return List.of("status", "strategy", "priority", "reload", "connect");
        }
        
        if (args.length == 2) {
            switch (args[0].toLowerCase()) {
                case "strategy":
                    return List.of("round-robin", "least-connections", "weighted-round-robin", "random");
                case "priority":
                    return List.of("add", "remove", "list");
                case "connect":
                    return proxyServer.getAllPlayers().stream()
                            .map(Player::getUsername)
                            .toList();
            }
        }
        
        return List.of();
    }
    
    @Override
    public boolean hasPermission(Invocation invocation) {
        return invocation.source().hasPermission("lbal.admin");
    }
}
