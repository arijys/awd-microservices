package com.awd.gateway.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClient;
import org.springframework.context.annotation.Configuration;

/**
 * Partie 3 - question 3 : algorithme Random applique UNIQUEMENT au service Candidat.
 *
 * <p>{@code @LoadBalancerClient(name = "candidat", ...)} : Spring Cloud LoadBalancer cree un
 * petit contexte Spring par service. Pour le service "candidat" (le nom ecrit dans
 * {@code lb://candidat}), ce contexte charge en plus {@link CandidatLoadBalancerConfig}, qui
 * remplace le RoundRobinLoadBalancer par defaut par un RandomLoadBalancer. Les autres services
 * (job, meeting, notification...) gardent le Round Robin.</p>
 *
 * <p>Pourquoi deux classes ? La documentation Spring Cloud LoadBalancer precise que la classe
 * passee en {@code configuration} ne doit PAS etre annotee {@code @Configuration} (ni etre
 * detectee par le component scan). Sinon son bean est cree dans le contexte principal et
 * s'applique a TOUS les services. C'est le piege du squelette de l'enonce, ou la meme classe
 * porte {@code @Configuration} et {@code @LoadBalancerClient}.</p>
 *
 * <p>Interrupteur pour l'atelier : {@code atelier.loadbalancer.candidat.random=false} desactive
 * cette configuration (retour au Round Robin pour tout le monde, utile pour la question 2.b).</p>
 */
@Configuration
@ConditionalOnProperty(name = "atelier.loadbalancer.candidat.random", havingValue = "true", matchIfMissing = true)
@LoadBalancerClient(name = "candidat", configuration = CandidatLoadBalancerConfig.class)
public class LoadBalancerConfig {
}
