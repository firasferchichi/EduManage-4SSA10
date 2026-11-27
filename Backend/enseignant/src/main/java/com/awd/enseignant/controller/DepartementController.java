package com.awd.enseignant.controller;

import com.awd.enseignant.dto.DepartementRequest;
import com.awd.enseignant.dto.DepartementResponse;
import com.awd.enseignant.exception.ErrorResponse;
import com.awd.enseignant.service.DepartementService;
import io.swagger.v3.oas.annotations.Operation;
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
@RequestMapping("/api/departements")
@RequiredArgsConstructor
@Tag(name = "Départements", description = "Gestion des départements")
public class DepartementController {

    private final DepartementService departementService;

    @PostMapping
    @Operation(summary = "Créer un département")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Département créé"),
            @ApiResponse(responseCode = "400", description = "Données invalides",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Code déjà utilisé",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<DepartementResponse> create(@Valid @RequestBody DepartementRequest request) {
        DepartementResponse created = departementService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    @Operation(summary = "Lister les départements (avec le nombre d'enseignants)")
    public List<DepartementResponse> findAll() {
        return departementService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un département")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Département trouvé"),
            @ApiResponse(responseCode = "404", description = "Département introuvable",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public DepartementResponse findById(@PathVariable Long id) {
        return departementService.findById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un département")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Département modifié"),
            @ApiResponse(responseCode = "404", description = "Département introuvable",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Code déjà utilisé",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public DepartementResponse update(@PathVariable Long id, @Valid @RequestBody DepartementRequest request) {
        return departementService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer un département vide")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Département supprimé"),
            @ApiResponse(responseCode = "404", description = "Département introuvable",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Des enseignants y sont encore rattachés",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public void delete(@PathVariable Long id) {
        departementService.delete(id);
    }
}
