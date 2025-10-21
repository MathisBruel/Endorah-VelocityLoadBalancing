package fr.mathis_bruel.endorah.velocityLoadBalancing.config;

import com.typesafe.config.Config;
import com.typesafe.config.ConfigFactory;
import com.typesafe.config.ConfigParseOptions;
import com.typesafe.config.ConfigResolveOptions;
import com.velocitypowered.api.proxy.server.RegisteredServer;

import java.io.InputStream;
import java.util.*;

public class LoadBalancerConfig {
    private final Config config;
    
    public LoadBalancerConfig(Config config) {
        this.config = config;
    }
    
    public static LoadBalancerConfig load() {
        try {
            Config config = ConfigFactory.parseResources("application.conf")
                    .resolve(ConfigResolveOptions.defaults());
            
            return new LoadBalancerConfig(config);
        } catch (Exception e) {
            throw new RuntimeException("Failed to load configuration", e);
        }
    }
    
    public String getStrategy() {
        return config.getString("loadbalancer.strategy");
    }
    
    public List<String> getTargetServers() {
        return config.getStringList("loadbalancer.target-servers");
    }
    
    public List<String> getFallbackServers() {
        return config.getStringList("loadbalancer.fallback-servers");
    }
    
    public boolean isEnabled() {
        return config.getBoolean("loadbalancer.enabled");
    }
    
    public int getMaxConnectionsPerServer() {
        return config.getInt("loadbalancer.max-connections-per-server");
    }
    
    public long getHealthCheckInterval() {
        return config.getLong("loadbalancer.health-check-interval");
    }
    
    public boolean isHealthCheckEnabled() {
        return config.getBoolean("loadbalancer.health-check-enabled");
    }
    
    public int getConnectionTimeout() {
        return config.getInt("loadbalancer.connection-timeout");
    }
    
    public Map<String, List<String>> getPlayerPriorities() {
        Map<String, List<String>> priorities = new HashMap<>();
        Config prioritiesConfig = config.getConfig("loadbalancer.player-priorities");
        
        for (String key : prioritiesConfig.root().keySet()) {
            priorities.put(key, prioritiesConfig.getStringList(key));
        }
        
        return priorities;
    }
    
    public Map<String, Integer> getServerWeights() {
        Map<String, Integer> weights = new HashMap<>();
        Config weightsConfig = config.getConfig("loadbalancer.server-weights");
        
        for (String key : weightsConfig.root().keySet()) {
            weights.put(key, weightsConfig.getInt(key));
        }
        
        return weights;
    }
    
    public boolean isPriorityEnabled() {
        return config.getBoolean("loadbalancer.priority-enabled");
    }
    
    public int getMaxRetries() {
        return config.getInt("loadbalancer.max-retries");
    }
    
    public boolean isDebugEnabled() {
        return config.getBoolean("loadbalancer.debug");
    }
}
