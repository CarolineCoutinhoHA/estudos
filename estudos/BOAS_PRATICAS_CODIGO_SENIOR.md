# 💎 BOAS PRÁTICAS DE CÓDIGO SÊNIOR - SPRING BOOT

## 🌳 ÁRVORE DE PASTAS DO PROJETO

```
estudos/
├── .gradle/                          # Gradle cache e metadados
├── docs/                             # Documentação detalhada
│   ├── ANNOTATIONS_GUIA_COMPLETO.md
│   ├── ARQUITETURA_EXPLICACAO_COMPLETA.md
│   ├── CONTROLLER_EXPLICACAO_COMPLETA.md
│   ├── ENTITY_EXPLICACAO_COMPLETA.md
│   ├── SERVICE_EXPLICACAO_COMPLETA.md
│   └── TESTES_EXPLICACAO_COMPLETA.md
├── estudos/                          # Guias de estudo e boas práticas
│   ├── ARQUITETURA_ORGANIZACAO_SENIOR.md
│   ├── BOAS_PRATICAS_CODIGO_SENIOR.md
│   ├── HACKATHON_DEMO_GUIDE.md
│   ├── JPA_HIBERNATE_COMPLETO.md
│   ├── REST_API_BEST_PRACTICES.md
│   └── SPRING_FRAMEWORK_COMPLETO.md
├── gradle/wrapper/                   # Gradle wrapper
├── src/
│   ├── main/
│   │   ├── java/com/example/demo/
│   │   │   ├── config/               # Configurações (Security, Swagger, JPA)
│   │   │   │   ├── JpaConfig.java
│   │   │   │   ├── SecurityConfig.java
│   │   │   │   ├── SwaggerConfig.java
│   │   │   │   └── WebConfig.java
│   │   │   ├── controller/           # REST Controllers
│   │   │   │   ├── AuthController.java
│   │   │   │   ├── ProdutoController.java
│   │   │   │   └── UsuarioController.java
│   │   │   ├── dto/                  # Data Transfer Objects
│   │   │   │   ├── LoginRequestDTO.java
│   │   │   │   ├── LoginResponseDTO.java
│   │   │   │   ├── ProdutoRequestDTO.java
│   │   │   │   ├── ProdutoResponseDTO.java
│   │   │   │   ├── UsuarioRequestDTO.java
│   │   │   │   └── UsuarioResponseDTO.java
│   │   │   ├── enums/                # Enumerações
│   │   │   │   ├── Categoria.java
│   │   │   │   └── Role.java
│   │   │   ├── exception/            # Tratamento de exceções
│   │   │   │   ├── ApplicationException.java
│   │   │   │   ├── BusinessException.java
│   │   │   │   ├── ErrorResponse.java
│   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   └── ResourceNotFoundException.java
│   │   │   ├── mapper/               # Mapeamento Entity-DTO
│   │   │   │   ├── ProdutoMapper.java
│   │   │   │   └── UsuarioMapper.java
│   │   │   ├── model/                # Entidades JPA
│   │   │   │   ├── Categoria.java
│   │   │   │   ├── Produto.java
│   │   │   │   ├── Role.java
│   │   │   │   └── Usuario.java
│   │   │   ├── repository/           # Acesso a dados
│   │   │   │   ├── ProdutoRepository.java
│   │   │   │   └── UsuarioRepository.java
│   │   │   ├── service/              # Lógica de negócio
│   │   │   │   ├── JwtService.java
│   │   │   │   ├── ProdutoService.java
│   │   │   │   └── UsuarioService.java
│   │   │   └── DemoApplication.java  # Classe principal
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/example/demo/
│           └── service/
│               └── ProdutoServiceTest.java
├── build.gradle                      # Configuração do build
├── gradlew / gradlew.bat            # Scripts do Gradle
├── README.md                        # Documentação principal
└── settings.gradle                  # Configurações do projeto
```

## 📚 ÍNDICE
1. [Princípios Fundamentais](#princípios-fundamentais)
2. [Estrutura de Classes](#estrutura-de-classes)
3. [Nomenclatura Profissional](#nomenclatura-profissional)
4. [Tratamento de Erros](#tratamento-de-erros)
5. [Performance e Otimização](#performance-e-otimização)
6. [Segurança](#segurança)
7. [Testes](#testes)
8. [Documentação](#documentação)

---

## 🎯 PRINCÍPIOS FUNDAMENTAIS

### **SOLID Principles Aplicados**

#### **S - Single Responsibility**
```java
// ✅ CORRETO: Uma responsabilidade por classe
@Service
public class ProdutoService {
    // Apenas lógica de negócio de produtos
}

@Component
public class EmailService {
    // Apenas envio de emails
}

// ❌ ERRADO: Múltiplas responsabilidades
@Service
public class ProdutoService {
    // Lógica de produtos + envio de email + logging + validação
}
```

#### **O - Open/Closed**
```java
// ✅ CORRETO: Aberto para extensão
public interface NotificationService {
    void enviar(String mensagem);
}

@Service
public class EmailNotificationService implements NotificationService {
    public void enviar(String mensagem) { /* implementação */ }
}

@Service
public class SmsNotificationService implements NotificationService {
    public void enviar(String mensagem) { /* implementação */ }
}
```

#### **L - Liskov Substitution**
```java
// ✅ CORRETO: Subclasses podem substituir superclasses
public abstract class Produto {
    public abstract BigDecimal calcularPreco();
}

public class ProdutoFisico extends Produto {
    public BigDecimal calcularPreco() {
        return preco.add(calcularFrete());
    }
}

public class ProdutoDigital extends Produto {
    public BigDecimal calcularPreco() {
        return preco; // Sem frete
    }
}
```

---

## 🏗️ ESTRUTURA DE CLASSES

### **Ordem dos Elementos**
```java
@Service
@RequiredArgsConstructor
@Slf4j
public class ProdutoService {
    
    // 1. CONSTANTES (static final)
    private static final int VALIDADE_MINIMA_DIAS = 30;
    private static final String MENSAGEM_ESTOQUE_INSUFICIENTE = "Estoque insuficiente";
    
    // 2. CAMPOS DE INSTÂNCIA (final para injeção)
    private final ProdutoRepository repository;
    private final UsuarioRepository usuarioRepository;
    private final ProdutoMapper mapper;
    
    // 3. CONSTRUTORES (se necessário - Lombok gera)
    // @RequiredArgsConstructor gera automaticamente
    
    // 4. MÉTODOS PÚBLICOS (API da classe)
    public ProdutoResponseDTO criarProduto(ProdutoRequestDTO dto) {
        // Implementação
    }
    
    public ProdutoResponseDTO buscarPorId(Long id) {
        // Implementação
    }
    
    // 5. MÉTODOS PRIVADOS (helpers)
    private void validarRegrasDeNegocio(ProdutoRequestDTO dto) {
        // Implementação
    }
    
    private Produto findByIdOrThrow(Long id) {
        // Implementação
    }
}
```

### **Annotations Organizadas**
```java
// ✅ CORRETO: Ordem lógica das annotations
@Entity
@Table(name = "tb_produto", indexes = {
    @Index(name = "idx_produto_categoria", columnList = "categoria")
})
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(onlyExplicitlyIncluded = true)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@EntityListeners(AuditingEntityListener.class)
public class Produto {
    // Implementação
}
```

---

## 📝 NOMENCLATURA PROFISSIONAL

### **Classes e Interfaces**
```java
// ✅ CORRETO: PascalCase + sufixo descritivo
ProdutoController.java
ProdutoService.java
ProdutoRepository.java
ProdutoRequestDTO.java
ProdutoResponseDTO.java
BusinessException.java
GlobalExceptionHandler.java

// ❌ ERRADO: Inconsistente
produtoController.java
ProdutoServ.java
ProdutoRepo.java
ProdutoDTO.java
```

### **Métodos**
```java
// ✅ CORRETO: camelCase + verbo + substantivo
public ProdutoResponseDTO criarProduto(ProdutoRequestDTO dto)
public void deletarProduto(Long id)
public List<ProdutoResponseDTO> listarTodosDisponiveis()
public boolean existeProdutoComNome(String nome)

// ❌ ERRADO: Sem padrão
public ProdutoResponseDTO CreateProduct(ProdutoRequestDTO dto)
public void delete_produto(Long id)
public List<ProdutoResponseDTO> getAll()
```

### **Variáveis**
```java
// ✅ CORRETO: camelCase + descritivo
private final ProdutoRepository produtoRepository;
private static final int VALIDADE_MINIMA_DIAS = 30;
LocalDateTime dataVencimento = LocalDate.now().plusDays(30);
List<ProdutoResponseDTO> produtosDisponiveis = new ArrayList<>();

// ❌ ERRADO: Abreviado ou confuso
private final ProdutoRepository repo;
private static final int MIN_DAYS = 30;
LocalDateTime dt = LocalDate.now().plusDays(30);
List<ProdutoResponseDTO> list = new ArrayList<>();
```

---

## 🛡️ TRATAMENTO DE ERROS

### **Hierarquia de Exceções**
```java
// Exceção base da aplicação
public abstract class ApplicationException extends RuntimeException {
    protected ApplicationException(String message) {
        super(message);
    }
}

// Exceções específicas
public class BusinessException extends ApplicationException {
    public BusinessException(String message) {
        super(message);
    }
}

public class ResourceNotFoundException extends ApplicationException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
```

### **Exception Handler Profissional**
```java
@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(
        ResourceNotFoundException ex, 
        HttpServletRequest request) {
        
        log.warn("Resource not found: {} - Path: {}", ex.getMessage(), request.getRequestURI());
        
        ErrorResponse error = ErrorResponse.builder()
            .timestamp(LocalDateTime.now())
            .status(HttpStatus.NOT_FOUND.value())
            .error("Resource Not Found")
            .message(ex.getMessage())
            .path(request.getRequestURI())
            .build();
            
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }
}
```

### **Validações Robustas**
```java
@Service
public class ProdutoService {
    
    public ProdutoResponseDTO criarProduto(@Valid ProdutoRequestDTO dto) {
        // 1. Validação de entrada (Bean Validation)
        // @Valid já validou o DTO
        
        // 2. Validações de negócio
        validarRegrasDeNegocio(dto);
        
        // 3. Validações de integridade
        if (existeProdutoComNome(dto.nome())) {
            throw new BusinessException("Já existe um produto com este nome");
        }
        
        // Continua processamento...
    }
    
    private void validarRegrasDeNegocio(ProdutoRequestDTO dto) {
        if (dto.dataValidade().isBefore(LocalDate.now().plusDays(VALIDADE_MINIMA_DIAS))) {
            throw new BusinessException(
                "Produto deve ter pelo menos " + VALIDADE_MINIMA_DIAS + " dias de validade"
            );
        }
    }
}
```

---

## ⚡ PERFORMANCE E OTIMIZAÇÃO

### **Transações Otimizadas**
```java
@Service
@Transactional(readOnly = true) // Read-only por padrão
public class ProdutoService {
    
    // Método de leitura (usa configuração da classe)
    public List<ProdutoResponseDTO> listarTodos() {
        return repository.findAll().stream()
            .map(mapper::toResponseDTO)
            .toList();
    }
    
    @Transactional // Sobrescreve para escrita
    public ProdutoResponseDTO criarProduto(ProdutoRequestDTO dto) {
        // Operação de escrita
    }
}
```

### **Lazy Loading Inteligente**
```java
@Entity
public class Produto {
    
    // Relacionamento lazy por padrão
    @OneToMany(mappedBy = "produto", fetch = FetchType.LAZY)
    private List<Venda> vendas;
    
    // Eager apenas quando necessário
    @ManyToOne(fetch = FetchType.EAGER)
    private Categoria categoria;
}

// Query com JOIN FETCH para evitar N+1
@Query("SELECT p FROM Produto p JOIN FETCH p.categoria WHERE p.disponivel = true")
List<Produto> findAllDisponiveis();
```

### **Stream API Eficiente**
```java
// ✅ CORRETO: Stream otimizado
public List<ProdutoResponseDTO> buscarProdutosCaros(BigDecimal precoMinimo) {
    return repository.findAll().stream()
        .filter(produto -> produto.getPreco().compareTo(precoMinimo) >= 0)
        .filter(Produto::isDisponivel)
        .sorted(Comparator.comparing(Produto::getPreco).reversed())
        .limit(10)
        .map(mapper::toResponseDTO)
        .toList();
}

// ❌ EVITAR: Múltiplas iterações
public List<ProdutoResponseDTO> buscarProdutosCarosIneficiente(BigDecimal precoMinimo) {
    List<Produto> todos = repository.findAll();
    List<Produto> caros = todos.stream().filter(p -> p.getPreco().compareTo(precoMinimo) >= 0).toList();
    List<Produto> disponiveis = caros.stream().filter(Produto::isDisponivel).toList();
    // Múltiplas iterações desnecessárias
}
```

---

## 🔐 SEGURANÇA

### **Validação de Entrada**
```java
@RestController
@Validated
public class ProdutoController {
    
    @PostMapping
    public ResponseEntity<ProdutoResponseDTO> criar(
        @RequestBody @Valid ProdutoRequestDTO dto) {
        // @Valid valida automaticamente
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ProdutoResponseDTO> buscar(
        @PathVariable @Positive Long id) {
        // @Positive garante ID > 0
    }
}
```

### **Proteção de Dados Sensíveis**
```java
@Entity
public class Usuario {
    
    @Column(nullable = false)
    private String email;
    
    @JsonIgnore // Nunca serializar senha
    @Column(nullable = false)
    private String senha;
    
    // Campos de auditoria protegidos
    @Column(updatable = false)
    private LocalDateTime criadoEm;
}
```

### **Logs Seguros**
```java
@Service
@Slf4j
public class UsuarioService {
    
    public void autenticar(String email, String senha) {
        // ✅ CORRETO: Log sem dados sensíveis
        log.info("Tentativa de login para email: {}", email);
        
        // ❌ ERRADO: Log com senha
        // log.info("Login: {} / {}", email, senha);
        
        if (senhaInvalida) {
            log.warn("Falha na autenticação para email: {}", email);
        }
    }
}
```

---

## 🧪 TESTES

### **Estrutura de Testes**
```java
@ExtendWith(MockitoExtension.class)
class ProdutoServiceTest {
    
    @Mock
    private ProdutoRepository repository;
    
    @Mock
    private ProdutoMapper mapper;
    
    @InjectMocks
    private ProdutoService service;
    
    @Test
    @DisplayName("Deve criar produto com dados válidos")
    void deveCriarProdutoComDadosValidos() {
        // Arrange
        ProdutoRequestDTO dto = criarProdutoRequestValido();
        Produto produto = criarProdutoEntity();
        ProdutoResponseDTO expected = criarProdutoResponse();
        
        when(mapper.toEntity(dto)).thenReturn(produto);
        when(repository.save(produto)).thenReturn(produto);
        when(mapper.toResponseDTO(produto)).thenReturn(expected);
        
        // Act
        ProdutoResponseDTO result = service.criarProduto(dto);
        
        // Assert
        assertThat(result).isEqualTo(expected);
        verify(repository).save(produto);
    }
}
```

---

## 📚 DOCUMENTAÇÃO

### **JavaDoc Profissional**
```java
/**
 * Serviço responsável pela gestão de produtos.
 * 
 * <p>Este serviço implementa todas as regras de negócio relacionadas a produtos,
 * incluindo validações, controle de estoque e auditoria.</p>
 * 
 * @author Hackathon Team
 * @since 1.0
 */
@Service
public class ProdutoService {
    
    /**
     * Cria um novo produto no sistema.
     * 
     * <p>Aplica todas as validações de negócio antes da persistência:</p>
     * <ul>
     *   <li>Validade mínima de 30 dias</li>
     *   <li>Consistência temporal entre lote e validade</li>
     *   <li>Regras específicas por categoria</li>
     * </ul>
     * 
     * @param dto dados do produto a ser criado
     * @return produto criado com ID gerado
     * @throws BusinessException se alguma regra de negócio for violada
     * @throws ResourceNotFoundException se o usuário registrador não existir
     */
    public ProdutoResponseDTO criarProduto(@Valid ProdutoRequestDTO dto) {
        // Implementação
    }
}
```

### **Swagger/OpenAPI Detalhado**
```java
@RestController
@Tag(name = "Produtos", description = "Operações de gerenciamento de produtos")
public class ProdutoController {
    
    @PostMapping
    @Operation(
        summary = "Criar produto",
        description = "Cria um novo produto aplicando todas as validações de negócio"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Produto criado com sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos ou regra de negócio violada"),
        @ApiResponse(responseCode = "401", description = "Não autorizado")
    })
    public ResponseEntity<ProdutoResponseDTO> criar(
        @RequestBody 
        @Valid 
        @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Dados do produto",
            required = true
        ) 
        ProdutoRequestDTO dto) {
        // Implementação
    }
}
```

---

## 🎯 CHECKLIST DE QUALIDADE

### **✅ Código Limpo**
- [ ] Nomes descritivos e consistentes
- [ ] Métodos pequenos e focados
- [ ] Classes com responsabilidade única
- [ ] Comentários apenas quando necessário
- [ ] Sem código duplicado

### **✅ Arquitetura**
- [ ] Separação clara de camadas
- [ ] Inversão de dependências
- [ ] Padrões aplicados consistentemente
- [ ] Baixo acoplamento, alta coesão

### **✅ Performance**
- [ ] Transações otimizadas
- [ ] Lazy loading configurado
- [ ] Queries eficientes
- [ ] Caching quando apropriado

### **✅ Segurança**
- [ ] Validação de entrada
- [ ] Proteção de dados sensíveis
- [ ] Logs seguros
- [ ] Autorização implementada

### **✅ Testes**
- [ ] Cobertura adequada
- [ ] Testes unitários isolados
- [ ] Testes de integração
- [ ] Nomes descritivos

**Este código impressiona por sua qualidade enterprise e aplicação consistente de boas práticas!** 🏆