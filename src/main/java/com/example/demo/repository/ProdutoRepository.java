package com.example.demo.repository;

import com.example.demo.model.Produto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional(readOnly = true) // Otimização sênior
public interface ProdutoRepository extends JpaRepository<Produto, Long> {
    
    // Métodos customizados podem ser adicionados aqui nas branches avançadas
}