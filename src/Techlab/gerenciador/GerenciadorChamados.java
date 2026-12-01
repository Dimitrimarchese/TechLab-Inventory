package Techlab.gerenciador;

import Techlab.negocio.ChamadoSuporte;
import Techlab.negocio.ChamadoSuporte.Prioridade;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Aula 09 — Coleções e Genéricos.
 * Gerencia chamados em memória — filtros, buscas e ordenações
 * sem round-trips ao banco a cada consulta.
 */
public class GerenciadorChamados {

    private final List<ChamadoSuporte> chamados;

    public GerenciadorChamados() {
        this.chamados = new ArrayList<>();
    }

    public GerenciadorChamados(List<ChamadoSuporte> chamados) {
        this.chamados = new ArrayList<>(chamados);
    }

    // ── Adição / Remoção ─────────────────────────────────────────────────────

    public void adicionar(ChamadoSuporte chamado) {
        chamados.add(chamado);
    }

    public boolean removerPorId(int id) {
        Iterator<ChamadoSuporte> it = chamados.iterator();
        while (it.hasNext()) {
            if (it.next().getId() == id) {
                it.remove();
                return true;
            }
        }
        return false;
    }

    // ── Buscas ───────────────────────────────────────────────────────────────

    public ChamadoSuporte buscarPorId(int id) {
        for (ChamadoSuporte c : chamados) {
            if (c.getId() == id) return c;
        }
        return null;
    }

    // ── Filtros ───────────────────────────────────────────────────────────────

    public List<ChamadoSuporte> filtrarPorPrioridade(Prioridade prioridade) {
        return chamados.stream()
                .filter(c -> c.getPrioridade() == prioridade)
                .collect(Collectors.toList());
    }

    public List<ChamadoSuporte> filtrarPorAtivoId(int ativoId) {
        return chamados.stream()
                .filter(c -> c.getAtivoRelacionado() != null
                          && c.getAtivoRelacionado().getid() == ativoId)
                .collect(Collectors.toList());
    }

    public List<ChamadoSuporte> filtrarPorTituloContem(String trecho) {
        String lower = trecho.toLowerCase();
        return chamados.stream()
                .filter(c -> c.getTitulo().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    // ── Ordenação ─────────────────────────────────────────────────────────────

    public List<ChamadoSuporte> listarOrdenadosPorPrioridade() {
        return chamados.stream()
                .sorted(Comparator.comparing(ChamadoSuporte::getPrioridade).reversed())
                .collect(Collectors.toList());
    }

    public List<ChamadoSuporte> listarOrdenadosPorData() {
        return chamados.stream()
                .sorted(Comparator.comparing(ChamadoSuporte::getDataAbertura))
                .collect(Collectors.toList());
    }

    // ── Listagem ──────────────────────────────────────────────────────────────

    public List<ChamadoSuporte> listarTodos() {
        return new ArrayList<>(chamados);
    }

    public int tamanho() {
        return chamados.size();
    }

    // ── Relatório formatado ───────────────────────────────────────────────────

    public void exibirRelatorio() {
        System.out.println("╔══════════════════════════════════════════════╗");
        System.out.println("║      RELATÓRIO DE CHAMADOS (em memória)      ║");
        System.out.println("╠══════════════════════════════════════════════╣");
        for (ChamadoSuporte c : listarOrdenadosPorPrioridade()) {
            System.out.printf("  %s%n", c);
        }
        System.out.println("╠══════════════════════════════════════════════╣");
        long alta  = filtrarPorPrioridade(Prioridade.ALTA).size();
        long media = filtrarPorPrioridade(Prioridade.MEDIA).size();
        long baixa = filtrarPorPrioridade(Prioridade.BAIXA).size();
        System.out.printf("║  ALTA: %-3d  MEDIA: %-3d  BAIXA: %-3d          ║%n", alta, media, baixa);
        System.out.printf("║  Total de chamados: %-4d                      ║%n", chamados.size());
        System.out.println("╚══════════════════════════════════════════════╝");
    }
}
