package fr.mathis_bruel.endorah.velocityLoadBalancing;

import com.velocitypowered.api.plugin.PluginContainer;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import fr.mathis_bruel.endorah.velocityLoadBalancing.config.LoadBalancerConfig;
import fr.mathis_bruel.endorah.velocityLoadBalancing.strategy.LoadBalanceStrategy;
import fr.mathis_bruel.endorah.velocityLoadBalancing.strategy.StrategyFactory;
import org.slf4j.Logger;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

public class LoadBalancer {
    private final ProxyServer proxyServer;
    private final LoadBalancerConfig config;
    private final Logger logger;
    private final StrategyFactory strategyFactory;
    private final Map<String, Integer> serverConnections = new ConcurrentHashMap<>();
    private final Map<String, Boolean> serverHealth = new ConcurrentHashMap<>();
    private LoadBalanceStrategy strategy;
    private final PluginContainer pluginContainer;
    
    public LoadBalancer(ProxyServer proxyServer, LoadBalancerConfig config, Logger logger, PluginContainer pluginContainer) {
        this.proxyServer = proxyServer;
        this.config = config;
        this.logger = logger;
        this.pluginContainer = pluginContainer;
        this.strategyFactory = new StrategyFactory(proxyServer, config);
        this.strategy = strategyFactory.createStrategy(config.getStrategy());
        
        initializeServerHealth();
        startHealthCheck();
    }
    
    private void initializeServerHealth() {
        for (String serverName : config.getTargetServers()) {
            proxyServer.getServer(serverName).ifPresent(server -> {
                serverHealth.put(serverName, true);
                serverConnections.put(serverName, 0);
            });
        }
    }
    
    private void startHealthCheck() {
        if (!config.isHealthCheckEnabled()) {
            return;
        }
        
        proxyServer.getScheduler().buildTask(pluginContainer, this::performHealthCheck)
                .repeat(config.getHealthCheckInterval(), TimeUnit.SECONDS)
                .schedule();
    }
    
    private void performHealthCheck() {
        for (String serverName : config.getTargetServers()) {
            proxyServer.getServer(serverName).ifPresent(server -> {
                server.ping().whenComplete((ping, throwable) -> {
                    boolean isHealthy = throwable == null && ping != null;
                    serverHealth.put(serverName, isHealthy);
                    
                    if (config.isDebugEnabled()) {
                        logger.info("Health check for {}: {}", serverName, isHealthy ? "HEALTHY" : "UNHEALTHY");
                    }
                });
            });
        }
    }
    
    public CompletableFuture<Optional<RegisteredServer>> selectServer(Player player) {
        return CompletableFuture.supplyAsync(() -> {
            String playerName = player.getUsername();
            
            if (config.isDebugEnabled()) {
                logger.info("Selecting server for player: {}", playerName);
            }
            
            List<RegisteredServer> availableServers = getAvailableServers();
            
            if (availableServers.isEmpty()) {
                logger.warn("No available servers found for player: {}", playerName);
                return Optional.empty();
            }
            
            List<RegisteredServer> prioritizedServers = getPrioritizedServers(playerName, availableServers);
            RegisteredServer selectedServer = strategy.selectServer(prioritizedServers, playerName).orElse(null);
            
            if (selectedServer == null) {
                logger.warn("No server selected for player: {}", playerName);
                return Optional.empty();
            }
            
            if (config.isDebugEnabled()) {
                logger.info("Selected server {} for player: {}", selectedServer.getServerInfo().getName(), playerName);
            }
            
            return Optional.of(selectedServer);
        });
    }
    
    private List<RegisteredServer> getAvailableServers() {
        List<RegisteredServer> servers = new ArrayList<>();
        
        for (String serverName : config.getTargetServers()) {
            proxyServer.getServer(serverName).ifPresent(server -> {
                if (isServerAvailable(server)) {
                    servers.add(server);
                }
            });
        }
        
        return servers;
    }
    
    private boolean isServerAvailable(RegisteredServer server) {
        String serverName = server.getServerInfo().getName();
        
        if (!serverHealth.getOrDefault(serverName, false)) {
            return false;
        }
        
        int currentConnections = getPlayerCount(server);
        int maxConnections = config.getMaxConnectionsPerServer();
        
        return currentConnections < maxConnections;
    }
    
    private int getPlayerCount(RegisteredServer server) {
        return (int) proxyServer.getAllPlayers().stream()
                .filter(player -> player.getCurrentServer()
                        .map(connection -> connection.getServer().equals(server))
                        .orElse(false))
                .count();
    }
    
    private List<RegisteredServer> getPrioritizedServers(String playerName, List<RegisteredServer> availableServers) {
        if (!config.isPriorityEnabled()) {
            return availableServers;
        }
        
        Map<String, List<String>> priorities = config.getPlayerPriorities();
        List<String> playerPriorityServers = priorities.get(playerName);
        
        if (playerPriorityServers == null || playerPriorityServers.isEmpty()) {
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
    
    public void updateStrategy(String strategyName) {
        this.strategy = strategyFactory.createStrategy(strategyName);
        logger.info("Load balancing strategy updated to: {}", strategyName);
    }
    
    public String getCurrentStrategy() {
        return strategy.getName();
    }
    
    public Map<String, Integer> getServerConnections() {
        return new HashMap<>(serverConnections);
    }
    
    public Map<String, Boolean> getServerHealth() {
        return new HashMap<>(serverHealth);
    }
    
    public void reloadConfig(LoadBalancerConfig newConfig) {
        this.strategy = strategyFactory.createStrategy(newConfig.getStrategy());
        initializeServerHealth();
        logger.info("Load balancer configuration reloaded");
    }
}
