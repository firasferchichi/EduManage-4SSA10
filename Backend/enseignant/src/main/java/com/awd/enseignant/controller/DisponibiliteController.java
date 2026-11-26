package com.awd.enseignant.controller;

import com.awd.enseignant.dto.DisponibiliteRequest;
import com.awd.enseignant.dto.DisponibiliteResponse;
import com.awd.enseignant.exception.ErrorResponse;
import com.awd.enseignant.service.DisponibiliteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/enseignants/{enseignantId}/disponibilites")
@RequiredArgsConstructor
@Tag(name = "Disponibilités", description = "Plages horaires hebdomadaires d'un enseignant")
public class DisponibiliteController {

    private final DisponibiliteService disponibiliteService;

    @GetMapping
    @Operation(summary = "Disponibilités d'un enseignant",
            description = "Utilisé par cours (Feign) pour planifier les séances.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des plages, triées par jour puis heure"),
            @ApiResponse(responseCode = "404", description = "Enseignant introuvable",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public List<DisponibiliteResponse> findAll(@PathVariable Long enseignantId) {
        return disponibiliteService.findByEnseignant(enseignantId);
    }

    @PutMapping
    @Operation(summary = "Remplacer toutes les disponibilités d'un enseignant",
            description = "Envoie la liste complète ; une liste vide supprime toutes les plages.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Disponibilités mises à jour"),
            @ApiResponse(responseCode = "400", description = "Plage invalide ou chevauchement",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Enseignant introuvable",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public List<DisponibiliteResponse> remplacer(@PathVariable Long enseignantId,
                                                 @RequestBody List<@Valid DisponibiliteRequest> requests) {
        return disponibiliteService.remplacer(enseignantId, requests);
    }
}
