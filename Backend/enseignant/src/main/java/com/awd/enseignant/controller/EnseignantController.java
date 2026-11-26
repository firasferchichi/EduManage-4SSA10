package com.awd.enseignant.controller;

import com.awd.enseignant.dto.EnseignantRequest;
import com.awd.enseignant.dto.EnseignantResponse;
import com.awd.enseignant.dto.EnseignantStatutRequest;
import com.awd.enseignant.exception.ErrorResponse;
import com.awd.enseignant.service.EnseignantService;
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
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/enseignants")
@RequiredArgsConstructor
@Tag(name = "Enseignants", description = "CRUD du référentiel des enseignants")
public class EnseignantController {

    private final EnseignantService enseignantService;

    @PostMapping
    @Operation(summary = "Créer un enseignant")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Enseignant créé"),
            @ApiResponse(responseCode = "400", description = "Données invalides",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Département introuvable",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Matricule ou email déjà utilisé",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<EnseignantResponse> create(@Valid @RequestBody EnseignantRequest request) {
        EnseignantResponse created = enseignantService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    @Operation(summary = "Lister / rechercher les enseignants",
            description = "Tous les filtres sont optionnels et cumulables.")
    @ApiResponse(responseCode = "200", description = "Liste des enseignants")
    public List<EnseignantResponse> search(
            @Parameter(description = "Id du département") @RequestParam(required = false) Long departement,
            @Parameter(description = "true = actifs, false = inactifs") @RequestParam(required = false) Boolean actif,
            @Parameter(description = "Texte cherché dans nom, prénom, matricule, email") @RequestParam(required = false) String q) {
        return enseignantService.search(departement, actif, q);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un enseignant",
            description = "Utilisé par cours et evaluation (Feign) pour vérifier qu'un enseignant existe et est actif.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Enseignant trouvé"),
            @ApiResponse(responseCode = "404", description = "Enseignant introuvable",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public EnseignantResponse findById(@PathVariable Long id) {
        return enseignantService.findById(id);
    }

    @GetMapping("/keycloak/{keycloakId}")
    @Operation(summary = "Retrouver l'enseignant lié à un compte Keycloak")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Enseignant trouvé"),
            @ApiResponse(responseCode = "404", description = "Aucun enseignant lié",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public EnseignantResponse findByKeycloakId(@PathVariable String keycloakId) {
        return enseignantService.findByKeycloakId(keycloakId);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un enseignant")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Enseignant modifié"),
            @ApiResponse(responseCode = "400", description = "Données invalides",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Enseignant ou département introuvable",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Matricule ou email déjà utilisé",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public EnseignantResponse update(@PathVariable Long id, @Valid @RequestBody EnseignantRequest request) {
        return enseignantService.update(id, request);
    }

    @PatchMapping("/{id}/statut")
    @Operation(summary = "Activer / désactiver un enseignant")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Statut modifié"),
            @ApiResponse(responseCode = "404", description = "Enseignant introuvable",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public EnseignantResponse changerStatut(@PathVariable Long id, @Valid @RequestBody EnseignantStatutRequest request) {
        return enseignantService.changerStatut(id, request.actif());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer un enseignant (et ses disponibilités / absences)")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Enseignant supprimé"),
            @ApiResponse(responseCode = "404", description = "Enseignant introuvable",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public void delete(@PathVariable Long id) {
        enseignantService.delete(id);
    }
}
