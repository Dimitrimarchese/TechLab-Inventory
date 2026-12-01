package Techlab.gerenciador;

import Techlab.negocio.AtivoTI;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Aula 09 — Coleções e Genéricos.
 * Camada de gerenciamento em memória: carrega uma lista de ativos do DAO
 * e disponibiliza buscas, filtros e ordenações sem tocar no banco a cada operação.
 */
public class GerenciadorAtivos {

    private final List<AtivoTI> ativos;

    public GerenciadorAtivos() {
        this.ativos = new ArrayList<>();
    }

    public GerenciadorAtivos(List<AtivoTI> ativos) {
        this.ativos = new ArrayList<>(ativos);
    }

    // ── Adição / Remoção ─────────────────────────────────────────────────────

    public void adicionar(AtivoTI ativo) {
        ativos.add(ativo);
    }

    public boolean removerPorId(int id) {
        Iterator<AtivoTI> it = ativos.iterator();
        while (it.hasNext()) {
            if (it.next().getid() == id) {
                it.remove();
                return true;
            }
        }
        return false;
    }

    // ── Buscas ───────────────────────────────────────────────────────────────

    public AtivoTI buscarPorId(int id) {
        for (AtivoTI a : ativos) {
            if (a.getid() == id) return a;
        }
        return null;
    }

    public AtivoTI buscarPorPatrimonio(String patrimonio) {
        for (AtivoTI a : ativos) {
            if (a.getcodigoPatrimonio().equalsIgnoreCase(patrimonio)) return a;
        }
        return null;
    }

    // ── Filtros por tipo (Genérico) ───────────────────────────────────────────

    public <T extends AtivoTI> List<T> filtrarPorTipo(Class<T> tipo) {
        List<T> resultado = new ArrayList<>();
        for (AtivoTI a : ativos) {
            if (tipo.isInstance(a)) {
                resultado.add(tipo.cast(a));
            }
        }
        return resultado;
    }

    // ── Filtro por status ─────────────────────────────────────────────────────

    public List<AtivoTI> filtrarPorStatus(String status) {
        return ativos.stream()
                .filter(a -> a.getstatus().equalsIgnoreCase(status))
                .collect(Collectors.toList());
    }

    // ── Ordenação ─────────────────────────────────────────────────────────────

    public List<AtivoTI> listarOrdenadosPorModelo() {
        return ativos.stream()
                .sorted(Comparator.comparing(AtivoTI::getmodelo))
                .collect(Collectors.toList());
    }

    public List<AtivoTI> listarOrdenadosPorCustoDecrescente() {
        return ativos.stream()
                .sorted(Comparator.comparingDouble(AtivoTI::calcularCustoManutencaoMensal).reversed())
                .collect(Collectors.toList());
    }

    // ── Relatório de custo total ──────────────────────────────────────────────

    public double calcularCustoTotalMensal() {
        double total = 0.0;
        for (AtivoTI a : ativos) {
            total += a.calcularCustoManutencaoMensal();
        }
        return total;
    }

    // ── Listagem completa ─────────────────────────────────────────────────────

    public List<AtivoTI> listarTodos() {
        return new ArrayList<>(ativos);
    }

    public int tamanho() {
        return ativos.size();
    }

    // ── Relatório formatado ───────────────────────────────────────────────────

    public void exibirRelatorio() {
        System.out.println("╔══════════════════════════════════════════════╗");
        System.out.println("║      RELATÓRIO DE ATIVOS (em memória)        ║");
        System.out.println("╠══════════════════════════════════════════════╣");
        for (AtivoTI a : listarOrdenadosPorModelo()) {
            System.out.printf("  %s%n", a);
            System.out.printf("    └─ Custo mensal: R$ %.2f%n", a.calcularCustoManutencaoMensal());
        }
        System.out.println("╠══════════════════════════════════════════════╣");
        System.out.printf("║  Total de ativos: %-4d                       ║%n", ativos.size());
        System.out.printf("║  Custo total mensal: R$ %-20.2f  ║%n", calcularCustoTotalMensal());
        System.out.println("╚══════════════════════════════════════════════╝");
    }
}
