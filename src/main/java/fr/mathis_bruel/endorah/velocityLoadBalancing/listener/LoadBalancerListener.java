package fr.mathis_bruel.endorah.velocityLoadBalancing.listener;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.LoginEvent;
import com.velocitypowered.api.event.player.ServerPreConnectEvent;
import com.velocitypowered.api.event.player.ServerConnectedEvent;
import com.velocitypowered.api.plugin.PluginContainer;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import fr.mathis_bruel.endorah.velocityLoadBalancing.LoadBalancer;
import fr.mathis_bruel.endorah.velocityLoadBalancing.config.LoadBalancerConfig;
import org.slf4j.Logger;

import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

public class LoadBalancerListener {
    private final LoadBalancer loadBalancer;
    private final LoadBalancerConfig config;
    private final Logger logger;
    private final ProxyServer proxyServer;
    private final PluginContainer pluginContainer;
    private final Set<String> processingPlayers = ConcurrentHashMap.newKeySet();
    
    public LoadBalancerListener(LoadBalancer loadBalancer, LoadBalancerConfig config, Logger logger, ProxyServer proxyServer, PluginContainer pluginContainer) {
        this.loadBalancer = loadBalancer;
        this.config = config;
        this.logger = logger;
        this.proxyServer = proxyServer;
        this.pluginContainer = pluginContainer;
    }
    
    @Subscribe
    public void onLogin(LoginEvent event) {
        if (!config.isEnabled()) {
            return;
        }
        
        String playerName = event.getPlayer().getUsername();
        
        if (config.isDebugEnabled()) {
            logger.info("Player {} logging in, will be processed by ServerPreConnect", playerName);
        }
    }
    
    @Subscribe
    public void onServerPreConnect(ServerPreConnectEvent event) {
        if (!config.isEnabled()) {
            return;
        }
        
        Player player = event.getPlayer();
        String playerName = player.getUsername();
        
        if (config.isDebugEnabled()) {
            logger.info("ServerPreConnect event for player: {}", playerName);
            if (event.getResult().getServer().isPresent()) {
                logger.info("Player {} connecting to: {}", playerName, 
                        event.getResult().getServer().get().getServerInfo().getName());
            } else {
                logger.info("Player {} has no target server", playerName);
            }
        }
        
        // Éviter de traiter plusieurs fois le même joueur
        if (processingPlayers.contains(playerName)) {
            if (config.isDebugEnabled()) {
                logger.info("Player {} is already being processed", playerName);
            }
            return;
        }
        
        // Marquer le joueur comme en cours de traitement
        processingPlayers.add(playerName);
        
        if (config.isDebugEnabled()) {
            logger.info("Intercepting connection for player: {} - will redirect via load balancer", playerName);
        }
        
        // Sélectionner le serveur optimal de manière synchrone
        try {
            Optional<RegisteredServer> serverOpt = loadBalancer.selectServer(player).join();
            
            if (serverOpt.isEmpty()) {
                logger.warn("No server available for player: {}", playerName);
                processingPlayers.remove(playerName);
                return;
            }
            
            RegisteredServer selectedServer = serverOpt.get();
            
            if (config.isDebugEnabled()) {
                logger.info("Selected server {} for player: {}", 
                        selectedServer.getServerInfo().getName(), playerName);
            }
            
            // Modifier l'event pour rediriger vers le serveur sélectionné
            event.setResult(ServerPreConnectEvent.ServerResult.allowed(selectedServer));
            
        } catch (Exception e) {
            logger.error("Exception in ServerPreConnect for {}: {}", playerName, e.getMessage());
            processingPlayers.remove(playerName);
        }
    }
    
    @Subscribe
    public void onServerConnected(ServerConnectedEvent event) {
        if (!config.isEnabled()) {
            return;
        }
        
        Player player = event.getPlayer();
        String playerName = player.getUsername();
        String serverName = event.getServer().getServerInfo().getName();
        
        if (config.isDebugEnabled()) {
            logger.info("Player {} successfully connected to server: {}", playerName, serverName);
        }
        
        // Nettoyer le set des joueurs en cours de traitement
        processingPlayers.remove(playerName);
    }
    
}
