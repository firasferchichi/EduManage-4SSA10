package tn.unicore.edumanage.frais.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.unicore.edumanage.frais.api.dto.CreateTarifRequest;
import tn.unicore.edumanage.frais.domain.Tarif;
import tn.unicore.edumanage.frais.repository.TarifRepository;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TarifServiceTest {
    @Mock
    private TarifRepository tarifRepository;

    @InjectMocks
    private TarifService tarifService;

    @Test
    void creeEtRetourneUnTarif() {
        when(tarifRepository.save(any(Tarif.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = tarifService.creer(new CreateTarifRequest(
                "  Scolarite  ", "Annee universitaire", new BigDecimal("1200.00"), true));

        assertThat(response.libelle()).isEqualTo("Scolarite");
        assertThat(response.montant()).isEqualByComparingTo("1200.00");
        assertThat(response.actif()).isTrue();
        verify(tarifRepository).save(any(Tarif.class));
    }

    @Test
    void retourneLesTarifsExistants() {
        var tarif = new Tarif("Inscription", null, new BigDecimal("80.00"), true);
        when(tarifRepository.findAllByOrderByIdAsc()).thenReturn(List.of(tarif));

        var result = tarifService.lister();

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().libelle()).isEqualTo("Inscription");
        assertThat(result.getFirst().montant()).isEqualByComparingTo("80.00");
    }
}
