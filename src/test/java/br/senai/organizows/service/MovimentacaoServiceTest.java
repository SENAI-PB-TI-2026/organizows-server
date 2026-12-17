package br.senai.organizows.service;

import br.senai.organizows.model.Material;
import br.senai.organizows.repository.LocalizacaoRepository;
import br.senai.organizows.repository.MaterialRepository;
import br.senai.organizows.repository.MovimentacaoRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static br.senai.organizows.model.TipoMovimentacao.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MovimentacaoServiceTest {

    private final MaterialRepository materiais = mock(MaterialRepository.class);
    private final MovimentacaoRepository movimentos = mock(MovimentacaoRepository.class);
    private final MaterialService service = new MaterialService(materiais, mock(LocalizacaoRepository.class), movimentos);

    @Test
    void entradaSeguidaDeConsumoAtivaAlertaAbaixoDoMinimo() {
        Material material = Material.builder().quantidadeMinima(15).build();
        when(materiais.findByIdForUpdate(1L)).thenReturn(Optional.of(material));
        when(materiais.save(material)).thenReturn(material);

        var entrada = service.registrarMovimentacao(1L, ENTRADA, 20);
        var consumo = service.registrarMovimentacao(1L, CONSUMO, 10);

        assertEquals(20, entrada.getQuantidadeDisponivel());
        assertFalse(entrada.getAlertaReposicao());
        assertEquals(10, consumo.getQuantidadeDisponivel());
        assertTrue(consumo.getAlertaReposicao());
        verify(movimentos, times(2)).save(any());
    }

    @Test
    void rejeitaBaixaSemSaldo() {
        Material material = Material.builder().quantidadeDisponivel(2).build();
        when(materiais.findByIdForUpdate(1L)).thenReturn(Optional.of(material));

        assertThrows(IllegalArgumentException.class, () -> service.registrarMovimentacao(1L, BAIXA, 3));

        assertEquals(2, material.getQuantidadeDisponivel());
        verifyNoInteractions(movimentos);
        verify(materiais, never()).save(any());
    }

    @Test
    void rejeitaQuantidadeNaoPositivaAntesDeGravar() {
        assertThrows(IllegalArgumentException.class, () -> service.registrarMovimentacao(1L, SAIDA, -1));
        assertThrows(IllegalArgumentException.class, () -> service.registrarMovimentacao(1L, ENTRADA, 0));
        verifyNoInteractions(materiais, movimentos);
    }
}
