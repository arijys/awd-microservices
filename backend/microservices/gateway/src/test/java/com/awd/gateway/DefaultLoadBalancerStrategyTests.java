package com.awd.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.loadbalancer.core.RoundRobinLoadBalancer;
import org.springframework.cloud.loadbalancer.support.LoadBalancerClientFactory;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Question 2.b : sans configuration particuliere, tous les services (Candidat compris)
 * utilisent l'algorithme par defaut, RoundRobinLoadBalancer.
 */
@SpringBootTest(properties = {
        "eureka.client.enabled=false",
        "atelier.loadbalancer.candidat.random=false"
})
class DefaultLoadBalancerStrategyTests {

    @Autowired
    private LoadBalancerClientFactory loadBalancerClientFactory;

    @Test
    void defaultStrategyIsRoundRobin() {
        assertThat(loadBalancerClientFactory.getInstance("candidat")).isInstanceOf(RoundRobinLoadBalancer.class);
        assertThat(loadBalancerClientFactory.getInstance("job")).isInstanceOf(RoundRobinLoadBalancer.class);
    }
}
