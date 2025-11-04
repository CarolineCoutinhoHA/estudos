# 🔐 BRANCH: full-security-swagger

## 🎯 O QUE TEM NESTA BRANCH
- ✅ **Código base completo** (da branch main)
- ✅ **Swagger/OpenAPI** - Documentação automática da API
- ✅ **Spring Security** - Autenticação e autorização
- ✅ **JWT** - Tokens de autenticação
- ✅ **Integração Security + Swagger** - Teste autenticado no Swagger

## 🚀 COMO EXECUTAR

```bash
# 1. Mudar para esta branch
git checkout full-security-swagger

# 2. Executar aplicação
./gradlew bootRun

# 3. Acessar Swagger UI
http://localhost:8080/swagger-ui.html
```

## 🔐 AUTENTICAÇÃO

### 1. **Criar usuário primeiro** (via H2 Console ou endpoint)
```sql
-- Acesse: http://localhost:8080/h2-console
INSERT INTO usuario (nome, email, senha, role) 
VALUES ('Admin', 'admin@test.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'ADMIN');
-- Senha: password
```

### 2. **Login via Swagger**
- Endpoint: `POST /api/auth/login`
- Body: `{"email": "admin@test.com", "senha": "password"}`
- Copie o token da resposta

### 3. **Autorizar no Swagger**
- Clique no botão "Authorize" 🔒
- Cole o token (sem "Bearer ")
- Agora pode testar endpoints protegidos!

## 📖 ENDPOINTS

### 🔓 **Públicos** (sem autenticação)
- `POST /api/auth/login` - Login
- `/swagger-ui.html` - Documentação
- `/h2-console` - Console do banco

### 🔒 **Protegidos** (precisam de JWT)
- `GET/POST/PUT/DELETE /api/produtos/*` - Gestão de produtos
- `GET/POST/PUT/DELETE /api/usuarios/*` - Gestão de usuários

## 🎪 DEMONSTRAÇÃO NO HACKATHON

### 1. **Mostre a segurança**
```
"Nossa API é segura! Todos os endpoints são protegidos por JWT"
```

### 2. **Demonstre o fluxo completo**
1. Tente acessar endpoint sem token → 401 Unauthorized
2. Faça login → Receba token
3. Use token no Swagger → Acesso liberado
4. Teste CRUD completo autenticado

### 3. **Destaque a integração**
- Security + Swagger funcionando juntos
- Teste interativo com autenticação
- Documentação automática dos esquemas de segurança

## 🔧 CONFIGURAÇÕES ADICIONADAS

### build.gradle
```gradle
// Spring Security
implementation 'org.springframework.boot:spring-boot-starter-security'

// JWT
implementation 'io.jsonwebtoken:jjwt-api:0.12.3'
runtimeOnly 'io.jsonwebtoken:jjwt-impl:0.12.3'
runtimeOnly 'io.jsonwebtoken:jjwt-jackson:0.12.3'
```

### SecurityConfig.java
- Configuração JWT stateless
- Endpoints públicos (Swagger, H2, Auth)
- Endpoints protegidos (API)

### SwaggerConfig.java
- Esquema de autenticação Bearer JWT
- Botão "Authorize" no Swagger UI
- Documentação dos esquemas de segurança

### Novos Componentes
- `JwtService` - Geração e validação de tokens
- `AuthController` - Endpoint de login
- `LoginRequestDTO/ResponseDTO` - DTOs de autenticação

## 🎯 VANTAGENS DESTA BRANCH

1. **Segurança Completa**: Autenticação JWT em todos os endpoints
2. **Swagger Integrado**: Teste endpoints protegidos direto no navegador
3. **Pronto para Produção**: Configuração de segurança robusta
4. **Demo Impressionante**: Mostra conhecimento avançado de Spring Security

## 🔄 PRÓXIMAS BRANCHES

- `camunda-integration`: Adiciona workflow com Camunda BPMN

## 💡 DICAS PARA O HACKATHON

- **Enfatize a segurança**: "API enterprise-ready com JWT"
- **Mostre a praticidade**: "Teste autenticado direto no Swagger"
- **Destaque a integração**: "Security e documentação trabalhando juntos"