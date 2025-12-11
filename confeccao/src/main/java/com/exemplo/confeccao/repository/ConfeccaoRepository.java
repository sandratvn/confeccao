package com.exemplo.confeccao.repository;

import com.exemplo.confeccao.model.Confeccao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ConfeccaoRepository extends JpaRepository<Confeccao, Long> {
}