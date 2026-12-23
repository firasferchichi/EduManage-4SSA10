package tn.unicore.edumanage.frais.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.unicore.edumanage.frais.api.dto.CreatePaiementRequest;
import tn.unicore.edumanage.frais.api.dto.CreateTarifRequest;
import tn.unicore.edumanage.frais.api.dto.FactureResponse;
import tn.unicore.edumanage.frais.api.dto.PaiementResponse;
import tn.unicore.edumanage.frais.api.dto.TarifResponse;
import tn.unicore.edumanage.frais.service.FactureService;
import tn.unicore.edumanage.frais.service.TarifService;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Frais", description = "Gestion des tarifs, factures et paiements")
public class FraisController {
    private final TarifService tarifService;
    private final FactureService factureService;

    public FraisController(TarifService tarifService, FactureService factureService) {
        this.tarifService = tarifService;
        this.factureService = factureService;
    }

    @PostMapping("/tarifs")
    @Operation(summary = "Creer un tarif")
    public ResponseEntity<TarifResponse> creerTarif(@Valid @RequestBody CreateTarifRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tarifService.creer(request));
    }

    @GetMapping("/tarifs")
    @Operation(summary = "Lister les tarifs")
    public List<TarifResponse> listerTarifs() {
        return tarifService.lister();
    }

    @GetMapping("/factures")
    @Operation(summary = "Lister les factures, avec filtre optionnel par etudiant")
    public List<FactureResponse> listerFactures(@RequestParam(required = false) Long etudiantId) {
        return factureService.lister(etudiantId);
    }

    @PostMapping("/factures")
    @Operation(summary = "Creer la facture d'un etudiant")
    public ResponseEntity<FactureResponse> creerFacture(@RequestParam Long etudiantId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(factureService.creerFacture(etudiantId));
    }

    @GetMapping("/factures/{id}")
    @Operation(summary = "Consulter une facture")
    public FactureResponse obtenirFacture(@PathVariable Long id) {
        return factureService.obtenir(id);
    }

    @PostMapping("/factures/{id}/paiements")
    @Operation(summary = "Enregistrer un paiement sur une facture")
    public ResponseEntity<FactureResponse> enregistrerPaiement(
            @PathVariable Long id, @Valid @RequestBody CreatePaiementRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(factureService.enregistrerPaiement(id, request));
    }

    @GetMapping("/factures/{id}/paiements")
    @Operation(summary = "Lister les paiements d'une facture")
    public List<PaiementResponse> listerPaiements(@PathVariable Long id) {
        return factureService.obtenir(id).paiements();
    }

    @PatchMapping("/factures/{id}")
    @Operation(summary = "Modifier le statut d'une facture")
    public FactureResponse modifierFacture(@PathVariable Long id) {
        return factureService.annuler(id);
    }

    @PatchMapping("/factures/{id}/annuler")
    @Operation(summary = "Annuler une facture non payee")
    public FactureResponse annulerFacture(@PathVariable Long id) {
        return factureService.annuler(id);
    }

    @GetMapping(value = "/factures/{id}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    @Operation(summary = "Telecharger une facture en PDF")
    public ResponseEntity<byte[]> telechargerPdf(@PathVariable Long id) {
        var headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment().filename("facture-" + id + ".pdf").build());
        return new ResponseEntity<>(factureService.genererPdf(id), headers, HttpStatus.OK);
    }
}
