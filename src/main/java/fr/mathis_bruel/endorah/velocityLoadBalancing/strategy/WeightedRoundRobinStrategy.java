package fr.mathis_bruel.endorah.velocityLoadBalancing.strategy;

import com.velocitypowered.api.proxy.server.RegisteredServer;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.Map;

public class WeightedRoundRobinStrategy implements LoadBalanceStrategy {
    private final AtomicInteger currentWeight = new AtomicInteger(0);
    private final Map<String, Integer> serverWeights;
    
    public WeightedRoundRobinStrategy(Map<String, Integer> serverWeights) {
        this.serverWeights = serverWeights;
    }
    
    @Override
    public Optional<RegisteredServer> selectServer(List<RegisteredServer> servers, String playerName) {
        if (servers.isEmpty()) {
            return Optional.empty();
        }
        
        int maxWeight = servers.stream()
                .mapToInt(server -> serverWeights.getOrDefault(server.getServerInfo().getName(), 1))
                .max()
                .orElse(1);
        
        int gcd = calculateGCD(servers);
        
        while (true) {
            int current = currentWeight.get();
            int next = (current + 1) % maxWeight;
            
            if (currentWeight.compareAndSet(current, next)) {
                for (RegisteredServer server : servers) {
                    int weight = serverWeights.getOrDefault(server.getServerInfo().getName(), 1);
                    if (next % (maxWeight / weight) == 0) {
                        return Optional.of(server);
                    }
                }
            }
        }
    }
    
    private int calculateGCD(List<RegisteredServer> servers) {
        int gcd = 1;
        for (RegisteredServer server : servers) {
            int weight = serverWeights.getOrDefault(server.getServerInfo().getName(), 1);
            gcd = gcd(gcd, weight);
        }
        return gcd;
    }
    
    private int gcd(int a, int b) {
        while (b != 0) {
            int temp = b;
            b = a % b;
            a = temp;
        }
        return a;
    }
    
    @Override
    public String getName() {
        return "weighted-round-robin";
    }
}
