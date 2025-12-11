package com.exemplo.confeccao;

import com.exemplo.confeccao.model.Confeccao;
import com.exemplo.confeccao.repository.ConfeccaoRepository;
import com.exemplo.confeccao.service.ConfeccaoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConfeccaoServiceTest {

    @InjectMocks
    private ConfeccaoService service;

    @Mock
    private ConfeccaoRepository repository;

    @Test
    @DisplayName("Deve impedir quantidade maior que 5 em relação a etapa anterior")
    void testeQuantidadeNaoPermitida() {
        // Cenário: Lote estava em Corte com 100 peças
        Confeccao loteAntigo = new Confeccao(1L, "corte", 100, true);

        // Ação: Usuário tenta passar para Costura com 106 peças (> 5 de diferença)
        Confeccao loteNovo = new Confeccao(1L, "costura", 106, false);

        when(repository.findById(1L)).thenReturn(Optional.of(loteAntigo));

        // Verificação: Deve lançar exceção
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            service.atualizar(loteNovo);
        });

        assertEquals("A quantidade não pode ser maior que 5 unidades em relação à etapa anterior.", exception.getMessage());
    }

    @Test
    @DisplayName("Deve impedir burla na sequência das ações (pular etapas)")
    void testeSequenciaInvalida() {
        // Cenário: Lote está em Corte
        Confeccao loteAntigo = new Confeccao(2L, "corte", 50, true);

        // Ação: Usuário tenta pular direto para Aprontamento
        Confeccao loteNovo = new Confeccao(2L, "aprontamento", 50, false);

        when(repository.findById(2L)).thenReturn(Optional.of(loteAntigo));

        // Verificação
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            service.atualizar(loteNovo);
        });

        assertTrue(exception.getMessage().contains("Violação de sequência"));
    }

    @Test
    @DisplayName("Deve permitir avanço correto com quantidade válida")
    void testeFluxoCorreto() {
        // Cenário: Corte (100) -> Costura (102) -> Diferença de 2 (OK)
        Confeccao loteAntigo = new Confeccao(3L, "corte", 100, true);
        Confeccao loteNovo = new Confeccao(3L, "costura", 102, false);

        when(repository.findById(3L)).thenReturn(Optional.of(loteAntigo));

        assertDoesNotThrow(() -> service.atualizar(loteNovo));
    }
}