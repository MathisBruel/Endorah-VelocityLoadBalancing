package fr.mathis_bruel.endorah.velocityLoadBalancing.strategy;

import com.velocitypowered.api.proxy.ProxyServer;
import fr.mathis_bruel.endorah.velocityLoadBalancing.config.LoadBalancerConfig;

import java.util.Map;

public class StrategyFactory {
    private final ProxyServer proxyServer;
    private final LoadBalancerConfig config;
    
    public StrategyFactory(ProxyServer proxyServer, LoadBalancerConfig config) {
        this.proxyServer = proxyServer;
        this.config = config;
    }
    
    public LoadBalanceStrategy createStrategy(String strategyName) {
        switch (strategyName.toLowerCase()) {
            case "round-robin":
                return new RoundRobinStrategy();
            case "least-connections":
                return new LeastConnectionsStrategy(proxyServer);
            case "weighted-round-robin":
                return new WeightedRoundRobinStrategy(config.getServerWeights());
            case "random":
                return new RandomStrategy();
            default:
                return new RoundRobinStrategy();
        }
    }
}
