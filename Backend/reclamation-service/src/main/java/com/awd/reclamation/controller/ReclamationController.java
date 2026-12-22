package com.awd.reclamation.controller;

import com.awd.reclamation.config.Roles;
import com.awd.reclamation.dto.ReclamationRequest;
import com.awd.reclamation.dto.ReclamationResponse;
import com.awd.reclamation.dto.ReclamationStatutRequest;
import com.awd.reclamation.entity.StatutReclamation;
import com.awd.reclamation.entity.TypeAuteur;
import com.awd.reclamation.exception.ErrorResponse;
import com.awd.reclamation.service.ReclamationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/reclamations")
@RequiredArgsConstructor
@Tag(name = "Réclamations", description = "Dépôt et traitement des réclamations")
public class ReclamationController {

    private final ReclamationService reclamationService;

    @PostMapping
    @Operation(summary = "Déposer une réclamation (statut EN_ATTENTE, référence générée)")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Réclamation créée"),
            @ApiResponse(responseCode = "400", description = "Données invalides",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PreAuthorize(Roles.DEPOSANTS)
    public ResponseEntity<ReclamationResponse> create(@Valid @RequestBody ReclamationRequest request) {
        ReclamationResponse created = reclamationService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    @Operation(summary = "Lister les réclamations (les plus récentes d'abord), filtre optionnel par statut")
    @PreAuthorize(Roles.ADMIN)
    public List<ReclamationResponse> findAll(
            @Parameter(description = "EN_ATTENTE, EN_COURS, RESOLUE ou REJETEE")
            @RequestParam(required = false) StatutReclamation statut) {
        return reclamationService.findAll(statut);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter une réclamation")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Réclamation trouvée"),
            @ApiResponse(responseCode = "404", description = "Réclamation introuvable",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PreAuthorize(Roles.DEPOSANTS)
    public ReclamationResponse findById(@PathVariable String id) {
        return reclamationService.findById(id);
    }

    @GetMapping("/reference/{reference}")
    @Operation(summary = "Consulter une réclamation par sa référence (ex : REC-2026-0001)")
    @PreAuthorize(Roles.DEPOSANTS)
    public ReclamationResponse findByReference(@PathVariable String reference) {
        return reclamationService.findByReference(reference);
    }

    @GetMapping("/auteur/{typeAuteur}/{auteurId}")
    @Operation(summary = "Réclamations d'un étudiant ou d'un enseignant")
    @PreAuthorize(Roles.DEPOSANTS)
    public List<ReclamationResponse> findByAuteur(@PathVariable TypeAuteur typeAuteur, @PathVariable Long auteurId) {
        return reclamationService.findByAuteur(typeAuteur, auteurId);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier une réclamation (seulement tant qu'elle est EN_ATTENTE)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Réclamation modifiée"),
            @ApiResponse(responseCode = "404", description = "Réclamation introuvable",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Réclamation déjà prise en charge",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PreAuthorize(Roles.DEPOSANTS)
    public ReclamationResponse update(@PathVariable String id, @Valid @RequestBody ReclamationRequest request) {
        return reclamationService.update(id, request);
    }

    @PatchMapping("/{id}/statut")
    @Operation(summary = "Traiter une réclamation : EN_COURS, RESOLUE ou REJETEE (réponse obligatoire pour clôturer)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Statut mis à jour"),
            @ApiResponse(responseCode = "400", description = "Transition invalide ou réponse manquante",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Réclamation introuvable",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Réclamation déjà clôturée",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PreAuthorize(Roles.ADMIN)
    public ReclamationResponse changerStatut(@PathVariable String id, @Valid @RequestBody ReclamationStatutRequest request) {
        return reclamationService.changerStatut(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer une réclamation")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Réclamation supprimée"),
            @ApiResponse(responseCode = "404", description = "Réclamation introuvable",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PreAuthorize(Roles.ADMIN)
    public void delete(@PathVariable String id) {
        reclamationService.delete(id);
    }
}
