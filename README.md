# TechLab — Sistema de Gerenciamento de Ativos de TI

Sistema orientado a objetos desenvolvido em Java para gerenciamento de ativos de infraestrutura de TI e chamados de suporte técnico, com persistência em banco de dados relacional SQLite e exportação de dados nos formatos CSV e JSON.

---

## Sumário

1. [Descrição](#descrição)
2. [Arquitetura do Projeto](#arquitetura-do-projeto)
3. [Conceitos e Padrões Aplicados](#conceitos-e-padrões-aplicados)
4. [Funcionalidades](#funcionalidades)
5. [Modelo de Dados](#modelo-de-dados)
6. [Requisitos e Execução](#requisitos-e-execução)
7. [Saída Esperada](#saída-esperada)
8. [Decisões de Projeto](#decisões-de-projeto)
9. [Progressão de Aulas](#progressão-de-aulas)

---

## Descrição

O TechLab é um sistema de gerenciamento de infraestrutura de TI desenvolvido como projeto acadêmico progressivo, com objetivo de aplicar na prática os conceitos fundamentais da Programação Orientada a Objetos em Java — herança, polimorfismo, interfaces, tratamento de exceções, coleções genéricas, persistência via JDBC e manipulação de arquivos.

O sistema modela três categorias de ativos de TI (`Servidor`, `EstacaoTrabalho`, `DispositivoRede`) e chamados de suporte (`ChamadoSuporte`) vinculados a esses ativos. Cada execução demonstra o ciclo completo: persistência em banco, gerenciamento em memória com filtros e ordenações, e exportação dos dados para arquivos externos.

---

## Arquitetura do Projeto

```
Techlab/
├── negocio/
│   ├── AtivoTI.java                        # Classe abstrata base do domínio
│   ├── Servidor.java                        # Subclasse: IP, SO, RAM
│   ├── EstacaoTrabalho.java                 # Subclasse: departamento, usuário
│   ├── DispositivoRede.java                 # Subclasse: número de portas
│   └── ChamadoSuporte.java                  # Entidade de suporte; implementa INotificavel
│
├── interfaces/
│   ├── IConexaoBD.java                      # Contrato de conexão ao banco
│   ├── IPersistencia.java                   # Interface genérica de CRUD: IPersistencia<T>
│   └── INotificavel.java                    # Contrato de notificação
│
├── dao/
│   ├── AtivoDAO.java                        # Implementação de IPersistencia<AtivoTI>
│   └── ChamadoDAO.java                      # Implementação de IPersistencia<ChamadoSuporte>
│
├── db/
│   └── ConexaoBanco.java                    # Implementação de IConexaoBD; DDL automático
│
├── gerenciador/
│   ├── GerenciadorAtivos.java               # Operações em memória sobre List<AtivoTI>
│   └── GerenciadorChamados.java             # Operações em memória sobre List<ChamadoSuporte>
│
├── arquivo/
│   └── ArquivoExportador.java               # Exportação CSV e JSON via java.io
│
├── excecoes/
│   ├── EquipamentoNaoEncontradoException.java  # Checked — ativo não localizado
│   └── FalhaConexaoBDException.java            # Unchecked — falha de infraestrutura
│
└── Main.java                                # Ponto de entrada; demonstração sequencial completa
```

---

## Conceitos e Padrões Aplicados

| Conceito | Implementação no Projeto |
|---|---|
| Herança | `AtivoTI` como superclasse abstrata; `Servidor`, `EstacaoTrabalho` e `DispositivoRede` como subclasses concretas |
| Polimorfismo | `calcularCustoManutencaoMensal()` com lógica distinta por subclasse; listas de `AtivoTI` operam sobre qualquer subtipo |
| Abstração | Método abstrato força contrato de custo sem implementação na superclasse |
| Interfaces | `IPersistencia<T>` define CRUD genérico; `INotificavel` define contrato de notificação; `IConexaoBD` desacopla acesso ao banco |
| Exceções customizadas | `EquipamentoNaoEncontradoException` (checked) para falha de negócio; `FalhaConexaoBDException` (unchecked) para falha de infraestrutura |
| Coleções e Genéricos | `filtrarPorTipo(Class<T>)` em `GerenciadorAtivos`; operações com `Stream`, `Comparator` e `Collectors` |
| Padrão DAO | Separação completa entre lógica de negócio e acesso a dados; `PreparedStatement` para prevenção de SQL injection |
| JDBC puro | Gerenciamento manual de `Connection`, `PreparedStatement` e `ResultSet`; DDL executado na inicialização |
| Persistência em Arquivos | Exportação manual de CSV e JSON com `BufferedWriter`; escape de campos e serialização sem biblioteca externa |
| Pattern Matching | `instanceof` com binding (`Servidor s`, `EstacaoTrabalho et`) disponível a partir do Java 16 |

---

## Funcionalidades

### Ativos de TI

- CRUD completo via `AtivoDAO`: salvar, buscar por ID, listar todos, atualizar, deletar
- Cálculo de custo mensal de manutenção por subtipo:
  - `Servidor`: `capacidadeRAM * 50.0`
  - `EstacaoTrabalho`: valor fixo de `150.0`
  - `DispositivoRede`: `numeroPortas * 200.0`

### Chamados de Suporte

- Abertura com prioridade (`ALTA`, `MEDIA`, `BAIXA`) e referência obrigatória a um ativo
- Notificação automática no console ao instanciar (`INotificavel.notificar()` chamado no construtor)
- Dois construtores: criação nova (dispara notificação) e reconstituição do banco (sem notificação)

### Gerenciamento em Memória

- `GerenciadorAtivos`: filtro por tipo genérico, filtro por status, ordenação por modelo e por custo, relatório formatado, custo total
- `GerenciadorChamados`: filtro por prioridade, por ativo vinculado, por trecho do título; ordenação por prioridade e por data de abertura

### Exportação de Dados

Geração de quatro arquivos na raiz do projeto ao final de cada execução:

| Arquivo | Formato |
|---|---|
| `ativos.csv` | Campos: id, patrimônio, modelo, tipo, status, detalhe, custo_mensal |
| `ativos.json` | Array de objetos com os mesmos campos |
| `chamados.csv` | Campos: id, título, descrição, prioridade, data_abertura, ativo_patrimônio |
| `chamados.json` | Array de objetos com os mesmos campos |

---

## Modelo de Dados

O banco `techlab.db` é criado automaticamente em SQLite na primeira execução.

```sql
CREATE TABLE IF NOT EXISTS ativos (
    id                 INTEGER PRIMARY KEY AUTOINCREMENT,
    patrimonio         TEXT NOT NULL UNIQUE,
    nome               TEXT NOT NULL,
    categoria          TEXT NOT NULL,
    detalhe_especifico TEXT
);

CREATE TABLE IF NOT EXISTS chamados (
    id             INTEGER PRIMARY KEY AUTOINCREMENT,
    titulo         TEXT NOT NULL,
    descricao      TEXT NOT NULL,
    prioridade     TEXT NOT NULL,
    data_abertura  TEXT NOT NULL,
    ativo_id       INTEGER NOT NULL,
    FOREIGN KEY (ativo_id) REFERENCES ativos(id) ON DELETE CASCADE
);
```

A coluna `detalhe_especifico` armazena os atributos específicos de cada subclasse em formato `pipe-separated`:

| Subtipo | Formato |
|---|---|
| `Servidor` | `ipEstatico\|sistemaOperacional\|capacidadeRAM` |
| `EstacaoTrabalho` | `departamento\|usuarioAlocado` |
| `DispositivoRede` | `numeroPortas` |

---

## Requisitos e Execução

**Pré-requisitos**

- Java 17 ou superior (uso de pattern matching com `instanceof`)
- Driver JDBC SQLite: `sqlite-jdbc-3.36.0.3.jar`

**1. Clone o repositório**

```bash
git clone https://github.com/Dimitrimarchese/TechLab-Inventory.git
cd TechLab-Inventory
```

**2. Baixe o driver SQLite e coloque na raiz do projeto**

```
sqlite-jdbc-3.36.0.3.jar
#URL
https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.36.0.3/sqlite-jdbc-3.36.0.3.jar
```

**3. Crie a pasta de saída**

```bash
mkdir out
```

**4. Compile**

```bash
# Windows
javac -cp "sqlite-jdbc-3.36.0.3.jar" -d out -sourcepath src src/Techlab/Main.java

# Linux / macOS
javac -cp "sqlite-jdbc-3.36.0.3.jar" -d out -sourcepath src src/Techlab/Main.java
```

**5. Execute**

```bash
# Windows
java -cp "out;sqlite-jdbc-3.36.0.3.jar" Techlab.Main

# Linux / macOS
java -cp "out:sqlite-jdbc-3.36.0.3.jar" Techlab.Main
```

---

## Saída Esperada

A execução percorre as seguintes etapas em sequência:

1. Inicialização do banco SQLite e criação das tabelas (idempotente)
2. Persistência de três ativos e três chamados no banco
3. Exibição de relatórios formatados em memória (ativos e chamados)
4. Aplicação de filtros por tipo, prioridade e texto
5. Ordenação por modelo e por custo mensal decrescente
6. Exportação dos quatro arquivos de dados
7. Demonstração de captura de `EquipamentoNaoEncontradoException` com ID inexistente
8. Remoção de um ativo e listagem dos registros restantes

---

## Decisões de Projeto

**Serialização pipe-separated em `detalhe_especifico`**  
Permite armazenar atributos polimórficos distintos por subclasse em uma única coluna, simplificando o schema relacional para o contexto didático. A alternativa de design em produção seria o padrão *Table Per Concrete Class*, com tabelas separadas para `servidores`, `estacoes_trabalho` e `dispositivos_rede`.

**JDBC sem ORM**  
A camada de acesso a dados foi implementada diretamente com JDBC para evidenciar o funcionamento de `PreparedStatement`, `ResultSet` e gerenciamento de ciclo de vida da `Connection`, antes de introduzir abstrações como JPA/Hibernate.

**Exportação sem biblioteca externa**  
A serialização CSV e JSON foi implementada manualmente com `java.io.BufferedWriter` para demonstrar o funcionamento de streams de saída de caracteres, escape de campos e controle de codificação (`UTF-8`), sem dependências além do driver JDBC.

**`FalhaConexaoBDException` como `RuntimeException`**  
Falhas de conexão ao banco representam erros de infraestrutura irrecuperáveis no contexto da aplicação. Modelá-las como unchecked elimina a necessidade de propagação forçada em todos os pontos de chamada, mantendo as assinaturas dos métodos de negócio limpas.

---

## Progressão de Aulas

| Aula | Tema |
|---|---|
| 05 | Herança, polimorfismo e classes abstratas |
| 06 | Interfaces (`INotificavel`, `IPersistencia<T>`, `IConexaoBD`) |
| 07 | Exceções customizadas (checked e unchecked) |
| 08 | Persistência com JDBC e SQLite — padrão DAO, DDL automático, CRUD |
| 09 | Coleções e Genéricos — `GerenciadorAtivos`, `GerenciadorChamados`, Streams |
| 10 | Persistência em Arquivos — exportação CSV e JSON com `java.io` |
