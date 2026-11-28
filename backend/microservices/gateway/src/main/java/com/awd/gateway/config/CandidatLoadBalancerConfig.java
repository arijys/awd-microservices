package com.awd.gateway.config;

import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.loadbalancer.core.RandomLoadBalancer;
import org.springframework.cloud.loadbalancer.core.ReactorLoadBalancer;
import org.springframework.cloud.loadbalancer.core.ServiceInstanceListSupplier;
import org.springframework.cloud.loadbalancer.support.LoadBalancerClientFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;

/**
 * Configuration du load balancer du service Candidat (squelette de l'enonce complete).
 *
 * <p>ATTENTION : volontairement SANS {@code @Configuration}. Cette classe est chargee uniquement
 * dans le contexte du service "candidat", via
 * {@code @LoadBalancerClient(name = "candidat", configuration = CandidatLoadBalancerConfig.class)}
 * (voir {@link LoadBalancerConfig}). Avec {@code @Configuration}, le component scan la chargerait
 * dans le contexte principal et le Random s'appliquerait a tous les services.</p>
 */
public class CandidatLoadBalancerConfig {

    @Bean
    public ReactorLoadBalancer<ServiceInstance> randomLoadBalancer(
            Environment environment,
            LoadBalancerClientFactory factory) {
        // Nom du service dont on construit le load balancer : ici "candidat"
        String name = environment.getProperty(LoadBalancerClientFactory.PROPERTY_NAME);
        // RandomLoadBalancer : choisit une instance au hasard parmi celles fournies par Eureka
        return new RandomLoadBalancer(
                factory.getLazyProvider(name, ServiceInstanceListSupplier.class),
                name);
    }
}
