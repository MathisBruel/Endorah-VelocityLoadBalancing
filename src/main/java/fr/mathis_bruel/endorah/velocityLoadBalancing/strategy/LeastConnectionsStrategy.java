package fr.mathis_bruel.endorah.velocityLoadBalancing.strategy;

import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import java.util.List;
import java.util.Optional;
import java.util.Comparator;

public class LeastConnectionsStrategy implements LoadBalanceStrategy {
    private final ProxyServer proxyServer;
    
    public LeastConnectionsStrategy(ProxyServer proxyServer) {
        this.proxyServer = proxyServer;
    }
    
    @Override
    public Optional<RegisteredServer> selectServer(List<RegisteredServer> servers, String playerName) {
        if (servers.isEmpty()) {
            return Optional.empty();
        }
        
        return servers.stream()
                .min(Comparator.comparingInt(this::getPlayerCount));
    }
    
    private int getPlayerCount(RegisteredServer server) {
        return proxyServer.getAllPlayers().stream()
                .filter(player -> player.getCurrentServer()
                        .map(connection -> connection.getServer().equals(server))
                        .orElse(false))
                .mapToInt(player -> 1)
                .sum();
    }
    
    @Override
    public String getName() {
        return "least-connections";
    }
}
