# 🚀 Sistema de Gestão de Produtos - Hackathon

## 📋 SOBRE O PROJETO
Sistema completo de gestão de produtos com diferentes níveis de complexidade em branches separadas.

## 🌿 BRANCHES DISPONÍVEIS

### 🔹 `main` - Base Foundation
- ✅ Código base completo
- ✅ Clean Architecture
- ✅ CRUD de produtos e usuários
- ✅ Validações e tratamento de erros
- ❌ Sem Swagger
- ❌ Sem Security

### 📚 `swagger-only` - Documentação API
- ✅ Tudo da branch main
- ✅ **Swagger/OpenAPI** - Documentação automática
- ✅ Interface de teste interativa
- ❌ Sem Security

### 🔐 `full-security-swagger` - Completa
- ✅ Tudo da branch swagger-only
- ✅ **Spring Security** - Autenticação JWT
- ✅ **Swagger + Security** - Teste autenticado
- ✅ Endpoints protegidos

## 🚀 COMO EXECUTAR

### Pré-requisitos
- Java 21+
- Git

### Executar o projeto
```bash
# 1. Clonar repositório
git clone https://github.com/CarolineCoutinhoHA/estudos.git
cd estudos

# 2. Escolher branch
git checkout swagger-only          # Para Swagger
# OU
git checkout full-security-swagger # Para Security + Swagger

# 3. Executar aplicação
./gradlew bootRun                  # Linux/Mac
# OU
gradlew.bat bootRun               # Windows
```

### Acessar aplicação
- **API**: http://localhost:8080
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **H2 Console**: http://localhost:8080/h2-console

## 🎯 ENDPOINTS PRINCIPAIS

### Produtos
- `GET /api/produtos` - Listar produtos
- `POST /api/produtos` - Criar produto
- `GET /api/produtos/{id}` - Buscar produto
- `PUT /api/produtos/{id}` - Atualizar produto
- `POST /api/produtos/{id}/venda` - Registrar venda
- `DELETE /api/produtos/{id}` - Deletar produto

### Usuários
- `GET /api/usuarios` - Listar usuários
- `POST /api/usuarios` - Criar usuário
- `GET /api/usuarios/{id}` - Buscar usuário
- `PUT /api/usuarios/{id}` - Atualizar usuário
- `DELETE /api/usuarios/{id}` - Deletar usuário

### Autenticação (apenas branch security)
- `POST /api/auth/login` - Login

## 🎪 DEMONSTRAÇÃO HACKATHON

### 1. **Swagger Branch**
```bash
git checkout swagger-only
./gradlew bootRun
# Acesse: http://localhost:8080/swagger-ui.html
```

### 2. **Security + Swagger Branch**
```bash
git checkout full-security-swagger
./gradlew bootRun
# 1. Acesse: http://localhost:8080/swagger-ui.html
# 2. Faça login em /api/auth/login
# 3. Use o token no botão "Authorize"
```

## 🏗️ ARQUITETURA

```
src/main/java/com/example/demo/
├── controller/     # REST Controllers
├── service/        # Business Logic
├── model/          # JPA Entities
├── repository/     # Data Access
├── dto/            # Data Transfer Objects
├── mapper/         # Entity-DTO Mappers
├── config/         # Configurations
└── exception/      # Exception Handling
```

## 🔧 TECNOLOGIAS

- **Spring Boot 3.5.7**
- **Java 21**
- **Spring Data JPA**
- **H2 Database**
- **MapStruct**
- **Lombok**
- **Bean Validation**
- **Swagger/OpenAPI** (branches específicas)
- **Spring Security + JWT** (branch security)

## 📚 DOCUMENTAÇÃO ADICIONAL

Veja a pasta `estudos/` para documentação detalhada:
- Explicações de arquitetura
- Guias de demonstração
- Explicações de código