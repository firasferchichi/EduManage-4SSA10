package tn.unicore.edumanage.frais.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import tn.unicore.edumanage.frais.domain.Facture;
import tn.unicore.edumanage.frais.repository.FactureRepository;
import tn.unicore.edumanage.frais.repository.TarifRepository;

import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class FraisApiIntegrationTest {
    private final HttpClient httpClient = HttpClient.newHttpClient();

    @LocalServerPort
    private int port;

    @Autowired
    private FactureRepository factureRepository;

    @Autowired
    private TarifRepository tarifRepository;

    @BeforeEach
    void nettoyer() {
        factureRepository.deleteAll();
        tarifRepository.deleteAll();
    }

    @Test
    void creeEtListeLesTarifs() throws Exception {
        var creation = envoyer("POST", "/api/tarifs",
                "{\"libelle\":\"Scolarite\",\"description\":\"Annuelle\",\"montant\":1200.00,\"actif\":true}");
        assertThat(creation.statusCode()).isEqualTo(201);
        assertThat(creation.body()).contains("Scolarite", "1200.00");

        var liste = envoyer("GET", "/api/tarifs", null);
        assertThat(liste.statusCode()).isEqualTo(200);
        assertThat(liste.body()).contains("Scolarite");
    }

    @Test
    void retourneLesErreursDeValidationDansUneReponseStructuree() throws Exception {
        var response = envoyer("POST", "/api/tarifs",
                "{\"libelle\":\"\",\"description\":\"\",\"montant\":0.00,\"actif\":true}");

        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.body()).contains("\"validationErrors\"", "\"libelle\"", "\"montant\"");
    }

    @Test
    void recupereUneFactureExistante() throws Exception {
        var factureId = creerFacture();

        var response = envoyer("GET", "/api/factures/" + factureId, null);

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).contains("FAC-", "100.00", "EN_ATTENTE");
    }

    @Test
    void filtreLesFacturesParEtudiant() throws Exception {
        creerFacture(42L);
        var autreId = factureRepository.save(new Facture("FAC-" + UUID.randomUUID(),
                84L, new BigDecimal("50.00"))).getId();

        var response = envoyer("GET", "/api/factures?etudiantId=42", null);

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).contains("FAC-");
        assertThat(response.body()).doesNotContain(factureRepository.findById(autreId).orElseThrow().getNumero());
    }

    @Test
    void accepteUnPaiementValide() throws Exception {
        var factureId = creerFacture();

        var response = envoyer("POST", "/api/factures/" + factureId + "/paiements",
                "{\"montant\":30.00,\"methode\":\"VIREMENT\",\"reference\":\"TRX-1\"}");

        assertThat(response.statusCode()).isEqualTo(201);
        assertThat(response.body()).contains("\"montantPaye\":30.00", "\"montantRestant\":70.00",
                "PARTIELLEMENT_PAYEE");
    }

    @Test
    void refuseUnPaiementSuperieurAuSolde() throws Exception {
        var factureId = creerFacture();

        var response = envoyer("POST", "/api/factures/" + factureId + "/paiements",
                "{\"montant\":100.01,\"methode\":\"CARTE\"}");

        assertThat(response.statusCode()).isEqualTo(409);
        assertThat(response.body()).contains("depasse");
    }

    @Test
    void refuseLePaiementApresAnnulation() throws Exception {
        var factureId = creerFacture();
        var annulation = envoyer("PATCH", "/api/factures/" + factureId + "/annuler", null);
        assertThat(annulation.statusCode()).isEqualTo(200);

        var paiement = envoyer("POST", "/api/factures/" + factureId + "/paiements",
                "{\"montant\":10.00,\"methode\":\"ESPECES\"}");

        assertThat(paiement.statusCode()).isEqualTo(409);
        assertThat(paiement.body()).contains("annulee");
    }

    @Test
    void annuleUneFacture() throws Exception {
        var factureId = creerFacture();

        var response = envoyer("PATCH", "/api/factures/" + factureId + "/annuler", null);

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).contains("ANNULEE");
    }

    @Test
    void telechargeUnPdfValide() throws Exception {
        var factureId = creerFacture();

        var response = envoyerOctets("/api/factures/" + factureId + "/pdf");

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.headers().firstValue("Content-Type").orElse(""))
                .startsWith("application/pdf");
        assertThat(new String(response.body(), 0, 5, StandardCharsets.US_ASCII)).isEqualTo("%PDF-");
    }

    private long creerFacture() {
        return creerFacture(42L);
    }

    private long creerFacture(Long etudiantId) {
        var numero = "FAC-" + UUID.randomUUID();
        return factureRepository.save(new Facture(numero, etudiantId, new BigDecimal("100.00"))).getId();
    }

    private HttpResponse<String> envoyer(String method, String path, String json) throws Exception {
        var builder = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path));
        if (json != null) {
            builder.header("Content-Type", "application/json");
        }
        var request = builder.method(method, json == null
                ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(json)).build();
        return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<byte[]> envoyerOctets(String path) throws Exception {
        var request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).GET().build();
        return httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());
    }
}
