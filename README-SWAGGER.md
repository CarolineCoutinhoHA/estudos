# 📚 BRANCH: swagger-only

## 🎯 O QUE TEM NESTA BRANCH
- ✅ **Código base completo** (da branch main)
- ✅ **Swagger/OpenAPI** - Documentação automática da API
- ❌ **SEM Security** - Endpoints abertos

## 🚀 COMO EXECUTAR

```bash
# 1. Mudar para esta branch
git checkout swagger-only

# 2. Executar aplicação
./gradlew bootRun

# 3. Acessar Swagger UI
http://localhost:8080/swagger-ui.html
```

## 📖 ENDPOINTS DOCUMENTADOS

### 🌐 Swagger UI
- **URL**: http://localhost:8080/swagger-ui.html
- **Descrição**: Interface visual para testar todos os endpoints

### 📋 API Docs (JSON)
- **URL**: http://localhost:8080/api-docs
- **Descrição**: Documentação OpenAPI em formato JSON

## 🎪 DEMONSTRAÇÃO NO HACKATHON

### 1. **Mostre o Swagger UI**
```
"Aqui temos documentação automática da nossa API!"
```

### 2. **Teste um endpoint direto no Swagger**
- Abra POST /api/produtos
- Clique em "Try it out"
- Use o JSON de exemplo
- Execute e mostre a resposta

### 3. **Destaque as funcionalidades**
- Documentação automática
- Teste interativo
- Validação de schemas
- Exemplos de request/response

## 🔧 CONFIGURAÇÕES ADICIONADAS

### build.gradle
```gradle
// Swagger/OpenAPI
implementation 'org.springdoc:springdoc-openapi-starter-webmvc-ui:2.2.0'
```

### SwaggerConfig.java
- Configuração personalizada do OpenAPI
- Informações da API (título, versão, descrição)

### Controllers
- `@Tag` - Agrupa endpoints por categoria
- `@Operation` - Documenta cada endpoint

### application.properties
```properties
# Swagger URLs customizadas
springdoc.api-docs.path=/api-docs
springdoc.swagger-ui.path=/swagger-ui.html
springdoc.swagger-ui.operationsSorter=method
```

## 🎯 VANTAGENS DESTA BRANCH

1. **Documentação Automática**: Swagger gera docs a partir das annotations
2. **Teste Interativo**: Teste endpoints direto no navegador
3. **Validação Visual**: Veja schemas de request/response
4. **Sem Complexidade**: Foco apenas na documentação da API

## 🔄 PRÓXIMAS BRANCHES

- `security-only`: Adiciona Spring Security (sem Swagger)
- `full-security-swagger`: Combina Security + Swagger
- `camunda-integration`: Adiciona workflow com Camunda