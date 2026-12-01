package Techlab;

import Techlab.arquivo.ArquivoExportador;
import Techlab.dao.AtivoDAO;
import Techlab.dao.ChamadoDAO;
import Techlab.db.ConexaoBanco;
import Techlab.excecoes.EquipamentoNaoEncontradoException;
import Techlab.gerenciador.GerenciadorAtivos;
import Techlab.gerenciador.GerenciadorChamados;
import Techlab.negocio.*;
import Techlab.negocio.ChamadoSuporte.Prioridade;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        ConexaoBanco db = new ConexaoBanco();
        db.inicializarBanco();

        AtivoDAO    ativoDAO    = new AtivoDAO();
        ChamadoDAO  chamadoDAO  = new ChamadoDAO();

        try {

            // ── PERSISTÊNCIA II: CRUD no banco ────────────────────────────────

            System.out.println("\n===== SALVANDO ATIVOS =====");

            Servidor servidor = new Servidor(
                "SRV-001", "Dell PowerEdge R740", "Ativo",
                LocalDateTime.now(), "192.168.1.10", "Ubuntu Server 22.04", 64
            );
            EstacaoTrabalho estacao = new EstacaoTrabalho(
                "EST-002", "Lenovo ThinkPad E14", "Ativo",
                LocalDateTime.now(), "Desenvolvimento", "Carlos Mendes"
            );
            DispositivoRede switch24 = new DispositivoRede(
                "SW-003", "Cisco Catalyst 2960", "Ativo",
                LocalDateTime.now(), 24
            );

            ativoDAO.salvar(servidor);
            ativoDAO.salvar(estacao);
            ativoDAO.salvar(switch24);

            System.out.println("\n===== BUSCANDO ATIVO ID=1 =====");
            AtivoTI encontrado = ativoDAO.buscarPorId(1);
            System.out.println("Encontrado: " + encontrado);

            System.out.println("\n===== ATUALIZANDO ATIVO ID=1 =====");
            encontrado.setmodelo("Dell PowerEdge R840 (atualizado)");
            ativoDAO.atualizar(encontrado);

            // ── SALVANDO CHAMADOS (INotificavel dispara no construtor) ─────────

            System.out.println("\n===== SALVANDO CHAMADOS =====");

            AtivoTI ativoParaChamado = ativoDAO.buscarPorId(1);

            // INotificavel: notificar() é chamado automaticamente no construtor
            ChamadoSuporte chamado1 = new ChamadoSuporte(
                "Servidor offline",
                "Servidor principal não responde ao ping desde 03h00.",
                Prioridade.ALTA,
                ativoParaChamado
            );
            ChamadoSuporte chamado2 = new ChamadoSuporte(
                "Troca de cabo de rede",
                "Switch da sala 03 com porta 12 danificada.",
                Prioridade.BAIXA,
                ativoDAO.buscarPorId(3)
            );
            ChamadoSuporte chamado3 = new ChamadoSuporte(
                "Lentidão no acesso à rede",
                "Estação do setor de Desenvolvimento com latência alta.",
                Prioridade.MEDIA,
                ativoDAO.buscarPorId(2)
            );

            chamadoDAO.salvar(chamado1);
            chamadoDAO.salvar(chamado2);
            chamadoDAO.salvar(chamado3);

            // ── COLEÇÕES E GENÉRICOS: GerenciadorAtivos ───────────────────────

            System.out.println("\n===== GERENCIADOR DE ATIVOS =====");

            List<AtivoTI> todosAtivos = ativoDAO.listarTodos();
            GerenciadorAtivos gerenciadorAtivos = new GerenciadorAtivos(todosAtivos);

            gerenciadorAtivos.exibirRelatorio();

            System.out.println("\n-- Filtro por tipo: apenas Servidores --");
            gerenciadorAtivos.filtrarPorTipo(Servidor.class)
                    .forEach(System.out::println);

            System.out.println("\n-- Filtro por tipo: apenas EstacaoTrabalho --");
            gerenciadorAtivos.filtrarPorTipo(EstacaoTrabalho.class)
                    .forEach(System.out::println);

            System.out.println("\n-- Ordenado por custo (decrescente) --");
            gerenciadorAtivos.listarOrdenadosPorCustoDecrescente()
                    .forEach(a -> System.out.printf("  %s — R$ %.2f%n",
                            a.getcodigoPatrimonio(), a.calcularCustoManutencaoMensal()));

            // ── COLEÇÕES E GENÉRICOS: GerenciadorChamados ────────────────────

            System.out.println("\n===== GERENCIADOR DE CHAMADOS (Aula 09) =====");

            List<ChamadoSuporte> todosChamados = chamadoDAO.listarTodos();
            GerenciadorChamados gerenciadorChamados = new GerenciadorChamados(todosChamados);

            gerenciadorChamados.exibirRelatorio();

            System.out.println("\n-- Filtro: chamados de PRIORIDADE ALTA --");
            gerenciadorChamados.filtrarPorPrioridade(Prioridade.ALTA)
                    .forEach(System.out::println);

            System.out.println("\n-- Busca por título contendo 'rede' --");
            gerenciadorChamados.filtrarPorTituloContem("rede")
                    .forEach(System.out::println);

            // ── PERSISTÊNCIA I: ARQUIVOS (Aula 10) ───────────────────────────

            System.out.println("\n===== EXPORTAÇÃO PARA ARQUIVOS =====");

            ArquivoExportador exportador = new ArquivoExportador();

            exportador.exportarAtivosCsv(gerenciadorAtivos.listarTodos(), "ativos.csv");
            exportador.exportarAtivosJson(gerenciadorAtivos.listarTodos(), "ativos.json");
            exportador.exportarChamadosCsv(gerenciadorChamados.listarTodos(), "chamados.csv");
            exportador.exportarChamadosJson(gerenciadorChamados.listarTodos(), "chamados.json");

            // ── TESTE DE BORDA: EquipamentoNaoEncontradoException ─────────────

            System.out.println("\n===== TESTE DE BORDA: busca por ID inexistente =====");
            try {
                ativoDAO.buscarPorId(9999);
            } catch (EquipamentoNaoEncontradoException e) {
                System.out.println("[EXCEÇÃO CAPTURADA] " + e.getMessage());
                System.out.println("  ID buscado: " + e.getIdBuscado());
            }

            // ── DELETE + LISTAGEM FINAL ───────────────────────────────────────

            System.out.println("\n===== DELETANDO ATIVO ID=3 =====");
            ativoDAO.deletar(3);

            System.out.println("\n===== ATIVOS RESTANTES NO BANCO =====");
            ativoDAO.listarTodos().forEach(System.out::println);

        } catch (SQLException e) {
            System.err.println("[ERRO SQL] " + e.getMessage());
            e.printStackTrace();
        } catch (EquipamentoNaoEncontradoException e) {
            System.err.println("[ERRO] Ativo não encontrado: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("[ERRO IO] Falha na exportação de arquivos: " + e.getMessage());
        }
    }
}
