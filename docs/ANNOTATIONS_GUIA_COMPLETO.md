# 📚 GUIA COMPLETO DE ANNOTATIONS - HACKATHON

## 🎯 **ANNOTATIONS POR CATEGORIA**

### 🏗️ **SPRING FRAMEWORK**

#### **@Service**
```java
@Service
public class ProdutoService { }
```
- **O QUE FAZ**: Marca como componente de serviço
- **SPRING CRIA**: Uma instância (singleton)
- **ONDE USAR**: Classes de lógica de negócio
- **HACKATHON TIP**: "Camada de negócio da Clean Architecture"

#### **@RestController**
```java
@RestController
public class ProdutoController { }
```
- **O QUE FAZ**: @Controller + @ResponseBody
- **RESULTADO**: Métodos retornam JSON automaticamente
- **ONDE USAR**: Controllers de API REST
- **HACKATHON TIP**: "API REST que retorna JSON automaticamente"

#### **@RequestMapping**
```java
@RequestMapping("/api/produtos")
public class ProdutoController { }
```
- **O QUE FAZ**: Define URL base para toda a classe
- **HERANÇA**: Todos os métodos herdam essa URL
- **EXEMPLO**: `@GetMapping("/{id}")` vira `/api/produtos/{id}`

#### **@PostMapping, @GetMapping, @PutMapping, @DeleteMapping**
```java
@PostMapping          // POST /api/produtos
@GetMapping("/{id}")  // GET /api/produtos/123
@PutMapping("/{id}")  // PUT /api/produtos/123
@DeleteMapping("/{id}") // DELETE /api/produtos/123
```
- **O QUE FAZ**: Define método HTTP + path
- **VANTAGEM**: Mais específico que @RequestMapping

#### **@PathVariable**
```java
public ResponseEntity<ProdutoResponseDTO> buscarPorId(@PathVariable Long id)
```
- **O QUE FAZ**: Captura variável da URL
- **EXEMPLO**: `/api/produtos/123` → `id = 123L`
- **CONVERSÃO**: String → Long automática

#### **@RequestParam**
```java
public ResponseEntity<ProdutoResponseDTO> registrarVenda(
    @PathVariable Long id,
    @RequestParam Integer quantidade)
```
- **O QUE FAZ**: Captura query parameter
- **EXEMPLO**: `/api/produtos/1/venda?quantidade=10` → `quantidade = 10`

#### **@RequestBody**
```java
public ResponseEntity<ProdutoResponseDTO> criarProduto(@RequestBody @Valid ProdutoRequestDTO dto)
```
- **O QUE FAZ**: JSON do body → DTO automaticamente
- **FUNCIONA COM**: @Valid para validação

#### **@Transactional**
```java
@Transactional(readOnly = true)  // Classe: todas read-only
@Transactional                   // Método: permite escrita
```
- **readOnly = true**: Otimiza queries de leitura
- **Sem readOnly**: Permite insert/update/delete
- **HACKATHON TIP**: "Otimização de performance"

### 🔧 **LOMBOK**

#### **@RequiredArgsConstructor**
```java
@RequiredArgsConstructor
public class ProdutoService {
    private final ProdutoRepository repository; // Injeta automaticamente
}
```
- **O QUE FAZ**: Gera construtor com campos `final`
- **SUBSTITUI**: @Autowired
- **VANTAGEM**: Constructor injection (melhor prática)

#### **@Slf4j**
```java
@Slf4j
public class ProdutoService {
    public void metodo() {
        log.info("Mensagem");     // INFO
        log.debug("Debug");       // DEBUG
        log.error("Erro", ex);    // ERROR
    }
}
```
- **O QUE FAZ**: Cria `private static final Logger log`
- **USO**: log.info(), log.debug(), log.error()
- **HACKATHON TIP**: Mostre logs no console

#### **@Getter / @Setter**
```java
@Getter  // Gera todos os getters
@Setter  // Gera todos os setters
public class Produto { }
```
- **@Getter**: Gera getters para todos os campos
- **@Setter**: Gera setters para todos os campos
- **ESTRATÉGIA**: Use apenas @Getter, setters manuais

#### **@NoArgsConstructor / @AllArgsConstructor**
```java
@NoArgsConstructor   // Construtor vazio
@AllArgsConstructor  // Construtor com todos os campos
public class Produto { }
```
- **@NoArgsConstructor**: JPA precisa de construtor vazio
- **@AllArgsConstructor**: Útil para testes

#### **@ToString / @EqualsAndHashCode**
```java
@ToString(onlyExplicitlyIncluded = true)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Produto {
    @ToString.Include
    @EqualsAndHashCode.Include
    private Long id;
}
```
- **onlyExplicitlyIncluded**: Apenas campos marcados
- **@Include**: Marca campos para incluir
- **VANTAGEM**: Controle fino sobre toString/equals

#### **@FieldDefaults**
```java
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Produto {
    Long id;        // Fica private automaticamente
    String nome;    // Fica private automaticamente
}
```
- **O QUE FAZ**: Define visibilidade padrão dos campos
- **VANTAGEM**: Não precisa escrever `private` em cada campo

### 💾 **JPA/HIBERNATE**

#### **@Entity**
```java
@Entity
public class Produto { }
```
- **O QUE FAZ**: Marca como entidade JPA
- **RESULTADO**: Spring cria tabela automaticamente
- **NOME TABELA**: Por padrão usa nome da classe

#### **@Table**
```java
@Table(name = "tb_produto", indexes = {
    @Index(name = "idx_categoria", columnList = "categoria")
})
```
- **name**: Nome explícito da tabela
- **indexes**: Cria índices para performance
- **HACKATHON TIP**: "Otimização automática com índices"

#### **@Id / @GeneratedValue**
```java
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;
```
- **@Id**: Chave primária
- **IDENTITY**: Auto-increment do banco
- **SEQUENCE**: Usa sequence (PostgreSQL)
- **AUTO**: Spring escolhe automaticamente

#### **@Column**
```java
@Column(name = "nome_produto", nullable = false, length = 100, updatable = false)
private String nome;
```
- **name**: Nome da coluna no banco
- **nullable**: Permite NULL?
- **length**: Tamanho máximo
- **updatable**: Pode ser alterado?

#### **@Version**
```java
@Version
private Long version;
```
- **O QUE FAZ**: Controle de concorrência otimista
- **FUNCIONAMENTO**: JPA incrementa automaticamente
- **PROTEÇÃO**: Evita conflitos de edição simultânea

#### **@ManyToOne / @OneToMany**
```java
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "fk_usuario_id")
private Usuario usuario;
```
- **@ManyToOne**: Muitos produtos → Um usuário
- **LAZY**: Carrega apenas quando acessado
- **@JoinColumn**: Nome da foreign key

#### **@Enumerated**
```java
@Enumerated(EnumType.STRING)
private Categoria categoria;
```
- **STRING**: Salva nome do enum (recomendado)
- **ORDINAL**: Salva posição numérica (perigoso)

### 🔍 **AUDITORIA JPA**

#### **@EntityListeners**
```java
@EntityListeners(AuditingEntityListener.class)
public class Produto { }
```
- **O QUE FAZ**: Habilita auditoria automática
- **FUNCIONA COM**: @EnableJpaAuditing

#### **@CreatedDate / @LastModifiedDate**
```java
@CreatedDate
private LocalDateTime criadoEm;

@LastModifiedDate
private LocalDateTime atualizadoEm;
```
- **@CreatedDate**: Preenchido na criação
- **@LastModifiedDate**: Atualizado a cada save()
- **AUTOMÁTICO**: Não precisa setar manualmente

#### **@PrePersist / @PostPersist**
```java
@PrePersist
public void prePersist() {
    if (uii == null) uii = UUID.randomUUID();
}
```
- **@PrePersist**: Antes de salvar pela primeira vez
- **@PostPersist**: Depois de salvar
- **@PreUpdate**: Antes de atualizar
- **@PostUpdate**: Depois de atualizar

### ✅ **VALIDAÇÃO (Bean Validation)**

#### **@Valid**
```java
public ResponseEntity<ProdutoResponseDTO> criarProduto(@RequestBody @Valid ProdutoRequestDTO dto)
```
- **O QUE FAZ**: Aciona validações do DTO
- **FUNCIONA COM**: Annotations de validação no DTO
- **SE INVÁLIDO**: GlobalExceptionHandler trata

#### **@NotNull / @NotBlank**
```java
@NotNull(message = "Campo obrigatório")
private String campo;

@NotBlank(message = "Não pode ser vazio")
private String texto;
```
- **@NotNull**: Não pode ser null
- **@NotBlank**: Não pode ser null, vazio ou só espaços

#### **@Size / @Min / @Max**
```java
@Size(min = 3, max = 100, message = "Entre 3 e 100 caracteres")
private String nome;

@Min(value = 1, message = "Deve ser positivo")
private Integer quantidade;
```

#### **@Positive / @Email**
```java
@Positive(message = "Deve ser positivo")
private BigDecimal preco;

@Email(message = "Email inválido")
private String email;
```

#### **@Validated**
```java
@Validated
public class ProdutoService {
    public void metodo(@NotNull @Positive Long id) { }
}
```
- **O QUE FAZ**: Habilita validação de parâmetros
- **FUNCIONA COM**: @NotNull, @Positive nos parâmetros

### 📚 **DOCUMENTAÇÃO (OpenAPI/Swagger)**

#### **@Tag**
```java
@Tag(name = "Produtos", description = "API de gerenciamento de produtos")
public class ProdutoController { }
```
- **O QUE FAZ**: Agrupa endpoints no Swagger
- **RESULTADO**: Organização visual na documentação

#### **@Operation**
```java
@Operation(summary = "Criar produto", description = "Cria um novo produto no sistema")
@PostMapping
public ResponseEntity<ProdutoResponseDTO> criarProduto(...) { }
```
- **summary**: Título curto
- **description**: Descrição detalhada

### 🎯 **CONFIGURAÇÃO**

#### **@Configuration**
```java
@Configuration
public class JpaConfig { }
```
- **O QUE FAZ**: Marca como classe de configuração
- **SPRING PROCESSA**: Na inicialização

#### **@EnableJpaAuditing**
```java
@Configuration
@EnableJpaAuditing
public class JpaConfig { }
```
- **O QUE FAZ**: Ativa auditoria JPA
- **ESSENCIAL**: Para @CreatedDate funcionar

#### **@Order**
```java
@Order(Ordered.HIGHEST_PRECEDENCE)
public class GlobalExceptionHandler { }
```
- **O QUE FAZ**: Define ordem de execução
- **HIGHEST_PRECEDENCE**: Executa primeiro

## 🎪 **DEMONSTRAÇÃO NO HACKATHON**

### **ROTEIRO DE APRESENTAÇÃO**:

1. **Mostre Injeção Limpa**:
   - "Sem @Autowired, usamos @RequiredArgsConstructor"
   - "Constructor injection é a melhor prática"

2. **Destaque Validações**:
   - "Validação automática com @Valid"
   - "Múltiplas camadas: DTO, parâmetros, negócio"

3. **Demonstre Auditoria**:
   - "Campos preenchidos automaticamente"
   - "Controle de concorrência com @Version"

4. **Performance**:
   - "Transações read-only por padrão"
   - "Lazy loading nos relacionamentos"
   - "Índices automáticos para consultas"

### **FRASES DE IMPACTO**:
- "Annotations reduzem boilerplate em 80%"
- "Validação declarativa e automática"
- "Auditoria completa sem código manual"
- "Performance otimizada com annotations"