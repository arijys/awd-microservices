package com.awd.gateway.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.springframework.cloud.gateway.support.ServerWebExchangeUtils.CIRCUITBREAKER_EXECUTION_EXCEPTION_ATTR;

/**
 * BONUS : controleur de repli appele par le filtre CircuitBreaker
 * ({@code fallbackUri=forward:/fallback/candidat}) quand Candidat ne repond pas.
 */
@RestController
public class FallbackController {

    // @RequestMapping (et pas seulement @GetMapping) : le "forward" garde la methode HTTP
    // d'origine, un POST /candidat/... en echec arrive donc ici en POST.
    @RequestMapping("/fallback/candidat")
    public Mono<ResponseEntity<Map<String, Object>>> candidatFallback(ServerWebExchange exchange) {
        Throwable cause = exchange.getAttribute(CIRCUITBREAKER_EXECUTION_EXCEPTION_ATTR);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("message", "Service Candidat temporairement indisponible");
        body.put("degraded", true);
        // ConnectException / NotFoundException : appel tente puis echoue (circuit encore CLOSED)
        // CallNotPermittedException : circuit OPEN, Candidat n'est meme plus appele
        body.put("cause", cause == null ? null : cause.getClass().getSimpleName());

        return Mono.just(ResponseEntity.ok(body));
    }
}
