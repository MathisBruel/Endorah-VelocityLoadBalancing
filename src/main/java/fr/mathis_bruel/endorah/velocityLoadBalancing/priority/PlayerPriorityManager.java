package fr.mathis_bruel.endorah.velocityLoadBalancing.priority;

import fr.mathis_bruel.endorah.velocityLoadBalancing.config.LoadBalancerConfig;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import org.slf4j.Logger;

import java.util.*;

public class PlayerPriorityManager {
    private final LoadBalancerConfig config;
    private final Logger logger;
    private final Map<String, List<String>> playerPriorities;
    private final Map<String, List<String>> groupPriorities;
    
    public PlayerPriorityManager(LoadBalancerConfig config, Logger logger) {
        this.config = config;
        this.logger = logger;
        this.playerPriorities = new HashMap<>();
        this.groupPriorities = new HashMap<>();
        
        loadPlayerPriorities();
    }
    
    private void loadPlayerPriorities() {
        Map<String, List<String>> configPriorities = config.getPlayerPriorities();
        
        for (Map.Entry<String, List<String>> entry : configPriorities.entrySet()) {
            String playerName = entry.getKey();
            List<String> servers = entry.getValue();
            
            playerPriorities.put(playerName.toLowerCase(), new ArrayList<>(servers));
            
            if (config.isDebugEnabled()) {
                logger.info("Loaded priorities for player {}: {}", playerName, servers);
            }
        }
    }
    
    public List<String> getPlayerPriorities(String playerName) {
        return playerPriorities.getOrDefault(playerName.toLowerCase(), new ArrayList<>());
    }
    
    public boolean hasPlayerPriority(String playerName) {
        return playerPriorities.containsKey(playerName.toLowerCase());
    }
    
    public List<RegisteredServer> prioritizeServers(String playerName, List<RegisteredServer> availableServers) {
        if (!config.isPriorityEnabled()) {
            return availableServers;
        }
        
        List<String> playerPriorityServers = getPlayerPriorities(playerName);
        
        if (playerPriorityServers.isEmpty()) {
            return availableServers;
        }
        
        List<RegisteredServer> prioritizedServers = new ArrayList<>();
        
        for (String priorityServerName : playerPriorityServers) {
            availableServers.stream()
                    .filter(server -> server.getServerInfo().getName().equals(priorityServerName))
                    .findFirst()
                    .ifPresent(prioritizedServers::add);
        }
        
        availableServers.stream()
                .filter(server -> !prioritizedServers.contains(server))
                .forEach(prioritizedServers::add);
        
        return prioritizedServers;
    }
    
    public void addPlayerPriority(String playerName, List<String> servers) {
        playerPriorities.put(playerName.toLowerCase(), new ArrayList<>(servers));
        
        if (config.isDebugEnabled()) {
            logger.info("Added priority for player {}: {}", playerName, servers);
        }
    }
    
    public void removePlayerPriority(String playerName) {
        playerPriorities.remove(playerName.toLowerCase());
        
        if (config.isDebugEnabled()) {
            logger.info("Removed priority for player: {}", playerName);
        }
    }
    
    public void updatePlayerPriority(String playerName, List<String> servers) {
        playerPriorities.put(playerName.toLowerCase(), new ArrayList<>(servers));
        
        if (config.isDebugEnabled()) {
            logger.info("Updated priority for player {}: {}", playerName, servers);
        }
    }
    
    public Map<String, List<String>> getAllPlayerPriorities() {
        return new HashMap<>(playerPriorities);
    }
    
    public void reloadConfig(LoadBalancerConfig newConfig) {
        this.playerPriorities.clear();
        loadPlayerPriorities();
        
        if (config.isDebugEnabled()) {
            logger.info("Player priorities reloaded");
        }
    }
}
