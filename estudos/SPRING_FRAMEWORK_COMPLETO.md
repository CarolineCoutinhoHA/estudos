# 🌱 SPRING FRAMEWORK - GUIA COMPLETO PARA HACKATHON

## 📚 ÍNDICE
1. [O que é Spring Framework](#o-que-é-spring-framework)
2. [Spring Boot vs Spring Framework](#spring-boot-vs-spring-framework)
3. [Injeção de Dependências](#injeção-de-dependências)
4. [Annotations Essenciais](#annotations-essenciais)
5. [Arquitetura em Camadas](#arquitetura-em-camadas)
6. [Spring Data JPA](#spring-data-jpa)
7. [Spring Security](#spring-security)
8. [Swagger/OpenAPI](#swaggeropenapi)
9. [Dicas Avançadas](#dicas-avançadas)
10. [Troubleshooting](#troubleshooting)

---

## 🌱 O QUE É SPRING FRAMEWORK

### **Conceito Fundamental**
Spring é um **framework de inversão de controle (IoC)** que gerencia o ciclo de vida dos objetos da sua aplicação.

```java
// ❌ SEM Spring - Você controla tudo
public class ProdutoService {
    private ProdutoRepository repository = new ProdutoRepository(); // Você cria
    private EmailService emailService = new EmailService();         // Você cria
}

// ✅ COM Spring - Spring controla tudo
@Service
public class ProdutoService {
    private final ProdutoRepository repository; // Spring injeta
    private final EmailService emailService;   // Spring injeta
    
    public ProdutoService(ProdutoRepository repository, EmailService emailService) {
        this.repository = repository;     // Constructor Injection
        this.emailService = emailService;
    }
}
```

### **Por que usar Spring?**
1. **Gerenciamento automático**: Spring cria e gerencia objetos
2. **Desacoplamento**: Classes não dependem de implementações concretas
3. **Testabilidade**: Fácil de mockar dependências
4. **Configuração**: Menos código boilerplate

---

## 🚀 SPRING BOOT VS SPRING FRAMEWORK

### **Spring Framework (Tradicional)**
```xml
<!-- applicationContext.xml -->
<beans>
    <bean id="produtoService" class="com.example.ProdutoService">
        <property name="repository" ref="produtoRepository"/>
    </bean>
    <bean id="produtoRepository" class="com.example.ProdutoRepository"/>
</beans>
```

### **Spring Boot (Moderno)**
```java
@SpringBootApplication // ✨ UMA annotation faz tudo!
public class DemoApplication {
    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }
}
```

### **O que @SpringBootApplication faz?**
```java
@SpringBootApplication
// É equivalente a:
@SpringBootConfiguration  // Configuração automática
@EnableAutoConfiguration  // Auto-configuração baseada no classpath
@ComponentScan           // Escaneia @Component, @Service, @Repository
public class DemoApplication { }
```

---

## 🔧 INJEÇÃO DE DEPENDÊNCIAS

### **1. Constructor Injection (MELHOR PRÁTICA)**
```java
@Service
@RequiredArgsConstructor // Lombok gera construtor
public class ProdutoService {
    private final ProdutoRepository repository; // final = imutável
    private final EmailService emailService;
    
    // Lombok gera automaticamente:
    // public ProdutoService(ProdutoRepository repository, EmailService emailService) {
    //     this.repository = repository;
    //     this.emailService = emailService;
    // }
}
```

**Vantagens:**
- ✅ Imutável (final)
- ✅ Testável (pode passar mocks no construtor)
- ✅ Falha rápido (se dependência não existe, aplicação não inicia)

### **2. Field Injection (EVITAR)**
```java
@Service
public class ProdutoService {
    @Autowired // ❌ Não recomendado
    private ProdutoRepository repository;
}
```

**Problemas:**
- ❌ Mutável (pode ser alterado)
- ❌ Difícil de testar
- ❌ Dependências ocultas

### **3. Setter Injection (RARO)**
```java
@Service
public class ProdutoService {
    private ProdutoRepository repository;
    
    @Autowired
    public void setRepository(ProdutoRepository repository) {
        this.repository = repository;
    }
}
```

---

## 📝 ANNOTATIONS ESSENCIAIS

### **Stereotypes (Marcam componentes)**

#### **@Component**
```java
@Component // Componente genérico
public class UtilityHelper {
    public String formatCurrency(BigDecimal value) {
        return "R$ " + value;
    }
}
```

#### **@Service**
```java
@Service // Lógica de negócio
public class ProdutoService {
    // Regras de negócio aqui
}
```

#### **@Repository**
```java
@Repository // Acesso a dados
public interface ProdutoRepository extends JpaRepository<Produto, Long> {
    // Queries aqui
}
```

#### **@Controller vs @RestController**
```java
@Controller // Retorna views (HTML)
public class WebController {
    @GetMapping("/home")
    public String home(Model model) {
        return "home"; // Retorna nome da view
    }
}

@RestController // Retorna JSON/XML
public class ApiController {
    @GetMapping("/api/produtos")
    public List<Produto> listar() {
        return produtos; // Retorna JSON automaticamente
    }
}
```

### **Configuration**

#### **@Configuration**
```java
@Configuration
public class AppConfig {
    
    @Bean // Cria um bean gerenciado pelo Spring
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    @Bean
    @Primary // Se houver múltiplos beans do mesmo tipo, este tem prioridade
    public EmailService emailService() {
        return new GmailService();
    }
}
```

### **Validation**

#### **@Valid vs @Validated**
```java
@RestController
@Validated // Habilita validação de parâmetros
public class ProdutoController {
    
    @PostMapping
    public ResponseEntity<Produto> criar(@RequestBody @Valid ProdutoDTO dto) {
        // @Valid valida o objeto DTO
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Produto> buscar(@PathVariable @Positive Long id) {
        // @Positive valida que ID > 0
    }
}
```

---

## 🏗️ ARQUITETURA EM CAMADAS

### **Fluxo de Dados**
```
HTTP Request → Controller → Service → Repository → Database
                    ↓           ↓          ↓
                   DTO    →   Entity  →   SQL
```

### **1. Controller Layer**
```java
@RestController
@RequestMapping("/api/produtos")
@RequiredArgsConstructor
@Slf4j
public class ProdutoController {
    
    private final ProdutoService service;
    
    @PostMapping
    public ResponseEntity<ProdutoResponseDTO> criar(@RequestBody @Valid ProdutoRequestDTO dto) {
        log.info("Criando produto: {}", dto.nome());
        
        // 1. Controller recebe DTO
        // 2. Delega para Service
        ProdutoResponseDTO response = service.criarProduto(dto);
        
        // 3. Constrói resposta HTTP
        URI location = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(response.id())
            .toUri();
            
        return ResponseEntity.created(location).body(response);
    }
}
```

**Responsabilidades do Controller:**
- ✅ Receber requisições HTTP
- ✅ Validar entrada (@Valid)
- ✅ Delegar para Service
- ✅ Construir resposta HTTP
- ❌ Lógica de negócio (vai no Service)

### **2. Service Layer**
```java
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true) // Otimização: transações read-only por padrão
public class ProdutoService {
    
    private final ProdutoRepository repository;
    private final ProdutoMapper mapper;
    
    @Transactional // Sobrescreve readOnly para operações de escrita
    public ProdutoResponseDTO criarProduto(@Valid ProdutoRequestDTO dto) {
        // 1. Validações de negócio
        validarRegrasDeNegocio(dto);
        
        // 2. Converter DTO → Entity
        Produto produto = mapper.toEntity(dto);
        
        // 3. Aplicar regras de negócio
        produto.ativar();
        produto.calcularPrecoComDesconto();
        
        // 4. Persistir
        Produto salvo = repository.save(produto);
        
        // 5. Converter Entity → DTO
        return mapper.toResponseDTO(salvo);
    }
    
    private void validarRegrasDeNegocio(ProdutoRequestDTO dto) {
        if (dto.preco().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Preço deve ser maior que zero");
        }
        
        if (dto.dataValidade().isBefore(LocalDate.now().plusDays(30))) {
            throw new BusinessException("Produto deve ter pelo menos 30 dias de validade");
        }
    }
}
```

**Responsabilidades do Service:**
- ✅ Lógica de negócio
- ✅ Validações complexas
- ✅ Orquestração de operações
- ✅ Gerenciamento de transações
- ❌ Detalhes de persistência (vai no Repository)

### **3. Repository Layer**
```java
@Repository
public interface ProdutoRepository extends JpaRepository<Produto, Long> {
    
    // Query Methods (Spring gera automaticamente)
    List<Produto> findByNomeContainingIgnoreCase(String nome);
    List<Produto> findByCategoria(Categoria categoria);
    List<Produto> findByDisponivelTrue();
    
    // JPQL Custom
    @Query("SELECT p FROM Produto p WHERE p.quantidade <= :estoque")
    List<Produto> findProdutosComEstoqueBaixo(@Param("estoque") Integer estoque);
    
    // Native SQL (quando JPQL não é suficiente)
    @Query(value = "SELECT * FROM tb_produto WHERE preco BETWEEN ?1 AND ?2", nativeQuery = true)
    List<Produto> findByPrecoRange(BigDecimal min, BigDecimal max);
}
```

---

## 🗄️ SPRING DATA JPA

### **JpaRepository Hierarchy**
```java
Repository<T, ID>
    ↓
CrudRepository<T, ID>     // save(), findById(), delete()
    ↓
PagingAndSortingRepository<T, ID>  // findAll(Pageable)
    ↓
JpaRepository<T, ID>      // flush(), saveAndFlush(), deleteInBatch()
```

### **Query Methods**
```java
public interface ProdutoRepository extends JpaRepository<Produto, Long> {
    
    // Palavras-chave do Spring Data
    List<Produto> findByNome(String nome);                    // WHERE nome = ?
    List<Produto> findByNomeContaining(String nome);          // WHERE nome LIKE %?%
    List<Produto> findByNomeStartingWith(String nome);        // WHERE nome LIKE ?%
    List<Produto> findByNomeEndingWith(String nome);          // WHERE nome LIKE %?
    List<Produto> findByNomeIgnoreCase(String nome);          // WHERE UPPER(nome) = UPPER(?)
    
    List<Produto> findByPrecoGreaterThan(BigDecimal preco);   // WHERE preco > ?
    List<Produto> findByPrecoLessThanEqual(BigDecimal preco); // WHERE preco <= ?
    List<Produto> findByPrecoBetween(BigDecimal min, BigDecimal max); // WHERE preco BETWEEN ? AND ?
    
    List<Produto> findByDataValidadeAfter(LocalDate data);    // WHERE dataValidade > ?
    List<Produto> findByDataValidadeBefore(LocalDate data);   // WHERE dataValidade < ?
    
    List<Produto> findByDisponivelTrue();                     // WHERE disponivel = true
    List<Produto> findByDisponivelFalse();                    // WHERE disponivel = false
    
    // Combinações com AND/OR
    List<Produto> findByNomeAndCategoria(String nome, Categoria categoria);
    List<Produto> findByNomeOrDescricao(String nome, String descricao);
    
    // Ordenação
    List<Produto> findByCategoriaOrderByNomeAsc(Categoria categoria);
    List<Produto> findByDisponivelTrueOrderByPrecoDesc();
    
    // Limitação
    List<Produto> findTop10ByDisponivelTrueOrderByDataCriacaoDesc();
    Produto findFirstByNomeOrderByIdDesc(String nome);
    
    // Existência
    boolean existsByNome(String nome);
    boolean existsByEmail(String email);
    
    // Contagem
    long countByCategoria(Categoria categoria);
    long countByDisponivelTrue();
    
    // Deleção
    void deleteByNome(String nome);
    long deleteByDisponivelFalse();
}
```

### **Paginação e Ordenação**
```java
@Service
public class ProdutoService {
    
    public Page<ProdutoResponseDTO> listarPaginado(int page, int size, String sort) {
        // Criar Pageable
        Pageable pageable = PageRequest.of(page, size, Sort.by(sort));
        
        // Buscar página
        Page<Produto> produtosPage = repository.findAll(pageable);
        
        // Converter para DTO
        return produtosPage.map(mapper::toResponseDTO);
    }
    
    public List<ProdutoResponseDTO> listarOrdenado() {
        // Ordenação múltipla
        Sort sort = Sort.by(
            Sort.Order.desc("dataValidade"),
            Sort.Order.asc("nome")
        );
        
        List<Produto> produtos = repository.findAll(sort);
        return produtos.stream()
            .map(mapper::toResponseDTO)
            .toList();
    }
}
```

---

## 🔐 SPRING SECURITY

### **Configuração Básica**
```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable()) // Desabilita CSRF para APIs REST
            .sessionManagement(session -> 
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // JWT é stateless
            .authorizeHttpRequests(auth -> auth
                // Endpoints públicos
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()
                .requestMatchers("/h2-console/**").permitAll()
                
                // Endpoints por role
                .requestMatchers(HttpMethod.GET, "/api/produtos/**").hasAnyRole("USER", "ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/produtos/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/produtos/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/produtos/**").hasRole("ADMIN")
                
                // Todos os outros precisam de autenticação
                .anyRequest().authenticated()
            )
            .headers(headers -> headers.frameOptions().disable()); // Para H2 Console
            
        return http.build();
    }
}
```

### **JWT Service**
```java
@Service
public class JwtService {
    
    private static final String SECRET = "minha-chave-secreta-super-segura";
    private static final long EXPIRATION_TIME = 86400000; // 24 horas
    
    public String generateToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("roles", userDetails.getAuthorities());
        return createToken(claims, userDetails.getUsername());
    }
    
    private String createToken(Map<String, Object> claims, String subject) {
        return Jwts.builder()
            .setClaims(claims)
            .setSubject(subject)
            .setIssuedAt(new Date(System.currentTimeMillis()))
            .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
            .signWith(SignatureAlgorithm.HS512, SECRET)
            .compact();
    }
    
    public Boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }
}
```

---

## 📚 SWAGGER/OPENAPI

### **Configuração Avançada**
```java
@Configuration
public class SwaggerConfig {
    
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Sistema de Gestão de Produtos")
                .version("1.0")
                .description("API REST completa com autenticação JWT")
                .contact(new Contact()
                    .name("Hackathon Team")
                    .email("team@hackathon.com")
                    .url("https://github.com/CarolineCoutinhoHA/estudos")))
            .addSecurityItem(new SecurityRequirement().addList("Bearer Authentication"))
            .components(new Components()
                .addSecuritySchemes("Bearer Authentication",
                    new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")
                        .description("Insira o token JWT (sem 'Bearer ')")));
    }
}
```

### **Annotations de Documentação**
```java
@RestController
@RequestMapping("/api/produtos")
@Tag(name = "Produtos", description = "Operações relacionadas a produtos")
public class ProdutoController {
    
    @PostMapping
    @Operation(
        summary = "Criar produto",
        description = "Cria um novo produto no sistema com validações de negócio"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Produto criado com sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos"),
        @ApiResponse(responseCode = "401", description = "Não autorizado")
    })
    public ResponseEntity<ProdutoResponseDTO> criar(
        @RequestBody 
        @Valid 
        @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Dados do produto a ser criado",
            required = true
        ) 
        ProdutoRequestDTO dto) {
        
        // Implementação...
    }
}
```

---

## 💡 DICAS AVANÇADAS

### **1. Profiles**
```properties
# application.properties
spring.profiles.active=dev

# application-dev.properties
spring.datasource.url=jdbc:h2:mem:testdb
logging.level.org.springframework.web=DEBUG

# application-prod.properties
spring.datasource.url=jdbc:postgresql://localhost:5432/produtos
logging.level.org.springframework.web=WARN
```

```java
@Service
@Profile("dev") // Só ativa no profile dev
public class MockEmailService implements EmailService {
    public void enviar(String email, String mensagem) {
        System.out.println("MOCK: Enviando email para " + email);
    }
}

@Service
@Profile("prod") // Só ativa no profile prod
public class RealEmailService implements EmailService {
    public void enviar(String email, String mensagem) {
        // Implementação real
    }
}
```

### **2. Conditional Beans**
```java
@Configuration
public class ConditionalConfig {
    
    @Bean
    @ConditionalOnProperty(name = "app.cache.enabled", havingValue = "true")
    public CacheManager cacheManager() {
        return new ConcurrentMapCacheManager("produtos");
    }
    
    @Bean
    @ConditionalOnMissingBean(EmailService.class)
    public EmailService defaultEmailService() {
        return new MockEmailService();
    }
}
```

### **3. Events**
```java
// Evento customizado
public class ProdutoVendidoEvent extends ApplicationEvent {
    private final Produto produto;
    private final Integer quantidade;
    
    public ProdutoVendidoEvent(Object source, Produto produto, Integer quantidade) {
        super(source);
        this.produto = produto;
        this.quantidade = quantidade;
    }
}

// Publisher
@Service
public class ProdutoService {
    
    @Autowired
    private ApplicationEventPublisher eventPublisher;
    
    public void registrarVenda(Long produtoId, Integer quantidade) {
        Produto produto = buscarPorId(produtoId);
        produto.diminuirEstoque(quantidade);
        
        // Publicar evento
        eventPublisher.publishEvent(new ProdutoVendidoEvent(this, produto, quantidade));
    }
}

// Listener
@Component
public class EstoqueEventListener {
    
    @EventListener
    @Async // Processamento assíncrono
    public void handleProdutoVendido(ProdutoVendidoEvent event) {
        if (event.getProduto().getQuantidade() <= 10) {
            // Enviar alerta de estoque baixo
            emailService.enviarAlerta(event.getProduto());
        }
    }
}
```

### **4. Caching**
```java
@Service
@EnableCaching
public class ProdutoService {
    
    @Cacheable(value = "produtos", key = "#id")
    public ProdutoResponseDTO buscarPorId(Long id) {
        // Resultado será cacheado
        return mapper.toResponseDTO(repository.findById(id).orElseThrow());
    }
    
    @CacheEvict(value = "produtos", key = "#id")
    public void deletarProduto(Long id) {
        repository.deleteById(id);
        // Cache será limpo
    }
    
    @CachePut(value = "produtos", key = "#result.id")
    public ProdutoResponseDTO atualizarProduto(Long id, ProdutoRequestDTO dto) {
        // Cache será atualizado com o novo valor
        return mapper.toResponseDTO(repository.save(produto));
    }
}
```

---

## 🔧 TROUBLESHOOTING

### **Problemas Comuns**

#### **1. Bean não encontrado**
```
Error: No qualifying bean of type 'ProdutoRepository' available
```

**Soluções:**
```java
// Verificar se está no package correto
@SpringBootApplication
@ComponentScan(basePackages = "com.example.demo") // Escanear package correto
public class DemoApplication { }

// Ou verificar annotation
@Repository // Não esquecer da annotation
public interface ProdutoRepository extends JpaRepository<Produto, Long> { }
```

#### **2. Circular Dependency**
```
Error: The dependencies of some of the beans in the application context form a cycle
```

**Soluções:**
```java
// ❌ Problema
@Service
public class ProdutoService {
    @Autowired
    private UsuarioService usuarioService;
}

@Service
public class UsuarioService {
    @Autowired
    private ProdutoService produtoService; // Circular!
}

// ✅ Solução 1: @Lazy
@Service
public class ProdutoService {
    @Autowired
    @Lazy
    private UsuarioService usuarioService;
}

// ✅ Solução 2: Refatorar arquitetura
@Service
public class CommonService {
    // Lógica compartilhada
}
```

#### **3. Transação não funciona**
```java
// ❌ Problema: método privado
@Service
public class ProdutoService {
    
    public void metodoPublico() {
        metodoPrivado(); // Transação não funciona!
    }
    
    @Transactional
    private void metodoPrivado() {
        // Não vai ter transação
    }
}

// ✅ Solução: método público
@Service
public class ProdutoService {
    
    @Transactional
    public void metodoPublico() {
        // Transação funciona!
    }
}
```

### **Debug Tips**

#### **1. Verificar beans carregados**
```java
@Component
public class BeanInspector implements ApplicationRunner {
    
    @Autowired
    private ApplicationContext context;
    
    @Override
    public void run(ApplicationArguments args) {
        String[] beanNames = context.getBeanDefinitionNames();
        Arrays.sort(beanNames);
        
        for (String beanName : beanNames) {
            System.out.println("Bean: " + beanName);
        }
    }
}
```

#### **2. Logs úteis**
```properties
# application.properties
logging.level.org.springframework.web=DEBUG          # Requisições HTTP
logging.level.org.springframework.security=DEBUG    # Security
logging.level.org.hibernate.SQL=DEBUG               # SQL queries
logging.level.org.hibernate.type.descriptor.sql.BasicBinder=TRACE # SQL parameters
logging.level.com.example.demo=DEBUG                # Seu código
```

---

## 🎯 RESUMO PARA HACKATHON

### **Pontos-chave para impressionar:**

1. **Arquitetura limpa**: Controller → Service → Repository
2. **Injeção de dependências**: Constructor injection com @RequiredArgsConstructor
3. **Validações**: @Valid nos DTOs, validações de negócio no Service
4. **Transações**: @Transactional(readOnly = true) por padrão
5. **Documentação**: Swagger com autenticação JWT
6. **Segurança**: Spring Security com JWT stateless
7. **Testes**: Mocks com @MockBean

### **Frases de impacto:**
- "Usamos Constructor Injection, a melhor prática de injeção de dependências"
- "Transações read-only por padrão para otimização de performance"
- "Clean Architecture com separação clara de responsabilidades"
- "API documentada automaticamente com Swagger e testável no navegador"
- "Segurança enterprise com JWT stateless e roles baseadas em authorities"