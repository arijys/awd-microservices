package com.awd.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * API Gateway : point d'entree unique (port 8085) vers les microservices.
 *
 * <p>Partie 1 de l'atelier : {@code @EnableDiscoveryClient} enregistre la Gateway aupres d'Eureka
 * et lui permet de lire le registre. ({@code @EnableEurekaClient}, cite dans l'enonce, n'existe
 * plus depuis Spring Cloud 2022 : {@code @EnableDiscoveryClient} est l'annotation a utiliser.)</p>
 *
 * <p>Les routes ne sont pas declarees ici mais dans des profils, pour pouvoir lancer chaque methode
 * de l'atelier sans modifier le code :</p>
 * <ul>
 *   <li>{@code static-java}   : Partie 2, methode 1 (classe {@code config.StaticRoutesConfig})</li>
 *   <li>{@code static-props}  : Partie 2, methode 2 ({@code application-static-props.properties})</li>
 *   <li>{@code dynamic-java}  : Partie 3, methode 1 (classe {@code config.DynamicRoutesConfig})</li>
 *   <li>{@code dynamic-props} : Partie 3, methode 2 ({@code application-dynamic-props.properties}) - profil par defaut</li>
 * </ul>
 */
@SpringBootApplication
@EnableDiscoveryClient
public class GatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }
}
