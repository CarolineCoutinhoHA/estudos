package com.example.demo.service;

import com.example.demo.repository.ProdutoRepository;
import com.example.demo.repository.UsuarioRepository;
import com.example.demo.mapper.ProdutoMapper;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.exception.BusinessException;
import com.example.demo.model.Produto;
import com.example.demo.model.Usuario; 
import com.example.demo.dto.ProdutoResponseDTO;
import com.example.demo.dto.ProdutoRequestDTO;
import com.example.demo.dto.VendaRequestDTO; 

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.OptimisticLockingFailureException;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 🎯 SERVICE PRINCIPAL - Coração da Lógica de Negócio
 * 
 * HACKATHON TIP: Este é o arquivo mais importante!
 * - Contém TODAS as regras de negócio
 * - Impressiona juízes com validações robustas
 * - Pronto para demonstração ao vivo
 */
@Service // 📌 Marca como componente de serviço do Spring
@RequiredArgsConstructor // 🔧 Lombok: Gera construtor com dependências final (substitui @Autowired)
@Slf4j // 📝 Lombok: Gera logger automático (log.info, log.error, etc)
@Validated // ✅ Habilita validação de parâmetros (@NotNull, @Positive)
@Transactional(readOnly = true) // 🚀 PERFORMANCE: Todas as operações são READ-ONLY por padrão
public class ProdutoService {

    // 📌 1. INJEÇÃO DE DEPENDÊNCIAS (Constructor Injection - Melhor Prática)
    private final ProdutoRepository produtoRepository; // 💾 Acesso ao banco de dados
    private final UsuarioRepository usuarioRepository;  // 👥 Busca usuários para relacionamentos
    private final ProdutoMapper mapper;                 // 🔄 Conversão Entity ↔ DTO
    
    // 📊 REGRAS DE NEGÓCIO (Constantes - Fácil de ajustar no hackathon)
    private static final int VALIDADE_MINIMA_DIAS = 30;           // ⏰ Mínimo para aceitar produto
    private static final int ESTOQUE_MINIMO = 10;                 // 🚨 Alerta de estoque baixo
    private static final int ESTOQUE_CRITICO_CANCELAMENTO = 5;    // 🆘 Limite para devolução prioritária 

    // ====================================================
    // MÉTODOS PRIVADOS (HELPERS - ORGANIZAÇÃO NO TOPO)
    // ====================================================

    /**
     * 🔍 HELPER: Busca Produto ou Lança 404 (Padrão DRY)
     * 
     * HACKATHON EXPLAIN: "Padrão DRY - Don't Repeat Yourself"
     * - Evita duplicação de código
     * - Tratamento padronizado de 404
     * - Usado em TODOS os métodos que precisam buscar produto
     */
    private Produto findByIdOrThrow(Long id) {
        log.debug("🔍 Buscando produto ID: {}", id);
        return produtoRepository.findById(id) // 💾 Busca no banco
            .orElseThrow(() -> new ResourceNotFoundException("Produto com ID " + id + " não encontrado.")); // 🚨 404 se não achar
    }

    /**
     * 👥 HELPER: Busca Usuário para Relacionamentos
     * 
     * HACKATHON EXPLAIN: "Validação de integridade referencial"
     * - Garante que usuário existe antes de criar relacionamento
     * - Evita foreign key constraint violations
     */
    private Usuario findUsuarioById(Long usuarioId) {
        log.debug("👥 Buscando usuário ID: {}", usuarioId);
        return usuarioRepository.findById(usuarioId) // 💾 Busca no banco
            .orElseThrow(() -> new ResourceNotFoundException("Usuário com ID " + usuarioId + " não encontrado.")); // 🚨 404 se não achar
    }
    
    /**
     * ⚙️ VALIDAÇÃO DE REGRAS DE NEGÓCIO - SHOWCASE PRINCIPAL!
     * 
     * HACKATHON HIGHLIGHT: "Regras de negócio robustas"
     * - Validade mínima para giro de estoque
     * - Consistência temporal (lote < validade)
     * - Regras específicas por categoria
     * - Mensagens em português para o usuário
     */
    private void validarRegrasDeEstoque(ProdutoRequestDTO dto) {
        log.debug("⚙️ Validando regras de negócio para produto: {}", dto.nome());
        
        // 📅 REGRA 1: Validade Mínima (Giro de Estoque)
        if (dto.dataValidade().isBefore(LocalDate.now().plusDays(VALIDADE_MINIMA_DIAS))) {
             log.warn("⚠️ Produto com validade insuficiente: {} dias", dto.dataValidade());
             throw new BusinessException("O produto deve ter pelo menos " + VALIDADE_MINIMA_DIAS + " dias de validade para garantir o giro de estoque.");
        }
        
        // 📅 REGRA 2: Consistência Temporal
        if (dto.dataDeLote().isAfter(dto.dataValidade())) {
             log.warn("⚠️ Data de lote posterior à validade: {} > {}", dto.dataDeLote(), dto.dataValidade());
             throw new BusinessException("A data de lote não pode ser posterior à data de validade.");
        }
        
        // 🏷️ REGRA 3: Categoria vs Prazo Máximo (Lógica Inteligente!)
        if (dto.categoria().excedePrazoMaximo(dto.dataDeLote(), dto.dataValidade())) {
            log.warn("⚠️ Prazo excede máximo para categoria {}: {} dias", dto.categoria(), dto.dataDeLote());
            throw new BusinessException("O prazo entre lote e validade excede o máximo permitido para a categoria " + dto.categoria().name());
        }
        
        log.debug("✅ Todas as regras de negócio validadas com sucesso");
    }
    
    // Helper: Validação de bloqueio de propriedade (Registrador Fixo)
    private void validarBloqueioDePropriedade(Produto produtoExistente, Long novoUsuarioId) {
        if (novoUsuarioId != null && !produtoExistente.getUsuario().getId().equals(novoUsuarioId)) {
             throw new BusinessException("Não é permitido transferir a propriedade do produto por esta operação.");
        }
    }
    
    // Helper: Validação de bloqueio de lote/histórico (Imutabilidade de Data)
    private void validarBloqueioDeLote(Produto produtoExistente, ProdutoRequestDTO dto) {
        if (dto.dataDeLote() != null && !dto.dataDeLote().equals(produtoExistente.getDataDeLote())) {
             throw new BusinessException("A data de lote não pode ser alterada após o registro inicial.");
        }
        if (dto.dataValidade() != null && !dto.dataValidade().equals(produtoExistente.getDataValidade())) {
             throw new BusinessException("A data de validade não pode ser alterada após o registro inicial.");
        }
    }
    
    // ====================================================
    // MÉTODOS PÚBLICOS DE NEGÓCIO (CRUD E AÇÕES)
    // ====================================================

    // 🎆 1. CRIAR PRODUTO (POST) - SHOWCASE PRINCIPAL DO HACKATHON
    @Transactional // 🔒 Sobrescreve readOnly=true para permitir escrita
    public ProdutoResponseDTO criarProduto(
            @Valid @NotNull ProdutoRequestDTO dto) { // ✅ Validação automática do DTO
        
        log.debug("🎆 Criando produto: {}", dto.nome()); // 📝 Log para debug
        
        validarRegrasDeEstoque(dto); 
        
        Produto produto = mapper.toEntity(dto);
        Usuario registrador = findUsuarioById(dto.usuarioId());
        
        produto.atribuirRegistrador(registrador); 

        return mapper.toResponseDTO(produtoRepository.save(produto));
    }
    
    // 2. ATUALIZAR PRODUTO (PUT)
    @Transactional
    public ProdutoResponseDTO atualizarProduto(Long id, ProdutoRequestDTO dto) {
        Produto produtoExistente = findByIdOrThrow(id);
            
        validarBloqueioDePropriedade(produtoExistente, dto.usuarioId()); 
        validarBloqueioDeLote(produtoExistente, dto); 
        
        mapper.updateEntityFromDto(dto, produtoExistente);
        
        return mapper.toResponseDTO(produtoRepository.save(produtoExistente));
    }
    
    // 3. REGISTRAR VENDA/PEDIDO (Lógica de Estoque Blindada)
    @Transactional 
    public ProdutoResponseDTO registrarVenda(@NotNull @Positive Long produtoId, @NotNull @Positive Integer quantidadeVendida) {
        log.info("Registrando venda - Produto: {}, Quantidade: {}", produtoId, quantidadeVendida);
        
        Produto produto = findByIdOrThrow(produtoId);
        
        if (!produto.isDisponivel()) {
            throw new BusinessException("Este produto não está disponível para venda.");
        }
        
        // Blindagem de Estoque (try-catch para o erro do Model)
        try {
            produto.diminuirEstoque(quantidadeVendida); 
        } catch (IllegalArgumentException e) {
            throw new BusinessException(e.getMessage()); 
        }
        
        if (produto.getQuantidade() <= ESTOQUE_MINIMO) {
            System.out.println("ALERTA CRÍTICO: " + produto.getNome() + " atingiu nível crítico.");
        }
        
        return mapper.toResponseDTO(produtoRepository.save(produto));
    }

    // 4. CANCELAR PEDIDO E AJUSTAR ESTOQUE (Decisão de Negócio)
    @Transactional
    public ProdutoResponseDTO cancelarPedido(Long produtoId, Integer quantidadeDevolvida) {
        Produto produto = findByIdOrThrow(produtoId);
    
        if (produto.getQuantidade() <= ESTOQUE_CRITICO_CANCELAMENTO) {
            produto.aumentarEstoque(quantidadeDevolvida); 
            produto.ativar(); 
            System.out.println("LOG: Item devolvido PRIORITARIAMENTE ao estoque principal.");
        } else {
            System.out.println("LOG: Item devolvido para ESTOQUE SECUNDÁRIO.");
            // ⚠️ O save é crucial aqui para atualizar a auditoria (LastModifiedBy/Date), mesmo que o estoque não mude.
        }
        
        return mapper.toResponseDTO(produtoRepository.save(produto));
    }

    // 5. SOFT DELETE
    @Transactional
    public void deletarProduto(Long id) {
        Produto produto = findByIdOrThrow(id);
        produto.desativar(); 
        produtoRepository.save(produto); 
    }

    // 6. BUSCAR POR ID
    public ProdutoResponseDTO buscarPorId(Long id) {
        return mapper.toResponseDTO(findByIdOrThrow(id));
    }

    // 7. LISTAR TODOS DISPONÍVEIS
    public List<ProdutoResponseDTO> listarTodosDisponiveis() {
        return produtoRepository.findAll().stream()
            .filter(Produto::isDisponivel) 
            .map(mapper::toResponseDTO)
            .collect(Collectors.toList());
    }
    
    // 8. BUSCAR POR NOME PARCIAL - FUNCIONALIDADE DE PESQUISA
    /**
     * 🔍 HACKATHON DEMO: Mostre esta funcionalidade!
     * - Busca case-insensitive
     * - Filtra apenas produtos disponíveis
     * - Usa Stream API (Java moderno)
     */
    public List<ProdutoResponseDTO> buscarPorNomeParcial(String nome) {
        log.debug("🔍 Buscando produtos por nome: {}", nome);
        
        String nomeBusca = nome.toLowerCase(); // 🔤 Case-insensitive
        
        return produtoRepository.findAll().stream()
            .filter(Produto::isDisponivel)  // 🔍 Apenas disponíveis
            .filter(produto -> produto.getNome().toLowerCase().contains(nomeBusca)) // 🔍 Contém o texto
            .map(mapper::toResponseDTO) // 🔄 Entity → DTO
            .collect(Collectors.toList()); // 📋 Lista final
    }
}meParcial(String nome) {
        String nomeBusca = nome.toLowerCase(); 
        
        return produtoRepository.findAll().stream()
            .filter(Produto::isDisponivel) 
            .filter(produto -> produto.getNome().toLowerCase().contains(nomeBusca))
            .map(mapper::toResponseDTO)
            .collect(Collectors.toList());
    }
}