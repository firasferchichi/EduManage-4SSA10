package tn.unicore.edumanage.frais.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Component;
import tn.unicore.edumanage.frais.api.dto.FactureResponse;
import tn.unicore.edumanage.frais.service.error.PdfGenerationException;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.Normalizer;

@Component
public class FacturePdfGenerator {
    public byte[] generer(FactureResponse facture) {
        try (var document = new PDDocument(); var output = new ByteArrayOutputStream()) {
            var page = new PDPage(PDRectangle.A4);
            document.addPage(page);
            var font = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
            try (var content = new PDPageContentStream(document, page)) {
                content.beginText();
                content.setFont(font, 16);
                content.newLineAtOffset(50, 780);
                content.showText("Facture " + nettoyer(facture.numero()));
                content.setFont(font, 11);
                content.newLineAtOffset(0, -28);
                content.showText("Etudiant: " + facture.etudiantId());
                content.newLineAtOffset(0, -20);
                content.showText("Date d'emission: " + facture.dateEmission());
                content.newLineAtOffset(0, -20);
                content.showText("Statut: " + facture.statut());
                content.newLineAtOffset(0, -32);
                content.showText("Lignes:");
                for (var ligne : facture.lignes()) {
                    content.newLineAtOffset(0, -18);
                    content.showText(nettoyer(ligne.libelle()) + " x" + ligne.quantite()
                            + " - " + ligne.montant() + " TND");
                }
                content.newLineAtOffset(0, -28);
                content.showText("Total: " + facture.montantTotal() + " TND");
                content.newLineAtOffset(0, -18);
                content.showText("Paye: " + facture.montantPaye() + " TND");
                content.newLineAtOffset(0, -18);
                content.showText("Reste: " + facture.montantRestant() + " TND");
                content.endText();
            }
            document.save(output);
            return output.toByteArray();
        } catch (IOException exception) {
            throw new PdfGenerationException("Impossible de generer le PDF de la facture " + facture.numero(), exception);
        }
    }

    private String nettoyer(String texte) {
        if (texte == null) {
            return "";
        }
        return Normalizer.normalize(texte, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replaceAll("[^\\x20-\\x7E]", "?");
    }
}
