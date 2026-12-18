package com.awd.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.loadbalancer.core.RandomLoadBalancer;
import org.springframework.cloud.loadbalancer.core.RoundRobinLoadBalancer;
import org.springframework.cloud.loadbalancer.support.LoadBalancerClientFactory;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifie la configuration finale (profil par defaut dynamic-props) sans Eureka.
 */
@SpringBootTest(properties = "eureka.client.enabled=false")
class GatewayApplicationTests {

    @Autowired
    private RouteLocator routeLocator;

    @Autowired
    private LoadBalancerClientFactory loadBalancerClientFactory;

    @Test
    void dynamicRoutesAreLoaded() {
        List<String> ids = routeLocator.getRoutes().map(Route::getId).collectList().block();
        assertThat(ids).contains("CANDIDAT", "JOB", "MEETING", "NOTIFICATION", "CANDIDATURE");
    }

    @Test
    void candidatRouteUsesEurekaAndStripPrefix() {
        Route candidat = routeLocator.getRoutes()
                .filter(route -> route.getId().equals("CANDIDAT"))
                .blockFirst();
        assertThat(candidat).isNotNull();
        assertThat(candidat.getUri().toString()).isEqualTo("lb://candidat");
        assertThat(candidat.getFilters()).isNotEmpty();
    }

    @Test
    void randomIsAppliedToCandidatOnly() {
        // Question 3 : Random pour Candidat, Round Robin (defaut) pour les autres services
        assertThat(loadBalancerClientFactory.getInstance("candidat")).isInstanceOf(RandomLoadBalancer.class);
        assertThat(loadBalancerClientFactory.getInstance("job")).isInstanceOf(RoundRobinLoadBalancer.class);
        assertThat(loadBalancerClientFactory.getInstance("meeting")).isInstanceOf(RoundRobinLoadBalancer.class);
    }
}
