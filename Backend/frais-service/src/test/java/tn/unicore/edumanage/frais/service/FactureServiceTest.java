package tn.unicore.edumanage.frais.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.unicore.edumanage.frais.api.dto.CreatePaiementRequest;
import tn.unicore.edumanage.frais.domain.Facture;
import tn.unicore.edumanage.frais.domain.StatutFacture;
import tn.unicore.edumanage.frais.repository.FactureRepository;
import tn.unicore.edumanage.frais.repository.PaiementRepository;
import tn.unicore.edumanage.frais.service.error.BusinessConflictException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FactureServiceTest {
    @Mock
    private FactureRepository factureRepository;

    @Mock
    private PaiementRepository paiementRepository;

    @Mock
    private FacturePdfGenerator pdfGenerator;

    @InjectMocks
    private FactureService factureService;

    private Facture facture;

    @BeforeEach
    void initialiser() {
        facture = new Facture("FAC-2026-001", 42L, new BigDecimal("100.00"));
    }

    @Test
    void retourneUneFactureExistante() {
        when(factureRepository.findById(7L)).thenReturn(Optional.of(facture));

        var response = factureService.obtenir(7L);

        assertThat(response.numero()).isEqualTo("FAC-2026-001");
        assertThat(response.etudiantId()).isEqualTo(42L);
        assertThat(response.montantRestant()).isEqualByComparingTo("100.00");
    }

    @Test
    void accepteUnPaiementEtMetAJourLesTotaux() {
        when(factureRepository.findByIdForUpdate(7L)).thenReturn(Optional.of(facture));
        when(factureRepository.save(any(Facture.class))).thenAnswer(invocation -> invocation.getArgument(0));
        var request = new CreatePaiementRequest(new BigDecimal("35.00"), "VIREMENT", "TRX-1");

        var response = factureService.enregistrerPaiement(7L, request);

        assertThat(response.montantPaye()).isEqualByComparingTo("35.00");
        assertThat(response.montantRestant()).isEqualByComparingTo("65.00");
        assertThat(response.statut()).isEqualTo(StatutFacture.PARTIELLEMENT_PAYEE);
        assertThat(response.paiements()).hasSize(1);
        verify(paiementRepository).save(any());
    }

    @Test
    void soldeExactMarqueLaFactureCommePayee() {
        when(factureRepository.findByIdForUpdate(7L)).thenReturn(Optional.of(facture));
        when(factureRepository.save(any(Facture.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = factureService.enregistrerPaiement(7L,
                new CreatePaiementRequest(new BigDecimal("100.00"), "CARTE", null));

        assertThat(response.montantPaye()).isEqualByComparingTo("100.00");
        assertThat(response.montantRestant()).isEqualByComparingTo("0.00");
        assertThat(response.statut()).isEqualTo(StatutFacture.PAYEE);
    }

    @Test
    void refuseUnPaiementSuperieurAuSolde() {
        when(factureRepository.findByIdForUpdate(7L)).thenReturn(Optional.of(facture));

        assertThatThrownBy(() -> factureService.enregistrerPaiement(7L,
                new CreatePaiementRequest(new BigDecimal("100.01"), "CARTE", null)))
                .isInstanceOf(BusinessConflictException.class)
                .hasMessageContaining("depasse");
    }

    @Test
    void refuseUnPaiementSurUneFactureAnnulee() {
        facture.annuler();
        when(factureRepository.findByIdForUpdate(7L)).thenReturn(Optional.of(facture));

        assertThatThrownBy(() -> factureService.enregistrerPaiement(7L,
                new CreatePaiementRequest(new BigDecimal("10.00"), "ESPECES", null)))
                .isInstanceOf(BusinessConflictException.class)
                .hasMessageContaining("annulee");
    }

    @Test
    void annuleUneFactureNonPayee() {
        when(factureRepository.findByIdForUpdate(7L)).thenReturn(Optional.of(facture));
        when(factureRepository.save(any(Facture.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = factureService.annuler(7L);

        assertThat(response.statut()).isEqualTo(StatutFacture.ANNULEE);
        verify(factureRepository).save(facture);
    }
}
