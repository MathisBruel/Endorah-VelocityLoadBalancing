package fr.mathis_bruel.endorah.velocityLoadBalancing.strategy;

import com.velocitypowered.api.proxy.server.RegisteredServer;
import java.util.List;
import java.util.Optional;

public interface LoadBalanceStrategy {
    Optional<RegisteredServer> selectServer(List<RegisteredServer> servers, String playerName);
    String getName();
}
