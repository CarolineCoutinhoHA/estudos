# 🏗️ ARQUITETURA E ORGANIZAÇÃO SÊNIOR - SPRING BOOT

## 📚 ÍNDICE
1. [Visão Geral da Arquitetura](#visão-geral-da-arquitetura)
2. [Estrutura de Pastas Sênior](#estrutura-de-pastas-sênior)
3. [Clean Architecture Aplicada](#clean-architecture-aplicada)
4. [Organização por Camadas](#organização-por-camadas)
5. [Convenções de Nomenclatura](#convenções-de-nomenclatura)
6. [Padrões de Design](#padrões-de-design)
7. [Dicas Avançadas](#dicas-avançadas)

---

## 🎯 VISÃO GERAL DA ARQUITETURA

### **Arquitetura Hexagonal (Ports & Adapters)**
```
┌─────────────────────────────────────────────────────────┐
│                    PRESENTATION LAYER                   │
│  ┌─────────────────┐  ┌─────────────────┐              │
│  │   Controllers   │  │   Exception     │              │
│  │   (REST API)    │  │   Handlers      │              │
│  └─────────────────┘  └─────────────────┘              │
└─────────────────────────────────────────────────────────┘
                              │
┌─────────────────────────────────────────────────────────┐
│                   APPLICATION LAYER                     │
│  ┌─────────────────┐  ┌─────────────────┐              │
│  │    Services     │  │      DTOs       │              │
│  │ (Use Cases)     │  │   (Contracts)   │              │
│  └─────────────────┘  └─────────────────┘              │
└─────────────────────────────────────────────────────────┘
                              │
┌─────────────────────────────────────────────────────────┐
│                    DOMAIN LAYER                         │
│  ┌─────────────────┐  ┌─────────────────┐              │
│  │    Entities     │  │    Mappers      │              │
│  │ (Business Logic)│  │  (Conversions)  │              │
│  └─────────────────┘  └─────────────────┘              │
└─────────────────────────────────────────────────────────┘
                              │
┌─────────────────────────────────────────────────────────┐
│                 INFRASTRUCTURE LAYER                    │
│  ┌─────────────────┐  ┌─────────────────┐              │
│  │  Repositories   │  │  Configurations │              │
│  │ (Data Access)   │  │   (External)    │              │
│  └─────────────────┘  └─────────────────┘              │
└─────────────────────────────────────────────────────────┘
```

---

## 📁 ESTRUTURA DE PASTAS SÊNIOR

### **🎯 Organização Atual (Recomendada)**
```
src/main/java/com/example/demo/
├── 📁 config/                    # Configurações da aplicação
│   ├── JpaConfig.java           # Configuração JPA/Hibernate
│   ├── SecurityConfig.java      # Configuração Spring Security
│   ├── SwaggerConfig.java       # Configuração OpenAPI/Swagger
│   └── WebConfig.java           # Configuração Web (CORS, etc.)
│
├── 📁 controller/                # Camada de Apresentação (REST)
│   ├── ProdutoController.java   # Endpoints de produtos
│   ├── UsuarioController.java   # Endpoints de usuários
│   └── AuthController.java      # Endpoints de autenticação
│
├── 📁 service/                   # Camada de Aplicação (Use Cases)
│   ├── ProdutoService.java      # Lógica de negócio de produtos
│   ├── UsuarioService.java      # Lógica de negócio de usuários
│   └── JwtService.java          # Serviço de autenticação JWT
│
├── 📁 model/                     # Camada de Domínio (Entities)
│   ├── Produto.java             # Entidade principal
│   ├── Usuario.java             # Entidade de usuário
│   ├── Categoria.java           # Enum de categoria
│   └── Role.java                # Enum de roles
│
├── 📁 repository/                # Camada de Infraestrutura (Data)
│   ├── ProdutoRepository.java   # Acesso a dados de produtos
│   └── UsuarioRepository.java   # Acesso a dados de usuários
│
├── 📁 dto/                       # Contratos de Dados (Input/Output)
│   ├── ProdutoRequestDTO.java   # DTO de entrada
│   ├── ProdutoResponseDTO.java  # DTO de saída
│   ├── UsuarioRequestDTO.java   # DTO de entrada de usuário
│   ├── UsuarioResponseDTO.java  # DTO de saída de usuário
│   ├── LoginRequestDTO.java     # DTO de login
│   └── LoginResponseDTO.java    # DTO de resposta de login
│
├── 📁 mapper/                    # Conversores (Entity ↔ DTO)
│   ├── ProdutoMapper.java       # Conversão de produtos
│   └── UsuarioMapper.java       # Conversão de usuários
│
├── 📁 exception/                 # Tratamento de Erros
│   ├── GlobalExceptionHandler.java  # Handler centralizado
│   ├── BusinessException.java       # Exceções de negócio
│   ├── ResourceNotFoundException.java # Exceções de recurso
│   ├── ApplicationException.java    # Exceções de aplicação
│   └── ErrorResponse.java           # Resposta padronizada
│
└── DemoApplication.java          # Classe principal
```

### **🚀 Organização Alternativa (Para Projetos Grandes)**
```
src/main/java/com/example/demo/
├── 📁 produto/                   # Módulo por Domínio
│   ├── controller/
│   │   └── ProdutoController.java
│   ├── service/
│   │   └── ProdutoService.java
│   ├── model/
│   │   ├── Produto.java
│   │   └── Categoria.java
│   ├── repository/
│   │   └── ProdutoRepository.java
│   └── dto/
│       ├── ProdutoRequestDTO.java
│       └── ProdutoResponseDTO.java
│
├── 📁 usuario/                   # Módulo por Domínio
│   ├── controller/
│   ├── service/
│   ├── model/
│   └── repository/
│
├── 📁 shared/                    # Componentes Compartilhados
│   ├── config/
│   ├── exception/
│   ├── security/
│   └── util/
│
└── DemoApplication.java
```

---

## 🏛️ CLEAN ARCHITECTURE APLICADA

### **Princípios Fundamentais**

#### **1. Dependency Inversion (Inversão de Dependência)**
```java
// ❌ ERRADO: Service depende de implementação concreta
@Service
public class ProdutoService {
    private MySQLProdutoRepository repository = new MySQLProdutoRepository();
}

// ✅ CORRETO: Service depende de abstração
@Service
public class ProdutoService {
    private final ProdutoRepository repository; // Interface
    
    public ProdutoService(ProdutoRepository repository) {
        this.repository = repository; // Spring injeta implementação
    }
}
```

#### **2. Single Responsibility (Responsabilidade Única)**
```java
// ✅ CADA CLASSE TEM UMA RESPONSABILIDADE
@RestController
public class ProdutoController {
    // RESPONSABILIDADE: Receber requisições HTTP e delegar
}

@Service
public class ProdutoService {
    // RESPONSABILIDADE: Lógica de negócio e orquestração
}

@Repository
public interface ProdutoRepository {
    // RESPONSABILIDADE: Acesso a dados
}
```

#### **3. Open/Closed (Aberto/Fechado)**
```java
// ✅ ABERTO para extensão, FECHADO para modificação
public abstract class NotificationService {
    public abstract void enviar(String mensagem);
}

@Service
public class EmailNotificationService extends NotificationService {
    public void enviar(String mensagem) {
        // Implementação email
    }
}

@Service
public class SmsNotificationService extends NotificationService {
    public void enviar(String mensagem) {
        // Implementação SMS
    }
}
```

---

## 🔄 ORGANIZAÇÃO POR CAMADAS

### **📡 PRESENTATION LAYER (Controllers)**

#### **Responsabilidades:**
- ✅ Receber requisições HTTP
- ✅ Validar entrada (@Valid)
- ✅ Delegar para Service
- ✅ Construir resposta HTTP
- ❌ **NÃO** deve conter lógica de negócio

#### **Padrões Aplicados:**
```java
@RestController
@RequestMapping("/api/produtos")
@RequiredArgsConstructor  // Constructor Injection
@Slf4j                   // Logging
@Validated               // Validação de parâmetros
@Tag(name = "Produtos")  // Documentação Swagger
public class ProdutoController {
    
    private final ProdutoService service; // Única dependência
    
    @PostMapping
    @Operation(summary = "Criar produto")
    public ResponseEntity<ProdutoResponseDTO> criar(
        @RequestBody @Valid ProdutoRequestDTO dto) {
        
        // 1. Log da operação
        log.info("Criando produto: {}", dto.nome());
        
        // 2. Delegação para service
        ProdutoResponseDTO produto = service.criarProduto(dto);
        
        // 3. Construção da resposta REST
        URI location = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(produto.id())
            .toUri();
            
        return ResponseEntity.created(location).body(produto);
    }
}
```

### **🎯 APPLICATION LAYER (Services)**

#### **Responsabilidades:**
- ✅ Lógica de negócio
- ✅ Orquestração de operações
- ✅ Validações complexas
- ✅ Gerenciamento de transações
- ❌ **NÃO** deve conhecer detalhes de HTTP ou banco

#### **Padrões Aplicados:**
```java
@Service
@RequiredArgsConstructor
@Slf4j
@Validated
@Transactional(readOnly = true) // Performance: read-only por padrão
public class ProdutoService {
    
    // Dependências injetadas
    private final ProdutoRepository repository;
    private final UsuarioRepository usuarioRepository;
    private final ProdutoMapper mapper;
    
    // Constantes de negócio
    private static final int VALIDADE_MINIMA_DIAS = 30;
    
    @Transactional // Sobrescreve read-only para escrita
    public ProdutoResponseDTO criarProduto(@Valid ProdutoRequestDTO dto) {
        // 1. Validações de negócio
        validarRegrasDeNegocio(dto);
        
        // 2. Conversão DTO → Entity
        Produto produto = mapper.toEntity(dto);
        
        // 3. Aplicação de regras de domínio
        Usuario registrador = buscarUsuario(dto.usuarioId());
        produto.atribuirRegistrador(registrador);
        
        // 4. Persistência
        Produto salvo = repository.save(produto);
        
        // 5. Conversão Entity → DTO
        return mapper.toResponseDTO(salvo);
    }
    
    // Métodos helper privados
    private void validarRegrasDeNegocio(ProdutoRequestDTO dto) {
        // Regras de negócio específicas
    }
}
```

### **🏛️ DOMAIN LAYER (Entities)**

#### **Responsabilidades:**
- ✅ Regras de negócio fundamentais
- ✅ Invariantes do domínio
- ✅ Comportamentos da entidade
- ❌ **NÃO** deve conhecer infraestrutura

#### **Padrões Aplicados:**
```java
@Entity
@Table(name = "tb_produto")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class Produto {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    // Campos com validações JPA
    @Column(nullable = false, length = 100)
    private String nome;
    
    // Auditoria automática
    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime criadoEm;
    
    // Métodos de negócio (Domain-Driven Design)
    public void diminuirEstoque(Integer quantidade) {
        if (this.quantidade < quantidade) {
            throw new IllegalArgumentException(
                "Estoque insuficiente: " + this.quantidade + " < " + quantidade
            );
        }
        this.quantidade -= quantidade;
    }
    
    public void ativar() {
        this.disponivel = true;
    }
    
    public void desativar() {
        this.disponivel = false;
    }
}
```

### **💾 INFRASTRUCTURE LAYER (Repositories)**

#### **Responsabilidades:**
- ✅ Acesso a dados
- ✅ Queries específicas
- ✅ Mapeamento objeto-relacional
- ❌ **NÃO** deve conter lógica de negócio

#### **Padrões Aplicados:**
```java
@Repository
public interface ProdutoRepository extends JpaRepository<Produto, Long> {
    
    // Query Methods (Spring gera automaticamente)
    List<Produto> findByNomeContainingIgnoreCase(String nome);
    List<Produto> findByDisponivelTrue();
    
    // JPQL para queries complexas
    @Query("SELECT p FROM Produto p WHERE p.quantidade <= :estoque")
    List<Produto> findProdutosComEstoqueBaixo(@Param("estoque") Integer estoque);
    
    // Native SQL quando necessário
    @Query(value = "SELECT * FROM tb_produto WHERE preco BETWEEN ?1 AND ?2", 
           nativeQuery = true)
    List<Produto> findByPrecoRange(BigDecimal min, BigDecimal max);
}
```

---

## 📝 CONVENÇÕES DE NOMENCLATURA

### **📁 Packages**
```java
// ✅ CORRETO: lowercase, singular
com.example.demo.controller
com.example.demo.service
com.example.demo.model

// ❌ ERRADO: uppercase, plural
com.example.demo.Controllers
com.example.demo.services
```

### **📄 Classes**
```java
// ✅ CORRETO: PascalCase, sufixo descritivo
ProdutoController.java
ProdutoService.java
ProdutoRepository.java
ProdutoRequestDTO.java

// ❌ ERRADO: sem padrão
produtoController.java
ProdutoServ.java
ProdutoRepo.java
```

### **🔧 Métodos**
```java
// ✅ CORRETO: camelCase, verbo + substantivo
public ProdutoResponseDTO criarProduto(ProdutoRequestDTO dto)
public void deletarProduto(Long id)
public List<ProdutoResponseDTO> listarTodosDisponiveis()

// ❌ ERRADO: sem padrão
public ProdutoResponseDTO CreateProduct(ProdutoRequestDTO dto)
public void delete_produto(Long id)
```

### **📊 Constantes**
```java
// ✅ CORRETO: UPPER_SNAKE_CASE
private static final int VALIDADE_MINIMA_DIAS = 30;
private static final String MENSAGEM_ERRO_ESTOQUE = "Estoque insuficiente";

// ❌ ERRADO: camelCase
private static final int validadeMinimaDias = 30;
```

---

## 🎨 PADRÕES DE DESIGN

### **1. Repository Pattern**
```java
// Interface define contrato
public interface ProdutoRepository extends JpaRepository<Produto, Long> {
    List<Produto> findByCategoria(Categoria categoria);
}

// Spring Data JPA implementa automaticamente
// Permite trocar implementação sem afetar service
```

### **2. DTO Pattern**
```java
// Separação entre representação interna e externa
public record ProdutoRequestDTO(
    @NotBlank String nome,
    @NotNull @Positive BigDecimal preco
) {}

public record ProdutoResponseDTO(
    Long id,
    String nome,
    BigDecimal preco,
    LocalDateTime criadoEm
) {}
```

### **3. Mapper Pattern**
```java
@Mapper(componentModel = "spring")
public interface ProdutoMapper {
    
    ProdutoResponseDTO toResponseDTO(Produto produto);
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "criadoEm", ignore = true)
    Produto toEntity(ProdutoRequestDTO dto);
}
```

### **4. Exception Handler Pattern**
```java
@ControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex) {
        return ResponseEntity.notFound().build();
    }
}
```

---

## 💡 DICAS AVANÇADAS

### **🔧 Organização de Imports**
```java
// ✅ ORDEM RECOMENDADA:
// 1. Java standard library
import java.time.LocalDateTime;
import java.util.List;

// 2. Third-party libraries
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

// 3. Internal packages
import com.example.demo.model.Produto;
import com.example.demo.repository.ProdutoRepository;
```

### **📊 Organização de Métodos na Classe**
```java
@Service
public class ProdutoService {
    
    // 1. Constantes
    private static final int VALIDADE_MINIMA_DIAS = 30;
    
    // 2. Campos (injeção de dependência)
    private final ProdutoRepository repository;
    
    // 3. Construtor (se necessário)
    public ProdutoService(ProdutoRepository repository) {
        this.repository = repository;
    }
    
    // 4. Métodos públicos (API da classe)
    public ProdutoResponseDTO criarProduto(ProdutoRequestDTO dto) { }
    public ProdutoResponseDTO buscarPorId(Long id) { }
    
    // 5. Métodos privados (helpers)
    private void validarRegrasDeNegocio(ProdutoRequestDTO dto) { }
    private Produto findByIdOrThrow(Long id) { }
}
```

### **🎯 Separação de Responsabilidades**
```java
// ✅ CORRETO: Cada classe tem uma responsabilidade
@RestController
public class ProdutoController {
    // Apenas roteamento HTTP
}

@Service
public class ProdutoService {
    // Apenas lógica de negócio
}

@Component
public class ProdutoValidator {
    // Apenas validações complexas
}

// ❌ ERRADO: Classe fazendo tudo
@RestController
public class ProdutoController {
    // HTTP + lógica de negócio + acesso a dados
}
```

### **🔄 Versionamento de API**
```java
// Opção 1: URL Path
@RequestMapping("/api/v1/produtos")
@RequestMapping("/api/v2/produtos")

// Opção 2: Header
@GetMapping(value = "/api/produtos", headers = "API-Version=1")
@GetMapping(value = "/api/produtos", headers = "API-Version=2")

// Opção 3: Accept Header
@GetMapping(value = "/api/produtos", produces = "application/vnd.api.v1+json")
@GetMapping(value = "/api/produtos", produces = "application/vnd.api.v2+json")
```

### **📈 Performance e Otimização**
```java
@Service
@Transactional(readOnly = true) // Read-only por padrão
public class ProdutoService {
    
    @Transactional // Sobrescreve para escrita
    public ProdutoResponseDTO criarProduto(ProdutoRequestDTO dto) {
        // Operação de escrita
    }
    
    // Método read-only (usa configuração da classe)
    public List<ProdutoResponseDTO> listarTodos() {
        return repository.findAll().stream()
            .map(mapper::toResponseDTO)
            .toList(); // Java 16+
    }
}
```

---

## 🎯 RESUMO PARA HACKATHON

### **Pontos de Destaque:**
1. **Clean Architecture** - Separação clara de responsabilidades
2. **SOLID Principles** - Código extensível e manutenível
3. **Design Patterns** - Repository, DTO, Mapper, Exception Handler
4. **Convenções** - Nomenclatura consistente e profissional
5. **Performance** - Transações otimizadas e lazy loading

### **Frases de Impacto:**
- *"Arquitetura hexagonal com inversão de dependências"*
- *"Clean Architecture seguindo princípios SOLID"*
- *"Organização por camadas com responsabilidades bem definidas"*
- *"Padrões enterprise aplicados consistentemente"*
- *"Código extensível e testável por design"*

### **Demonstrações Poderosas:**
1. Mostrar estrutura de pastas organizada
2. Explicar fluxo de dados entre camadas
3. Destacar separação de responsabilidades
4. Demonstrar facilidade de extensão
5. Mostrar padrões de nomenclatura consistentes

**Esta arquitetura impressiona por sua organização profissional e aplicação correta de padrões enterprise!** 🏆