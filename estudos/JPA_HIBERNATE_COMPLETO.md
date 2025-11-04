# 🗄️ JPA & HIBERNATE - GUIA COMPLETO PARA HACKATHON

## 📚 ÍNDICE
1. [JPA vs Hibernate](#jpa-vs-hibernate)
2. [Annotations de Mapeamento](#annotations-de-mapeamento)
3. [Relacionamentos](#relacionamentos)
4. [Queries Avançadas](#queries-avançadas)
5. [Performance e Otimização](#performance-e-otimização)
6. [Auditoria](#auditoria)
7. [Dicas Avançadas](#dicas-avançadas)

---

## 🔍 JPA VS HIBERNATE

### **O que é cada um?**
```java
// JPA = Especificação (Interface)
// Hibernate = Implementação (Classe concreta)

// É como:
List<String> lista = new ArrayList<>();
//   ↑                    ↑
//  JPA              Hibernate
```

### **Configuração no Spring Boot**
```properties
# application.properties

# JPA/Hibernate
spring.jpa.hibernate.ddl-auto=create-drop  # create, update, validate, none
spring.jpa.show-sql=true                   # Mostra SQL no console
spring.jpa.properties.hibernate.format_sql=true  # SQL formatado
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect

# Logging SQL
logging.level.org.hibernate.SQL=DEBUG
logging.level.org.hibernate.type.descriptor.sql.BasicBinder=TRACE
```

---

## 📝 ANNOTATIONS DE MAPEAMENTO

### **Entity Básica**
```java
@Entity // Marca como entidade JPA
@Table(name = "tb_produto") // Nome da tabela (opcional)
@EntityListeners(AuditingEntityListener.class) // Para auditoria
public class Produto {
    
    @Id // Chave primária
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto-increment
    @Column(name = "id_produto") // Nome da coluna
    private Long id;
    
    @Column(
        name = "nome_produto",    // Nome da coluna
        nullable = false,         // NOT NULL
        unique = true,           // UNIQUE
        length = 100,            // VARCHAR(100)
        updatable = true,        // Pode ser atualizado
        insertable = true        // Pode ser inserido
    )
    private String nome;
    
    @Column(precision = 10, scale = 2) // DECIMAL(10,2)
    private BigDecimal preco;
    
    @Enumerated(EnumType.STRING) // Salva como string no DB
    private Categoria categoria;
    
    @Temporal(TemporalType.DATE) // Apenas data (sem hora)
    private Date dataValidade;
    
    @Lob // Large Object (TEXT/BLOB)
    private String descricaoCompleta;
    
    @Transient // Não persiste no banco
    private String campoCalculado;
}
```

### **Estratégias de Geração de ID**
```java
// 1. IDENTITY (Auto-increment do banco)
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;

// 2. SEQUENCE (Sequência do banco)
@Id
@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "produto_seq")
@SequenceGenerator(name = "produto_seq", sequenceName = "produto_sequence")
private Long id;

// 3. TABLE (Tabela de controle)
@Id
@GeneratedValue(strategy = GenerationType.TABLE, generator = "produto_gen")
@TableGenerator(name = "produto_gen", table = "id_generator")
private Long id;

// 4. UUID (Melhor para sistemas distribuídos)
@Id
@GeneratedValue(strategy = GenerationType.UUID)
private UUID id;
```

### **Campos de Auditoria**
```java
@Entity
@EntityListeners(AuditingEntityListener.class)
public class Produto {
    
    @CreatedDate
    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;
    
    @LastModifiedDate
    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm;
    
    @CreatedBy
    @Column(name = "criado_por", updatable = false)
    private String criadoPor;
    
    @LastModifiedBy
    @Column(name = "atualizado_por")
    private String atualizadoPor;
    
    @Version // Controle de concorrência otimista
    private Long version;
}
```

---

## 🔗 RELACIONAMENTOS

### **@OneToMany (Um para Muitos)**
```java
// Produto tem muitas vendas
@Entity
public class Produto {
    @Id
    private Long id;
    
    @OneToMany(
        mappedBy = "produto",        // Campo na classe filha
        cascade = CascadeType.ALL,   // Operações em cascata
        fetch = FetchType.LAZY,      // Carregamento lazy
        orphanRemoval = true         // Remove órfãos
    )
    private List<Venda> vendas = new ArrayList<>();
    
    // Métodos helper
    public void adicionarVenda(Venda venda) {
        vendas.add(venda);
        venda.setProduto(this);
    }
    
    public void removerVenda(Venda venda) {
        vendas.remove(venda);
        venda.setProduto(null);
    }
}

@Entity
public class Venda {
    @Id
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "produto_id") // FK
    private Produto produto;
}
```

### **@ManyToMany (Muitos para Muitos)**
```java
// Produto tem muitas categorias, Categoria tem muitos produtos
@Entity
public class Produto {
    @Id
    private Long id;
    
    @ManyToMany
    @JoinTable(
        name = "produto_categoria",           // Tabela de junção
        joinColumns = @JoinColumn(name = "produto_id"),
        inverseJoinColumns = @JoinColumn(name = "categoria_id")
    )
    private Set<Categoria> categorias = new HashSet<>();
}

@Entity
public class Categoria {
    @Id
    private Long id;
    
    @ManyToMany(mappedBy = "categorias")
    private Set<Produto> produtos = new HashSet<>();
}
```

### **@OneToOne (Um para Um)**
```java
// Produto tem um detalhe
@Entity
public class Produto {
    @Id
    private Long id;
    
    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "detalhe_id")
    private ProdutoDetalhe detalhe;
}

@Entity
public class ProdutoDetalhe {
    @Id
    private Long id;
    
    @OneToOne(mappedBy = "detalhe")
    private Produto produto;
}
```

### **Cascade Types**
```java
@OneToMany(cascade = {
    CascadeType.PERSIST,  // Salva filhos quando salva pai
    CascadeType.MERGE,    // Atualiza filhos quando atualiza pai
    CascadeType.REMOVE,   // Remove filhos quando remove pai
    CascadeType.REFRESH,  // Recarrega filhos quando recarrega pai
    CascadeType.DETACH,   // Desanexa filhos quando desanexa pai
    CascadeType.ALL       // Todos os tipos acima
})
private List<Venda> vendas;
```

### **Fetch Types**
```java
// LAZY (Padrão para coleções) - Carrega sob demanda
@OneToMany(fetch = FetchType.LAZY)
private List<Venda> vendas; // Só carrega quando acessar vendas

// EAGER (Padrão para single) - Carrega imediatamente
@ManyToOne(fetch = FetchType.EAGER)
private Categoria categoria; // Sempre carrega categoria junto
```

---

## 🔍 QUERIES AVANÇADAS

### **Query Methods**
```java
@Repository
public interface ProdutoRepository extends JpaRepository<Produto, Long> {
    
    // Palavras-chave básicas
    List<Produto> findByNome(String nome);
    List<Produto> findByNomeAndCategoria(String nome, Categoria categoria);
    List<Produto> findByNomeOrDescricao(String nome, String descricao);
    
    // Comparações
    List<Produto> findByPrecoGreaterThan(BigDecimal preco);
    List<Produto> findByPrecoLessThanEqual(BigDecimal preco);
    List<Produto> findByPrecoBetween(BigDecimal min, BigDecimal max);
    
    // Strings
    List<Produto> findByNomeContaining(String nome);        // LIKE %nome%
    List<Produto> findByNomeStartingWith(String nome);      // LIKE nome%
    List<Produto> findByNomeEndingWith(String nome);        // LIKE %nome
    List<Produto> findByNomeIgnoreCase(String nome);        // Case insensitive
    
    // Datas
    List<Produto> findByDataValidadeAfter(LocalDate data);
    List<Produto> findByDataValidadeBefore(LocalDate data);
    List<Produto> findByDataValidadeBetween(LocalDate inicio, LocalDate fim);
    
    // Coleções
    List<Produto> findByCategoriasContaining(Categoria categoria);
    List<Produto> findByCategoriasIsEmpty();
    List<Produto> findByCategoriasIsNotEmpty();
    
    // Null checks
    List<Produto> findByDescricaoIsNull();
    List<Produto> findByDescricaoIsNotNull();
    
    // Ordenação
    List<Produto> findByDisponivelTrueOrderByNomeAsc();
    List<Produto> findByCategoriaOrderByPrecoDescNomeAsc(Categoria categoria);
    
    // Limitação
    List<Produto> findTop10ByDisponivelTrueOrderByDataCriacaoDesc();
    Produto findFirstByNomeOrderByIdDesc(String nome);
    
    // Existência e contagem
    boolean existsByNome(String nome);
    long countByCategoria(Categoria categoria);
    
    // Deleção
    void deleteByNome(String nome);
    long deleteByDisponivelFalse();
}
```

### **JPQL (Java Persistence Query Language)**
```java
@Repository
public interface ProdutoRepository extends JpaRepository<Produto, Long> {
    
    // JPQL básico
    @Query("SELECT p FROM Produto p WHERE p.nome = :nome")
    List<Produto> buscarPorNome(@Param("nome") String nome);
    
    // JOIN
    @Query("SELECT p FROM Produto p JOIN p.categorias c WHERE c.nome = :categoria")
    List<Produto> buscarPorCategoria(@Param("categoria") String categoria);
    
    // LEFT JOIN
    @Query("SELECT p FROM Produto p LEFT JOIN p.vendas v WHERE v.id IS NULL")
    List<Produto> buscarProdutosSemVendas();
    
    // Agregações
    @Query("SELECT COUNT(p) FROM Produto p WHERE p.disponivel = true")
    long contarProdutosDisponiveis();
    
    @Query("SELECT AVG(p.preco) FROM Produto p WHERE p.categoria = :categoria")
    BigDecimal precoMedioPorCategoria(@Param("categoria") Categoria categoria);
    
    // GROUP BY
    @Query("SELECT p.categoria, COUNT(p) FROM Produto p GROUP BY p.categoria")
    List<Object[]> contarPorCategoria();
    
    // HAVING
    @Query("SELECT p.categoria FROM Produto p GROUP BY p.categoria HAVING COUNT(p) > :minimo")
    List<Categoria> categoriasComMaisDe(@Param("minimo") long minimo);
    
    // Subquery
    @Query("SELECT p FROM Produto p WHERE p.preco > (SELECT AVG(p2.preco) FROM Produto p2)")
    List<Produto> produtosAcimaDoPrecoMedio();
    
    // CASE WHEN
    @Query("SELECT p.nome, " +
           "CASE WHEN p.quantidade > 100 THEN 'Alto' " +
           "     WHEN p.quantidade > 50 THEN 'Médio' " +
           "     ELSE 'Baixo' END " +
           "FROM Produto p")
    List<Object[]> produtosComNivelEstoque();
}
```

### **Native SQL**
```java
@Repository
public interface ProdutoRepository extends JpaRepository<Produto, Long> {
    
    // SQL nativo simples
    @Query(value = "SELECT * FROM tb_produto WHERE preco BETWEEN ?1 AND ?2", 
           nativeQuery = true)
    List<Produto> buscarPorFaixaPreco(BigDecimal min, BigDecimal max);
    
    // SQL com parâmetros nomeados
    @Query(value = "SELECT * FROM tb_produto p " +
                   "WHERE p.nome ILIKE %:nome% " +
                   "ORDER BY p.preco DESC", 
           nativeQuery = true)
    List<Produto> buscarPorNomeSimilar(@Param("nome") String nome);
    
    // SQL complexo com JOINs
    @Query(value = "SELECT p.*, COUNT(v.id) as total_vendas " +
                   "FROM tb_produto p " +
                   "LEFT JOIN tb_venda v ON p.id = v.produto_id " +
                   "GROUP BY p.id " +
                   "HAVING COUNT(v.id) > :minVendas " +
                   "ORDER BY total_vendas DESC", 
           nativeQuery = true)
    List<Object[]> produtosMaisVendidos(@Param("minVendas") int minVendas);
    
    // Procedure
    @Query(value = "CALL calcular_estoque_critico(:categoria)", nativeQuery = true)
    List<Object[]> calcularEstoqueCritico(@Param("categoria") String categoria);
}
```

### **Specifications (Criteria API)**
```java
// Specification para queries dinâmicas
public class ProdutoSpecifications {
    
    public static Specification<Produto> nomeContains(String nome) {
        return (root, query, criteriaBuilder) -> 
            nome == null ? null : criteriaBuilder.like(
                criteriaBuilder.lower(root.get("nome")), 
                "%" + nome.toLowerCase() + "%"
            );
    }
    
    public static Specification<Produto> precoEntre(BigDecimal min, BigDecimal max) {
        return (root, query, criteriaBuilder) -> {
            if (min == null && max == null) return null;
            if (min == null) return criteriaBuilder.lessThanOrEqualTo(root.get("preco"), max);
            if (max == null) return criteriaBuilder.greaterThanOrEqualTo(root.get("preco"), min);
            return criteriaBuilder.between(root.get("preco"), min, max);
        };
    }
    
    public static Specification<Produto> categoria(Categoria categoria) {
        return (root, query, criteriaBuilder) -> 
            categoria == null ? null : criteriaBuilder.equal(root.get("categoria"), categoria);
    }
}

// Repository
public interface ProdutoRepository extends JpaRepository<Produto, Long>, JpaSpecificationExecutor<Produto> {
}

// Service
@Service
public class ProdutoService {
    
    public Page<Produto> buscarComFiltros(String nome, BigDecimal precoMin, BigDecimal precoMax, 
                                         Categoria categoria, Pageable pageable) {
        
        Specification<Produto> spec = Specification.where(null);
        
        if (nome != null) {
            spec = spec.and(ProdutoSpecifications.nomeContains(nome));
        }
        
        if (precoMin != null || precoMax != null) {
            spec = spec.and(ProdutoSpecifications.precoEntre(precoMin, precoMax));
        }
        
        if (categoria != null) {
            spec = spec.and(ProdutoSpecifications.categoria(categoria));
        }
        
        return repository.findAll(spec, pageable);
    }
}
```

---

## ⚡ PERFORMANCE E OTIMIZAÇÃO

### **N+1 Problem**
```java
// ❌ Problema N+1
@GetMapping("/produtos")
public List<ProdutoDTO> listar() {
    List<Produto> produtos = repository.findAll(); // 1 query
    
    return produtos.stream()
        .map(p -> new ProdutoDTO(
            p.getId(),
            p.getNome(),
            p.getCategoria().getNome() // N queries (uma para cada categoria)
        ))
        .toList();
}

// ✅ Solução 1: JOIN FETCH
@Query("SELECT p FROM Produto p JOIN FETCH p.categoria")
List<Produto> findAllWithCategoria();

// ✅ Solução 2: @EntityGraph
@EntityGraph(attributePaths = {"categoria", "vendas"})
List<Produto> findAll();

// ✅ Solução 3: Projection
@Query("SELECT new com.example.ProdutoDTO(p.id, p.nome, c.nome) " +
       "FROM Produto p JOIN p.categoria c")
List<ProdutoDTO> findAllProjected();
```

### **Batch Operations**
```java
@Repository
public interface ProdutoRepository extends JpaRepository<Produto, Long> {
    
    // Batch update
    @Modifying
    @Query("UPDATE Produto p SET p.disponivel = false WHERE p.quantidade = 0")
    int desativarProdutosSemEstoque();
    
    // Batch delete
    @Modifying
    @Query("DELETE FROM Produto p WHERE p.disponivel = false AND p.atualizadoEm < :data")
    int removerProdutosAntigos(@Param("data") LocalDateTime data);
}

@Service
@Transactional
public class ProdutoService {
    
    public void atualizarEmLote(List<Produto> produtos) {
        int batchSize = 50;
        
        for (int i = 0; i < produtos.size(); i++) {
            repository.save(produtos.get(i));
            
            if (i % batchSize == 0) {
                entityManager.flush();  // Força execução
                entityManager.clear();  // Limpa cache
            }
        }
    }
}
```

### **Cache de Segundo Nível**
```java
@Entity
@Cacheable
@org.hibernate.annotations.Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
public class Produto {
    // Entidade será cacheada
}

// application.properties
spring.jpa.properties.hibernate.cache.use_second_level_cache=true
spring.jpa.properties.hibernate.cache.region.factory_class=org.hibernate.cache.ehcache.EhCacheRegionFactory
```

### **Lazy Loading Otimizado**
```java
@Entity
public class Produto {
    
    // Lazy por padrão (coleções)
    @OneToMany(fetch = FetchType.LAZY)
    private List<Venda> vendas;
    
    // Eager quando necessário
    @ManyToOne(fetch = FetchType.EAGER)
    private Categoria categoria;
    
    // Lazy com @LazyToOne
    @OneToOne(fetch = FetchType.LAZY)
    @LazyToOne(LazyToOneOption.NO_PROXY)
    private ProdutoDetalhe detalhe;
}
```

---

## 📊 AUDITORIA

### **Configuração Completa**
```java
// 1. Habilitar auditoria
@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class JpaConfig {
    
    @Bean
    public AuditorAware<String> auditorProvider() {
        return new AuditorAwareImpl();
    }
}

// 2. Implementar AuditorAware
@Component
public class AuditorAwareImpl implements AuditorAware<String> {
    
    @Override
    public Optional<String> getCurrentAuditor() {
        // Pegar usuário do contexto de segurança
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null || !authentication.isAuthenticated()) {
            return Optional.of("system");
        }
        
        return Optional.of(authentication.getName());
    }
}

// 3. Entity auditável
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class AuditableEntity {
    
    @CreatedDate
    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;
    
    @LastModifiedDate
    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm;
    
    @CreatedBy
    @Column(name = "criado_por", updatable = false)
    private String criadoPor;
    
    @LastModifiedBy
    @Column(name = "atualizado_por")
    private String atualizadoPor;
    
    @Version
    private Long version;
}

// 4. Usar na entidade
@Entity
public class Produto extends AuditableEntity {
    // Campos específicos do produto
}
```

### **Auditoria Customizada com Envers**
```java
// 1. Dependência
// implementation 'org.springframework.data:spring-data-envers'

// 2. Entity auditável
@Entity
@Audited // Hibernate Envers
public class Produto {
    
    @Id
    private Long id;
    
    private String nome;
    
    @NotAudited // Campo não auditado
    private String observacoes;
}

// 3. Repository com histórico
public interface ProdutoRepository extends JpaRepository<Produto, Long>, RevisionRepository<Produto, Long, Integer> {
}

// 4. Usar no service
@Service
public class ProdutoService {
    
    public List<Revision<Integer, Produto>> buscarHistorico(Long produtoId) {
        return repository.findRevisions(produtoId).getContent();
    }
    
    public Produto buscarVersaoAnterior(Long produtoId, Integer revisao) {
        return repository.findRevision(produtoId, revisao)
            .map(Revision::getEntity)
            .orElse(null);
    }
}
```

---

## 💡 DICAS AVANÇADAS

### **1. Custom Repository**
```java
// Interface customizada
public interface ProdutoRepositoryCustom {
    List<Produto> buscarComFiltrosComplexos(ProdutoFiltro filtro);
}

// Implementação
@Repository
public class ProdutoRepositoryImpl implements ProdutoRepositoryCustom {
    
    @PersistenceContext
    private EntityManager entityManager;
    
    @Override
    public List<Produto> buscarComFiltrosComplexos(ProdutoFiltro filtro) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Produto> query = cb.createQuery(Produto.class);
        Root<Produto> root = query.from(Produto.class);
        
        List<Predicate> predicates = new ArrayList<>();
        
        if (filtro.getNome() != null) {
            predicates.add(cb.like(cb.lower(root.get("nome")), 
                "%" + filtro.getNome().toLowerCase() + "%"));
        }
        
        if (filtro.getPrecoMin() != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("preco"), filtro.getPrecoMin()));
        }
        
        query.where(predicates.toArray(new Predicate[0]));
        
        return entityManager.createQuery(query).getResultList();
    }
}

// Repository principal estende a customizada
public interface ProdutoRepository extends JpaRepository<Produto, Long>, ProdutoRepositoryCustom {
}
```

### **2. Soft Delete**
```java
@Entity
@SQLDelete(sql = "UPDATE tb_produto SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
public class Produto {
    
    @Id
    private Long id;
    
    private String nome;
    
    @Column(name = "deleted")
    private Boolean deleted = false;
    
    public void delete() {
        this.deleted = true;
    }
}
```

### **3. Converters**
```java
// Converter customizado
@Converter(autoApply = true)
public class CategoriaConverter implements AttributeConverter<Categoria, String> {
    
    @Override
    public String convertToDatabaseColumn(Categoria categoria) {
        return categoria == null ? null : categoria.getCodigo();
    }
    
    @Override
    public Categoria convertToEntityAttribute(String codigo) {
        return codigo == null ? null : Categoria.fromCodigo(codigo);
    }
}

// Usar na entidade
@Entity
public class Produto {
    
    @Convert(converter = CategoriaConverter.class)
    private Categoria categoria;
}
```

### **4. Listeners de Entidade**
```java
@Entity
@EntityListeners(ProdutoListener.class)
public class Produto {
    // Campos da entidade
}

@Component
public class ProdutoListener {
    
    @PrePersist
    public void prePersist(Produto produto) {
        produto.setDataCriacao(LocalDateTime.now());
        produto.setStatus(StatusProduto.ATIVO);
    }
    
    @PreUpdate
    public void preUpdate(Produto produto) {
        produto.setDataAtualizacao(LocalDateTime.now());
    }
    
    @PostLoad
    public void postLoad(Produto produto) {
        // Lógica após carregar do banco
    }
}
```

---

## 🎯 RESUMO PARA HACKATHON

### **Pontos-chave para impressionar:**

1. **Mapeamento correto**: Annotations JPA bem utilizadas
2. **Relacionamentos**: @OneToMany, @ManyToOne com fetch adequado
3. **Queries otimizadas**: Evitar N+1, usar JOIN FETCH
4. **Auditoria**: @CreatedDate, @LastModifiedDate, @Version
5. **Performance**: Paginação, Specifications, batch operations
6. **Flexibilidade**: Query methods + JPQL + Native SQL

### **Frases de impacto:**
- "Mapeamento JPA otimizado com controle de fetch para evitar N+1"
- "Auditoria automática com Spring Data JPA Auditing"
- "Queries dinâmicas com Specifications para flexibilidade"
- "Controle de concorrência otimista com @Version"
- "Soft delete implementado com @SQLDelete e @Where"