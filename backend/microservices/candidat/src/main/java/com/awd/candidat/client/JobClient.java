package com.awd.candidat.client;

import com.awd.candidat.dto.JobDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

/**
 * Atelier OpenFeign : client declaratif du microservice Job.
 *
 * <p>Chaque methode correspond a un endpoint de {@code JobController} (microservice Job) :
 * OpenFeign genere l'implementation qui envoie la requete HTTP et convertit le JSON en {@link JobDTO}.</p>
 *
 * <ul>
 *   <li>{@code name = "job"} : nom logique du service, c'est-a-dire le {@code spring.application.name}
 *       du microservice Job (JOB dans Eureka).</li>
 *   <li>{@code url} : adresse directe du service Job, lue dans {@code job.service.url}
 *       (http://localhost:8082 par defaut, comme dans l'enonce). Si cette propriete est laissee
 *       vide, Feign passe par Eureka + Spring Cloud LoadBalancer et trouve Job par son nom.</li>
 * </ul>
 */
@FeignClient(name = "job", url = "${job.service.url:http://localhost:8082}")
public interface JobClient {

    /** GET /api/jobs du microservice Job. */
    @GetMapping("/api/jobs")
    List<JobDTO> findAll();

    /** GET /api/jobs/{id} du microservice Job. Un 404 de Job leve {@code FeignException.NotFound}. */
    @GetMapping("/api/jobs/{id}")
    JobDTO findById(@PathVariable("id") Long id);
}
