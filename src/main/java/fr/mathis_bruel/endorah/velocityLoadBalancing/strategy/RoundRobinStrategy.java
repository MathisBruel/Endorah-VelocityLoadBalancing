package fr.mathis_bruel.endorah.velocityLoadBalancing.strategy;

import com.velocitypowered.api.proxy.server.RegisteredServer;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

public class RoundRobinStrategy implements LoadBalanceStrategy {
    private final AtomicInteger currentIndex = new AtomicInteger(0);
    
    @Override
    public Optional<RegisteredServer> selectServer(List<RegisteredServer> servers, String playerName) {
        if (servers.isEmpty()) {
            return Optional.empty();
        }
        
        int index = currentIndex.getAndIncrement() % servers.size();
        return Optional.of(servers.get(index));
    }
    
    @Override
    public String getName() {
        return "round-robin";
    }
}
