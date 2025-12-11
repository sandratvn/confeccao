package com.exemplo.confeccao.service;

import com.exemplo.confeccao.model.Confeccao;
import com.exemplo.confeccao.repository.ConfeccaoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class ConfeccaoService {

    @Autowired
    private ConfeccaoRepository repository;

    // Mapa para definir a ordem das etapas
    private final Map<String, Integer> ordemEtapas = Map.of(
            "corte", 1,
            "costura", 2,
            "travete", 3,
            "aprontamento", 4
    );

    public List<Confeccao> listarTodas() {
        return repository.findAll();
    }

    public Confeccao buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Lote não encontrado: " + id));
    }

    public void salvarNovo(Confeccao confeccao) {
        if (repository.existsById(confeccao.getId())) {
            throw new IllegalArgumentException("Já existe um lote com este ID.");
        }
        // Validação inicial: Só pode começar no Corte? (Opcional, mas boa prática)
        if (!confeccao.getTituloEtapa().equalsIgnoreCase("corte")) {
            throw new IllegalArgumentException("Um novo lote deve começar na etapa de Corte.");
        }
        repository.save(confeccao);
    }

    public void atualizar(Confeccao novaInfo) {
        Confeccao antigaInfo = buscarPorId(novaInfo.getId());

        String etapaAntiga = antigaInfo.getTituloEtapa().toLowerCase();
        String etapaNova = novaInfo.getTituloEtapa().toLowerCase();

        // 1. Validação de Sequência
        int ordemAntiga = ordemEtapas.getOrDefault(etapaAntiga, 0);
        int ordemNova = ordemEtapas.getOrDefault(etapaNova, 0);

        // Permite salvar na mesma etapa (apenas atualização de dados) ou avançar para a próxima
        if (ordemNova != ordemAntiga && ordemNova != ordemAntiga + 1) {
            throw new IllegalArgumentException("Violação de sequência: De " + etapaAntiga + " só pode ir para a próxima etapa.");
        }

        // 2. Validação de Quantidade (Regra: Não pode ser maior que 5 da anterior)
        // Se mudou de etapa, verifica a regra.
        if (ordemNova > ordemAntiga) {
            int diferenca = novaInfo.getQuantidade() - antigaInfo.getQuantidade();
            if (diferenca > 5) {
                throw new IllegalArgumentException("A quantidade não pode ser maior que 5 unidades em relação à etapa anterior.");
            }
        }

        // Atualiza os dados
        antigaInfo.setTituloEtapa(novaInfo.getTituloEtapa());
        antigaInfo.setQuantidade(novaInfo.getQuantidade());
        antigaInfo.setConcluida(novaInfo.getConcluida());

        repository.save(antigaInfo);
    }

    public void excluir(Long id) {
        repository.deleteById(id);
    }
}