package tn.unicore.edumanage.frais.service;

import org.apache.pdfbox.Loader;
import org.junit.jupiter.api.Test;
import tn.unicore.edumanage.frais.api.dto.FactureResponse;
import tn.unicore.edumanage.frais.domain.StatutFacture;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class FacturePdfGeneratorTest {
    private final FacturePdfGenerator generator = new FacturePdfGenerator();

    @Test
    void genereUnPdfLisiblePourUneFacture() throws Exception {
        var facture = new FactureResponse(1L, "FAC-1", 42L, Instant.parse("2026-01-15T10:00:00Z"),
                new BigDecimal("100.00"), new BigDecimal("25.00"), new BigDecimal("75.00"),
                StatutFacture.PARTIELLEMENT_PAYEE, List.of(), List.of());

        var bytes = generator.generer(facture);

        try (var document = Loader.loadPDF(bytes)) {
            assertThat(document.getNumberOfPages()).isEqualTo(1);
        }
    }
}
