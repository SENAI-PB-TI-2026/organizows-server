package br.senai.organizows.service;

import br.senai.organizows.dto.localizacao.LocalizacaoRequestDTO;
import br.senai.organizows.exception.LocalizacaoComMateriaisException;
import br.senai.organizows.exception.ResourceNotFoundException;
import br.senai.organizows.repository.LocalizacaoRepository;
import br.senai.organizows.repository.MaterialRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class LocalizacaoServiceTest {

    private final LocalizacaoRepository localizacaoRepository = mock(LocalizacaoRepository.class);
    private final MaterialRepository materialRepository = mock(MaterialRepository.class);
    private final LocalizacaoService localizacaoService =
            new LocalizacaoService(localizacaoRepository, materialRepository);

    @Test
    void impedeCadastroComPaiInexistente() {
        long paiId = 999L;
        LocalizacaoRequestDTO cadastro = new LocalizacaoRequestDTO();
        cadastro.setCodigo("SALA-A");
        cadastro.setNome("Sala A");
        cadastro.setLocalPaiId(paiId);
        when(localizacaoRepository.findById(paiId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> localizacaoService.criar(cadastro));

        verify(localizacaoRepository).findById(paiId);
        verifyNoMoreInteractions(localizacaoRepository);
    }

    @Test
    void impedeExclusaoDeLocalizacaoComMaterial() {
        long localizacaoId = 1L;
        when(localizacaoRepository.existsById(localizacaoId)).thenReturn(true);
        when(localizacaoRepository.existsByLocalPaiId(localizacaoId)).thenReturn(false);
        when(materialRepository.existsByLocalizacaoId(localizacaoId)).thenReturn(true);

        assertThrows(LocalizacaoComMateriaisException.class,
                () -> localizacaoService.excluir(localizacaoId));

        verify(localizacaoRepository, never()).deleteById(localizacaoId);
    }
}
