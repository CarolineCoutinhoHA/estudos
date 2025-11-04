package com.example.demo.mapper;

import com.example.demo.dto.ProdutoRequestDTO;
import com.example.demo.dto.ProdutoResponseDTO;
import com.example.demo.model.Produto;
import org.mapstruct.Mapper; // Anotação principal do MapStruct
import org.mapstruct.Mapping; // Regra de mapeamento customizada
import org.mapstruct.MappingTarget; // Marca o objeto que será modificado

@Mapper(componentModel = "spring") // [1] CRUCIAL: Diz ao Spring para injetar esta classe (Bean)
public interface ProdutoMapper {

    // ➡️ Entidade para DTO de Resposta (Copia tudo que tem o mesmo nome automaticamente)
    ProdutoResponseDTO toResponseDTO(Produto produto);

    // 🛑 MÉTODO toEntity (CRIAÇÃO DE PRODUTO)
    // Regra: Ignorar tudo que é preenchido pelo SISTEMA ou pelo SERVICE.
    @Mapping(target = "id", ignore = true) // Ignora: PK é gerada pelo DB.
    @Mapping(target = "version", ignore = true) // Ignora: Concorrência (contador).
    @Mapping(target = "uii", ignore = true) // Ignora: UUID interno gerado no @PrePersist.
    @Mapping(target = "disponivel", ignore = true) // Ignora: Valor padrão 'true' no Model.
    @Mapping(target = "criadoEm", ignore = true) // Ignora: Data de criação automática.
    @Mapping(target = "atualizadoEm", ignore = true) // Ignora: Data de atualização automática.
    @Mapping(target = "ultimoEditor", ignore = true) // Ignora: Preenchido pelo Spring Security (Token).
    @Mapping(target = "usuario", ignore = true) // Ignora: O Service buscará e chamará atribuirRegistrador().
    @Mapping(target = "dataDeLote", source = "dataDeLote")
    @Mapping(target = "dataValidade", source = "dataValidade")
    @Mapping(target = "quantidade", source = "quantidade")
    @Mapping(target = "preco", source = "preco")
    Produto toEntity(ProdutoRequestDTO dto);
    
    // 🛑 MÉTODO updateEntityFromDto (ATUALIZAÇÃO DE PRODUTO)
    // Permite que o Robô copie dados do DTO para o objeto EXISTENTE (produtoExistente).
    @Mapping(target = "id", ignore = true) // Protege: ID é imutável.
    @Mapping(target = "version", ignore = true) // Protege: Deixa o JPA incrementar.
    @Mapping(target = "criadoEm", ignore = true) // Protege: Data de criação é imutável.
    @Mapping(target = "usuario", ignore = true) // Protege: O Registrador é imutável no DB.
    @Mapping(target = "ultimoEditor", ignore = true) // Protege: Preenchido pelo usuário logado (Token).
    @Mapping(target = "atualizadoEm", ignore = true) // Protege: Deixa o JPA/Auditing setar o novo timestamp.
    // ⚠️ NOTA: Deixamos dataDeLote/dataValidade SEM ignore para permitir a correção humana.
    void updateEntityFromDto(ProdutoRequestDTO dto, @MappingTarget Produto produtoExistente); 
    // @MappingTarget: Marca 'produtoExistente' como o alvo da modificação.
}