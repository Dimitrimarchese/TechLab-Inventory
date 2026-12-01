# TechLab — Sistema de Gerenciamento de Ativos de TI

> Sistema orientado a objetos em Java para gerenciamento de ativos de TI e chamados de suporte, com persistência em SQLite e exportação para CSV/JSON.

---

## 📋 Sobre o Projeto

O **TechLab** é um sistema de gerenciamento de infraestrutura de TI desenvolvido como projeto de estudo progressivo em Java, cobrindo os pilares da POO, coleções genéricas, tratamento de exceções, persistência em banco de dados e exportação de arquivos.

O sistema controla três tipos de ativos — **Servidores**, **Estações de Trabalho** e **Dispositivos de Rede** — além de **Chamados de Suporte** vinculados a esses ativos, com cálculo de custo mensal de manutenção e notificações automáticas na abertura de chamados.

---

## Arquitetura

```
Techlab/
├── negocio/                  # Entidades de domínio
│   ├── AtivoTI.java          # Classe abstrata base
│   ├── Servidor.java
│   ├── EstacaoTrabalho.java
│   ├── DispositivoRede.java
│   └── ChamadoSuporte.java   # Implementa INotificavel
│
├── interfaces/               # Contratos
│   ├── IConexaoBD.java
│   ├── IPersistencia.java    # Genérica: IPersistencia<T>
│   └── INotificavel.java
│
├── dao/                      # Camada de acesso a dados
│   ├── AtivoDAO.java
│   └── ChamadoDAO.java
│
├── db/                       # Infraestrutura de banco
│   └── ConexaoBanco.java     # SQLite via JDBC
│
├── gerenciador/              # Gerenciamento em memória
│   ├── GerenciadorAtivos.java
│   └── GerenciadorChamados.java
│
├── arquivo/                  # Exportação
│   └── ArquivoExportador.java
│
├── excecoes/                 # Exceções customizadas
│   ├── EquipamentoNaoEncontradoException.java
│   └── FalhaConexaoBDException.java
│
└── Main.java                 # Entry point — demonstração completa
```

---

## 🧱 Conceitos Aplicados

| Aula | Tema | Implementação |
|------|------|---------------|
| POO | Herança e Polimorfismo | `AtivoTI` → `Servidor`, `EstacaoTrabalho`, `DispositivoRede` |
| POO | Abstração | `calcularCustoManutencaoMensal()` abstrato, implementado por subclasse |
| Interfaces | Contrato comportamental | `INotificavel`, `IPersistencia<T>`, `IConexaoBD` |
| Exceções | Checked e Unchecked | `EquipamentoNaoEncontradoException`, `FalhaConexaoBDException` |
| Coleções | Genéricos e Streams | `filtrarPorTipo(Class<T>)`, Stream + Collectors |
| Persistência | JDBC + SQLite | DAO pattern com PreparedStatement, DDL automático |
| Arquivos | java.io | Exportação CSV e JSON manual sem dependência externa |

---

## ⚙️ Funcionalidades

### Ativos de TI
- Cadastro, busca, atualização e remoção (CRUD completo via DAO)
- Tipos: `Servidor` (IP, SO, RAM), `EstacaoTrabalho` (departamento, usuário), `DispositivoRede` (nº de portas)
- Cálculo de custo mensal por tipo:
  - Servidor: `RAM × R$ 50,00`
  - Estação de Trabalho: `R$ 150,00 fixo`
  - Dispositivo de Rede: `portas × R$ 200,00`

### Chamados de Suporte
- Abertura com prioridade (`ALTA`, `MEDIA`, `BAIXA`) e vínculo a um ativo
- Notificação automática no console ao criar chamado (`INotificavel`)
- Filtros por prioridade, ativo vinculado e trecho do título

### Gerenciadores em Memória
- `GerenciadorAtivos`: filtro por tipo genérico, ordenação por modelo/custo, relatório formatado
- `GerenciadorChamados`: filtro por prioridade/ativo/título, ordenação por prioridade e data

### Exportação de Dados
- `ativos.csv` e `ativos.json`
- `chamados.csv` e `chamados.json`
- Implementação manual com `java.io.BufferedWriter` — sem biblioteca externa

---

## 🗄️ Banco de Dados

SQLite local via JDBC. O banco `techlab.db` é criado automaticamente na raiz do projeto na primeira execução.

**Schema:**

```sql
CREATE TABLE ativos (
    id                 INTEGER PRIMARY KEY AUTOINCREMENT,
    patrimonio         TEXT NOT NULL UNIQUE,
    nome               TEXT NOT NULL,
    categoria          TEXT NOT NULL,
    detalhe_especifico TEXT
);

CREATE TABLE chamados (
    id             INTEGER PRIMARY KEY AUTOINCREMENT,
    titulo         TEXT NOT NULL,
    descricao      TEXT NOT NULL,
    prioridade     TEXT NOT NULL,
    data_abertura  TEXT NOT NULL,
    ativo_id       INTEGER NOT NULL,
    FOREIGN KEY (ativo_id) REFERENCES ativos(id) ON DELETE CASCADE
);
```

> O campo `detalhe_especifico` serializa os atributos específicos de cada subclasse em formato `pipe-separated` (ex.: `192.168.1.10|Ubuntu Server 22.04|64` para Servidor).

---

## 🚀 Como Executar


```1. Clone o repositório
git clone https://github.com/seu-usuario/techlab-inventory.git
cd techlab-inventory
```

```2. Baixe o driver SQLite e coloque na raiz do projeto:
sqlite-jdbc-3.36.0.3.jar
```

```3. Crie a pasta de saída
mkdir out
```

```4. Compile
# Windows
javac -cp "sqlite-jdbc-3.36.0.3.jar" -d out -sourcepath src src/Techlab/Main.java

# Linux / Mac
javac -cp "sqlite-jdbc-3.36.0.3.jar" -d out -sourcepath src src/Techlab/Main.java
```

```5. Execute
# Windows
java -cp "out;sqlite-jdbc-3.36.0.3.jar" Techlab.Main

# Linux / Mac
java -cp "out:sqlite-jdbc-3.36.0.3.jar" Techlab.Main
```

### Pré-requisitos
- Java 17+ (uso de `pattern matching` para `instanceof`)
- Driver JDBC SQLite: [`sqlite-jdbc-3.36.0.3.jar`](https://github.com/xerial/sqlite-jdbc)

```

### Com IDE (IntelliJ IDEA / Eclipse)
1. Adicionar `sqlite-jdbc-3.36.0.3.jar` como dependência do projeto
2. Executar `Main.java`

---

## Saída Esperada

Ao executar, o sistema:
1. Inicializa o banco SQLite e cria as tabelas
2. Persiste 3 ativos e 3 chamados
3. Exibe relatórios formatados em memória
4. Aplica filtros e ordenações
5. Exporta os 4 arquivos (`ativos.csv`, `ativos.json`, `chamados.csv`, `chamados.json`)
6. Demonstra captura de `EquipamentoNaoEncontradoException` com ID inexistente
7. Remove um ativo e lista os restantes

---

##  Arquivos Gerados

| Arquivo | Conteúdo |
|---------|----------|
| `techlab.db` | Banco SQLite com dados persistidos |
| `ativos.csv` | Lista de ativos em formato CSV |
| `ativos.json` | Lista de ativos em formato JSON |
| `chamados.csv` | Lista de chamados em formato CSV |
| `chamados.json` | Lista de chamados em formato JSON |

---

## Decisões Técnicas

**Por que serialização pipe-separated no `detalhe_especifico`?**  
Permite armazenar atributos polimórficos em uma única coluna sem schema por subclasse, simplificando o modelo relacional para fins didáticos. Em produção, o design recomendado seria tabelas separadas por tipo (Table Per Concrete Class).

**Por que DAO sem ORM?**  
O objetivo é demonstrar o funcionamento do JDBC puro — PreparedStatement, ResultSet, gerenciamento de conexão — antes de abstrair com frameworks como Hibernate.

**Por que `java.io` sem Jackson/Gson?**  
A exportação manual de CSV e JSON evidencia o funcionamento de streams de saída e escape de caracteres, sem depender de dependências externas além do driver JDBC.

---
