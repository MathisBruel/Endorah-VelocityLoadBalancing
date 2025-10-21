package fr.mathis_bruel.endorah.velocityLoadBalancing;

import com.google.inject.Inject;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.plugin.PluginContainer;
import com.velocitypowered.api.proxy.ProxyServer;
import fr.mathis_bruel.endorah.velocityLoadBalancing.command.LoadBalancerCommand;
import fr.mathis_bruel.endorah.velocityLoadBalancing.config.ConfigManager;
import fr.mathis_bruel.endorah.velocityLoadBalancing.config.LoadBalancerConfig;
import fr.mathis_bruel.endorah.velocityLoadBalancing.listener.LoadBalancerListener;
import fr.mathis_bruel.endorah.velocityLoadBalancing.priority.PlayerPriorityManager;
import org.slf4j.Logger;

import java.nio.file.Path;

@Plugin(id = "velocityloadbalancing", name = "VelocityLoadBalancing", version = BuildConstants.VERSION)
public class Main {

    @Inject
    private Logger logger;
    
    @Inject
    private ProxyServer proxyServer;
    
    @Inject
    private PluginContainer pluginContainer;
    
    private LoadBalancer loadBalancer;
    private LoadBalancerConfig config;
    private PlayerPriorityManager priorityManager;

    @Subscribe
    public void onProxyInitialization(ProxyInitializeEvent event) {
        try {
            logger.info("Initializing Velocity Load Balancing Plugin...");
            
            Path dataDirectory = Path.of("plugins/VelocityLoadBalancing");
            
            ConfigManager configManager = new ConfigManager(pluginContainer, logger, dataDirectory);
            config = configManager.loadConfig();
            
            if (!config.isEnabled()) {
                logger.info("Load balancer is disabled in configuration");
                return;
            }
            
            loadBalancer = new LoadBalancer(proxyServer, config, logger, pluginContainer);
            priorityManager = new PlayerPriorityManager(config, logger);
            
            LoadBalancerListener listener = new LoadBalancerListener(loadBalancer, config, logger, proxyServer, pluginContainer);
            proxyServer.getEventManager().register(this, listener);
            
            LoadBalancerCommand command = new LoadBalancerCommand(loadBalancer, config, priorityManager, proxyServer, logger);
            proxyServer.getCommandManager().register("lbal", command, "loadbalancer", "lb");
            
            logger.info("Velocity Load Balancing Plugin initialized successfully!");
            logger.info("Strategy: {}", loadBalancer.getCurrentStrategy());
            logger.info("Target servers: {}", config.getTargetServers());
            logger.info("Priority system: {}", config.isPriorityEnabled() ? "enabled" : "disabled");
            
        } catch (Exception e) {
            logger.error("Failed to initialize Velocity Load Balancing Plugin", e);
        }
    }
}
