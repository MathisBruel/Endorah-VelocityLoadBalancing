package fr.mathis_bruel.endorah.velocityLoadBalancing.strategy;

import com.velocitypowered.api.proxy.server.RegisteredServer;
import java.util.List;
import java.util.Optional;
import java.util.Random;

public class RandomStrategy implements LoadBalanceStrategy {
    private final Random random = new Random();
    
    @Override
    public Optional<RegisteredServer> selectServer(List<RegisteredServer> servers, String playerName) {
        if (servers.isEmpty()) {
            return Optional.empty();
        }
        
        int index = random.nextInt(servers.size());
        return Optional.of(servers.get(index));
    }
    
    @Override
    public String getName() {
        return "random";
    }
}
