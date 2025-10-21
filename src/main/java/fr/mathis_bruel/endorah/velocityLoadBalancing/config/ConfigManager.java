package fr.mathis_bruel.endorah.velocityLoadBalancing.config;

import com.typesafe.config.Config;
import com.typesafe.config.ConfigFactory;
import com.typesafe.config.ConfigResolveOptions;
import com.velocitypowered.api.plugin.PluginContainer;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class ConfigManager {
    private final PluginContainer plugin;
    private final Logger logger;
    private final Path dataDirectory;
    
    public ConfigManager(PluginContainer plugin, Logger logger, Path dataDirectory) {
        this.plugin = plugin;
        this.logger = logger;
        this.dataDirectory = dataDirectory;
    }
    
    public LoadBalancerConfig loadConfig() {
        try {
            Path configFile = dataDirectory.resolve("loadbalancer.conf");
            
            if (!Files.exists(configFile)) {
                createDefaultConfig(configFile);
                logger.info("Created default configuration file: {}", configFile);
            }
            
            Config config = ConfigFactory.parseFile(configFile.toFile())
                    .resolve(ConfigResolveOptions.defaults());
            
            return new LoadBalancerConfig(config);
        } catch (Exception e) {
            logger.error("Failed to load configuration, using defaults", e);
            return createDefaultConfig();
        }
    }
    
    private void createDefaultConfig(Path configFile) throws IOException {
        Files.createDirectories(dataDirectory);
        
        try (InputStream defaultConfig = plugin.getClass().getClassLoader()
                .getResourceAsStream("application.conf")) {
            
            if (defaultConfig != null) {
                Files.copy(defaultConfig, configFile, StandardCopyOption.REPLACE_EXISTING);
            } else {
                createDefaultConfigContent(configFile);
            }
        }
    }
    
    private void createDefaultConfigContent(Path configFile) throws IOException {
        String defaultConfigContent = """
                loadbalancer {
                    enabled = true
                    strategy = "round-robin"
                    target-servers = ["lobby", "survival", "creative"]
                    fallback-servers = ["lobby"]
                    max-connections-per-server = 50
                    health-check-enabled = true
                    health-check-interval = 30
                    connection-timeout = 5000
                    priority-enabled = true
                    max-retries = 3
                    debug = false
                    
                    server-weights {
                        lobby = 1
                        survival = 2
                        creative = 1
                    }
                    
                    player-priorities {
                        "admin1" = ["lobby", "survival", "creative"]
                        "admin2" = ["survival", "lobby", "creative"]
                        "vip1" = ["survival", "lobby"]
                        "vip2" = ["creative", "survival"]
                    }
                }
                """;
        
        Files.write(configFile, defaultConfigContent.getBytes());
    }
    
    private LoadBalancerConfig createDefaultConfig() {
        Config defaultConfig = ConfigFactory.parseString("""
                loadbalancer {
                    enabled = true
                    strategy = "round-robin"
                    target-servers = ["lobby"]
                    fallback-servers = ["lobby"]
                    max-connections-per-server = 50
                    health-check-enabled = true
                    health-check-interval = 30
                    connection-timeout = 5000
                    priority-enabled = false
                    max-retries = 3
                    debug = false
                    
                    server-weights {
                        lobby = 1
                    }
                    
                    player-priorities {
                    }
                }
                """).resolve(ConfigResolveOptions.defaults());
        
        return new LoadBalancerConfig(defaultConfig);
    }
}
