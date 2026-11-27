package com.awd.enseignant.controller;

import com.awd.enseignant.dto.AbsenceRequest;
import com.awd.enseignant.dto.AbsenceResponse;
import com.awd.enseignant.exception.ErrorResponse;
import com.awd.enseignant.service.AbsenceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/enseignants/{enseignantId}/absences")
@RequiredArgsConstructor
@Tag(name = "Absences", description = "Absences déclarées par un enseignant")
public class AbsenceController {

    private final AbsenceService absenceService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Déclarer une absence")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Absence enregistrée"),
            @ApiResponse(responseCode = "400", description = "Dates invalides",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Enseignant introuvable",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Absence déjà déclarée sur la période",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public AbsenceResponse declarer(@PathVariable Long enseignantId, @Valid @RequestBody AbsenceRequest request) {
        return absenceService.declarer(enseignantId, request);
    }

    @GetMapping
    @Operation(summary = "Historique des absences d'un enseignant (plus récentes d'abord)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des absences"),
            @ApiResponse(responseCode = "404", description = "Enseignant introuvable",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public List<AbsenceResponse> findAll(@PathVariable Long enseignantId) {
        return absenceService.findByEnseignant(enseignantId);
    }

    @PatchMapping("/{absenceId}/justification")
    @Operation(summary = "Marquer une absence comme justifiée ou non")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Absence mise à jour"),
            @ApiResponse(responseCode = "404", description = "Absence introuvable",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public AbsenceResponse justifier(@PathVariable Long enseignantId,
                                     @PathVariable Long absenceId,
                                     @RequestParam boolean justifiee) {
        return absenceService.justifier(enseignantId, absenceId, justifiee);
    }

    @DeleteMapping("/{absenceId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer une absence")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Absence supprimée"),
            @ApiResponse(responseCode = "404", description = "Absence introuvable",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public void delete(@PathVariable Long enseignantId, @PathVariable Long absenceId) {
        absenceService.delete(enseignantId, absenceId);
    }
}
