TechLab Inventory & Service Desk
Sobre o Projeto
Estrutura do Projeto
Pré-requisitos
Como Compilar e Executar
Funcionalidades Demonstradas
Diagrama de Classes
Tecnologias Utilizadas
Sobre o Projeto
O TechLab Inventory & Service Desk é uma aplicação de gerenciamento de ativos de TI e chamados de suporte desenvolvida em Java puro com persistência em banco de dados SQLite. O projeto foi construído ao longo do semestre na disciplina de Programação Orientada a Objetos da Faculdade SENAC Ceará, evoluindo desde a modelagem em memória até a integração completa com banco de dados relacional.
O que o sistema faz:
• Cadastra e gerencia ativos de TI (Servidores, Estações de Trabalho, Dispositivos de Rede)
• Registra chamados de suporte vinculados a cada equipamento
• Persiste todos os dados em SQLite via padrão DAO
• Exporta relatórios em .csv e .json
• Filtra, busca e ordena ativos e chamados em memória via camada de gerenciamento genérica
Estrutura do Projeto
techlab-inventory-completo/
├── src/
│   └── Techlab/
│       ├── Main.java
│       ├── arquivo/
│       │   └── ArquivoExportador.java
│       ├── dao/
│       │   ├── AtivoDAO.java
│       │   └── ChamadoDAO.java
│       ├── db/
│       │   └── ConexaoBanco.java
│       ├── excecoes/
│       │   ├── EquipamentoNaoEncontradoException.java
│       │   └── FalhaConexaoBDException.java
│       ├── gerenciador/
│       │   ├── GerenciadorAtivos.java
│       │   └── GerenciadorChamados.java
│       ├── interfaces/
│       │   ├── IConexaoBD.java
│       │   ├── INotificavel.java
│       │   └── IPersistencia.java
│       └── negocio/
│           ├── AtivoTI.java
│           ├── ChamadoSuporte.java
│           ├── DispositivoRede.java
│           ├── EstacaoTrabalho.java
│           └── Servidor.java
├── sqlite-jdbc-3.36.0.3.jar
└── techlab.db                ← gerado automaticamente na primeira execução
Pré-requisitos
• Java 17+ (testado com OpenJDK 21)
• sqlite-jdbc-3.36.0.3.jar — baixar e colocar na raiz do projeto
• Nenhuma outra dependência externa
Por que a versão 3.36 e não a mais nova?
As versões 3.44+ do sqlite-jdbc exigem SLF4J como dependência separada. A 3.36.0.3 é totalmente auto-contida e roda com um único JAR.
Como Compilar e Executar
1. Clone o repositório
git clone https://github.com/seu-usuario/techlab-inventory.git
cd techlab-inventory
2. Baixe o driver SQLite e coloque na raiz do projeto:
sqlite-jdbc-3.36.0.3.jar
3. Crie a pasta de saída
mkdir out
4. Compile
# Windows
javac -cp "sqlite-jdbc-3.36.0.3.jar" -d out -sourcepath src src/Techlab/Main.java

# Linux / Mac
javac -cp "sqlite-jdbc-3.36.0.3.jar" -d out -sourcepath src src/Techlab/Main.java
5. Execute
# Windows
java -cp "out;sqlite-jdbc-3.36.0.3.jar" Techlab.Main

# Linux / Mac
java -cp "out:sqlite-jdbc-3.36.0.3.jar" Techlab.Main
O banco techlab.db é criado automaticamente na raiz do projeto na primeira execução.
Funcionalidades Demonstradas
Aulas 01–07 — POO em Memória
Conceito
Implementação
Encapsulamento
AtivoTI com atributos private e getters/setters
Herança
Servidor, EstacaoTrabalho, DispositivoRede estendem AtivoTI
Abstração
Método abstrato calcularCustoManutencaoMensal()
Interfaces
IConexaoBD, INotificavel, IPersistencia<T>
Exceções customizadas
EquipamentoNaoEncontradoException, FalhaConexaoBDException
Sobrecarga
Construtores com e sem id (novo vs. reconstituído do banco)
Aula 09 — Coleções e Genéricos
• GerenciadorAtivos: filtro por tipo genérico <T extends AtivoTI>, por status, busca por id e patrimônio, ordenação por modelo e custo, cálculo de custo total mensal
• GerenciadorChamados: filtro por prioridade, por ativo, por trecho do título, ordenação por prioridade e por data
Aula 10 — Persistência em Arquivos
• ArquivoExportador: exporta ativos e chamados em .csv e .json usando apenas java.io.BufferedWriter — sem dependência externa
• Arquivos gerados: ativos.csv, ativos.json, chamados.csv, chamados.json
Aulas 11–15 — Banco de Dados (SQLite + DAO)
• ConexaoBanco: cria as tabelas ativos e chamados com CREATE TABLE IF NOT EXISTS
• AtivoDAO e ChamadoDAO: CRUD completo com PreparedStatement (proteção contra SQL Injection)
• FK em chamados.ativo_id com ON DELETE CASCADE
• Dados de Servidor serializados com pipe (IP|SO|RAM) para recuperação fiel do banco
Saída no Console
[INFO] Banco 'techlab.db' inicializado — tabelas prontas.
===== SALVANDO ATIVOS =====
[LOG DAO] Ativo salvo: SRV-001
[NOTIFICAÇÃO] [NOVO CHAMADO] ALTA | Servidor offline | Ativo: SRV-001
===== GERENCIADOR DE ATIVOS (Aula 09) =====
  [Servidor] ID=1 | Patrimônio=SRV-001 | ... | IP=192.168.1.10 | SO=Ubuntu Server 22.04 | RAM=64GB
    └─ Custo mensal: R$ 3200,00
===== EXPORTAÇÃO PARA ARQUIVOS (Aula 10) =====
[ARQUIVO] Ativos exportados para: ativos.csv
===== TESTE DE BORDA =====
[EXCEÇÃO CAPTURADA] Equipamento com ID 9999 não foi encontrado.
