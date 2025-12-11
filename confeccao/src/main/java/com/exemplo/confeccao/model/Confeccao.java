package com.exemplo.confeccao.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data // Gera Getters, Setters, ToString, etc. (Lombok)
@NoArgsConstructor
@AllArgsConstructor
public class Confeccao {

    @Id
    // Não usamos @GeneratedValue pois o usuário define o ID do Lote
    private Long id;

    private String tituloEtapa; // corte, costura, travete, aprontamento
    private Integer quantidade;
    private Boolean concluida = false;
}