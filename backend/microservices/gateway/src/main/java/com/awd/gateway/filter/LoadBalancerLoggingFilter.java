package com.awd.gateway.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.loadbalancer.Response;
import org.springframework.cloud.client.loadbalancer.reactive.ReactiveLoadBalancer;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.filter.ReactiveLoadBalancerClientFilter;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.loadbalancer.support.LoadBalancerClientFactory;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import static org.springframework.cloud.gateway.support.ServerWebExchangeUtils.GATEWAY_LOADBALANCER_RESPONSE_ATTR;
import static org.springframework.cloud.gateway.support.ServerWebExchangeUtils.GATEWAY_ROUTE_ATTR;

/**
 * Partie 3 (questions 2.b et 3) : rend le load balancing visible.
 *
 * <p>Ce filtre global s'execute juste APRES le filtre de load balancing de la Gateway
 * ({@link ReactiveLoadBalancerClientFilter}). Pour chaque requete routee vers une URI
 * {@code lb://...}, il :</p>
 * <ul>
 *   <li>ecrit dans la console une ligne {@code [LB]} avec l'instance choisie et la classe
 *       de l'algorithme utilise (RoundRobinLoadBalancer, RandomLoadBalancer...) ;</li>
 *   <li>ajoute l'en-tete de reponse {@code X-Served-By: host:port}, visible dans Postman.</li>
 * </ul>
 * Exemple de log : {@code [LB] route=CANDIDAT service=candidat strategie=RoundRobinLoadBalancer -> instance 192.168.1.10:9081}
 */
@Component
public class LoadBalancerLoggingFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(LoadBalancerLoggingFilter.class);

    private final LoadBalancerClientFactory clientFactory;

    public LoadBalancerLoggingFilter(LoadBalancerClientFactory clientFactory) {
        this.clientFactory = clientFactory;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        Response<ServiceInstance> lbResponse = exchange.getAttribute(GATEWAY_LOADBALANCER_RESPONSE_ATTR);
        Route route = exchange.getAttribute(GATEWAY_ROUTE_ATTR);

        if (lbResponse != null && lbResponse.hasServer() && route != null) {
            ServiceInstance instance = lbResponse.getServer();
            // Nom du service tel qu'ecrit dans la route (lb://candidat -> "candidat").
            // C'est ce nom qui sert de cle a @LoadBalancerClient(name = "candidat").
            String serviceId = route.getUri().getHost();
            String target = instance.getHost() + ":" + instance.getPort();

            log.info("[LB] route={} service={} strategie={} -> instance {}",
                    route.getId(), serviceId, strategyOf(serviceId), target);

            exchange.getResponse().beforeCommit(() -> {
                exchange.getResponse().getHeaders().set("X-Served-By", target);
                return Mono.empty();
            });
        }
        return chain.filter(exchange);
    }

    /** Classe de l'algorithme de load balancing configure pour ce service. */
    private String strategyOf(String serviceId) {
        ReactiveLoadBalancer<ServiceInstance> loadBalancer = clientFactory.getInstance(serviceId);
        return loadBalancer == null ? "inconnue" : loadBalancer.getClass().getSimpleName();
    }

    @Override
    public int getOrder() {
        return ReactiveLoadBalancerClientFilter.LOAD_BALANCER_CLIENT_FILTER_ORDER + 1;
    }
}
