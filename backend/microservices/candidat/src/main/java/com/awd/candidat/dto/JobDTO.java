package com.awd.candidat.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Atelier OpenFeign : job tel que recu du microservice Job.
 *
 * <p>Simple objet de transfert (DTO) : il n'est pas persiste dans la base de Candidat et aucun
 * repository Job n'existe ici. Ses attributs reprennent les proprietes JSON de {@code JobResponse}
 * (microservice Job) ; les autres proprietes (description, date, category) sont ignorees.</p>
 */
@Schema(description = "Job read from the Job microservice through OpenFeign")
@JsonIgnoreProperties(ignoreUnknown = true)
public class JobDTO {

    @Schema(example = "1")
    private Long id;

    @Schema(example = "Java Spring Boot Developer")
    private String name;

    @Schema(example = "true")
    private boolean available;

    public JobDTO() {
    }

    public JobDTO(Long id, String name, boolean available) {
        this.id = id;
        this.name = name;
        this.available = available;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
}
