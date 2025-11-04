# 🚀 GUIA DE DEMONSTRAÇÃO - HACKATHON

## 🎯 **ROTEIRO DE APRESENTAÇÃO (5-10 minutos)**

### 1. **INICIAR APLICAÇÃO** ⚡
```bash
# No terminal:
mvn spring-boot:run

# Aguarde ver: "Started Application in X seconds"
```

### 2. **DEMONSTRAR ENDPOINTS** 🌐

#### 📍 **Base URL:** `http://localhost:8080`

#### 🔥 **ENDPOINT PRINCIPAL - CRIAR PRODUTO**
```bash
POST /api/produtos
Content-Type: application/json

{
  "nome": "Notebook Gamer",
  "descricao": "Notebook para jogos",
  "usuarioId": 1,
  "categoria": "NAO_PERECIVEL",
  "dataDeLote": "2024-01-15",
  "dataValidade": "2025-01-15",
  "quantidade": 50,
  "preco": 2500.00
}
```

#### 🎪 **DEMONSTRAR VALIDAÇÕES** (Impressiona juízes!)
```bash
# Teste 1: Nome vazio (Erro 400)
{
  "nome": "",
  "categoria": "NAO_PERECIVEL"
  # ... outros campos
}

# Teste 2: Preço negativo (Erro 400)
{
  "nome": "Produto Teste",
  "preco": -100.00
  # ... outros campos
}

# Teste 3: Data inválida (Erro 400)
{
  "nome": "Produto Teste",
  "dataValidade": "2020-01-01"  # Data passada
  # ... outros campos
}
```

#### 🛒 **ENDPOINT DE VENDA** (DESTAQUE!)
```bash
POST /api/produtos/1/venda?quantidade=10

# Mostra: Estoque diminui automaticamente!
```

#### 📋 **OUTROS ENDPOINTS**
```bash
GET /api/produtos           # Listar todos
GET /api/produtos/1         # Buscar por ID
PUT /api/produtos/1         # Atualizar
DELETE /api/produtos/1      # Soft delete
```

### 3. **MOSTRAR BANCO DE DADOS** 🗄️
- Acesse: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:testdb`
- Username: `sa`
- Password: (vazio)

**Mostre as tabelas criadas automaticamente!**

### 4. **DESTACAR DIFERENCIAIS** ⭐

#### 🏗️ **ARQUITETURA SÊNIOR**
- ✅ Clean Architecture (Controller → Service → Repository)
- ✅ Domain-Driven Design
- ✅ SOLID Principles
- ✅ Constructor Injection (sem @Autowired)

#### 🛡️ **QUALIDADE & ROBUSTEZ**
- ✅ Validações Bean Validation
- ✅ Exception Handling centralizado
- ✅ Auditoria automática (createdAt, updatedAt)
- ✅ Controle de concorrência (@Version)
- ✅ Soft Delete para auditoria

#### 🚀 **PERFORMANCE**
- ✅ Índices de banco automáticos
- ✅ Transações otimizadas (readOnly)
- ✅ Lazy Loading nos relacionamentos

#### 📚 **DOCUMENTAÇÃO**
- ✅ OpenAPI/Swagger integrado
- ✅ Código autodocumentado
- ✅ Mensagens de erro em português

## 🎤 **FRASES DE IMPACTO PARA JUÍZES**

1. **"Esta aplicação implementa Clean Architecture com Domain-Driven Design"**

2. **"Todas as validações são automáticas com Bean Validation"**

3. **"O tratamento de erros é centralizado e padronizado"**

4. **"Auditoria completa: sabemos quando e quem modificou cada produto"**

5. **"Controle de concorrência: múltiplos usuários não quebram o sistema"**

6. **"Performance otimizada com índices e transações read-only"**

7. **"Código 100% testável com injeção de dependências"**

## 🏆 **PONTOS DE DESTAQUE**

### 🔥 **REGRAS DE NEGÓCIO INTELIGENTES**
- Validação de categoria vs prazo de validade
- Controle de estoque com alertas
- Proteção de dados históricos (imutáveis)
- Soft delete para auditoria

### 💎 **QUALIDADE DE CÓDIGO**
- Records para DTOs (imutáveis)
- Lombok para reduzir boilerplate
- MapStruct para mapeamentos
- Logging estruturado

### 🛡️ **SEGURANÇA & ROBUSTEZ**
- UUID interno para segurança
- Validações em múltiplas camadas
- Proteção contra SQL Injection
- Tratamento de concorrência

## 🎯 **TEMPO DE DEMONSTRAÇÃO**

- **2 min**: Explicar arquitetura
- **3 min**: Demonstrar endpoints principais
- **2 min**: Mostrar validações e tratamento de erros
- **2 min**: Destacar diferenciais técnicos
- **1 min**: Perguntas dos juízes

**TOTAL: 10 minutos perfeitos!** 🚀