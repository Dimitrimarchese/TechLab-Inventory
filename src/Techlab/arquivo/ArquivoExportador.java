package Techlab.arquivo;

import Techlab.negocio.AtivoTI;
import Techlab.negocio.ChamadoSuporte;
import Techlab.negocio.DispositivoRede;
import Techlab.negocio.EstacaoTrabalho;
import Techlab.negocio.Servidor;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Aula 10 — Persistência em Arquivos.
 * Exporta ativos e chamados para .csv e .json usando somente java.io — sem dependência externa.
 */
public class ArquivoExportador {

    // ── CSV ───────────────────────────────────────────────────────────────────

    public void exportarAtivosCsv(List<AtivoTI> ativos, String caminhoArquivo) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(
                new FileWriter(caminhoArquivo, StandardCharsets.UTF_8))) {

            bw.write("id,patrimonio,modelo,tipo,status,detalhe,custo_mensal");
            bw.newLine();

            for (AtivoTI a : ativos) {
                String detalhe = extrairDetalhe(a);
                String linha = String.join(",",
                        String.valueOf(a.getid()),
                        escaparCsv(a.getcodigoPatrimonio()),
                        escaparCsv(a.getmodelo()),
                        a.getClass().getSimpleName(),
                        escaparCsv(a.getstatus()),
                        escaparCsv(detalhe),
                        String.format("%.2f", a.calcularCustoManutencaoMensal())
                );
                bw.write(linha);
                bw.newLine();
            }
        }
        System.out.println("[ARQUIVO] Ativos exportados para: " + caminhoArquivo);
    }

    public void exportarChamadosCsv(List<ChamadoSuporte> chamados, String caminhoArquivo) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(
                new FileWriter(caminhoArquivo, StandardCharsets.UTF_8))) {

            bw.write("id,titulo,descricao,prioridade,data_abertura,ativo_patrimonio");
            bw.newLine();

            for (ChamadoSuporte c : chamados) {
                String patrimonio = c.getAtivoRelacionado() != null
                        ? c.getAtivoRelacionado().getcodigoPatrimonio()
                        : "";
                String linha = String.join(",",
                        String.valueOf(c.getId()),
                        escaparCsv(c.getTitulo()),
                        escaparCsv(c.getDescricao()),
                        c.getPrioridade().name(),
                        c.getDataAbertura().toString(),
                        escaparCsv(patrimonio)
                );
                bw.write(linha);
                bw.newLine();
            }
        }
        System.out.println("[ARQUIVO] Chamados exportados para: " + caminhoArquivo);
    }

    // ── JSON ──────────────────────────────────────────────────────────────────

    public void exportarAtivosJson(List<AtivoTI> ativos, String caminhoArquivo) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(
                new FileWriter(caminhoArquivo, StandardCharsets.UTF_8))) {

            bw.write("[");
            bw.newLine();

            for (int i = 0; i < ativos.size(); i++) {
                AtivoTI a = ativos.get(i);
                bw.write("  {");
                bw.newLine();
                bw.write("    \"id\": " + a.getid() + ",");                                      bw.newLine();
                bw.write("    \"patrimonio\": " + jsonStr(a.getcodigoPatrimonio()) + ",");        bw.newLine();
                bw.write("    \"modelo\": " + jsonStr(a.getmodelo()) + ",");                      bw.newLine();
                bw.write("    \"tipo\": " + jsonStr(a.getClass().getSimpleName()) + ",");         bw.newLine();
                bw.write("    \"status\": " + jsonStr(a.getstatus()) + ",");                      bw.newLine();
                bw.write("    \"detalhe\": " + jsonStr(extrairDetalhe(a)) + ",");                 bw.newLine();
                bw.write("    \"custo_mensal\": " + String.format("%.2f", a.calcularCustoManutencaoMensal())); bw.newLine();
                bw.write("  }" + (i < ativos.size() - 1 ? "," : ""));
                bw.newLine();
            }

            bw.write("]");
        }
        System.out.println("[ARQUIVO] Ativos exportados para: " + caminhoArquivo);
    }

    public void exportarChamadosJson(List<ChamadoSuporte> chamados, String caminhoArquivo) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(
                new FileWriter(caminhoArquivo, StandardCharsets.UTF_8))) {

            bw.write("[");
            bw.newLine();

            for (int i = 0; i < chamados.size(); i++) {
                ChamadoSuporte c = chamados.get(i);
                String patrimonio = c.getAtivoRelacionado() != null
                        ? c.getAtivoRelacionado().getcodigoPatrimonio()
                        : "";
                bw.write("  {");
                bw.newLine();
                bw.write("    \"id\": " + c.getId() + ",");                                   bw.newLine();
                bw.write("    \"titulo\": " + jsonStr(c.getTitulo()) + ",");                   bw.newLine();
                bw.write("    \"descricao\": " + jsonStr(c.getDescricao()) + ",");             bw.newLine();
                bw.write("    \"prioridade\": " + jsonStr(c.getPrioridade().name()) + ",");    bw.newLine();
                bw.write("    \"data_abertura\": " + jsonStr(c.getDataAbertura().toString()) + ","); bw.newLine();
                bw.write("    \"ativo_patrimonio\": " + jsonStr(patrimonio));                  bw.newLine();
                bw.write("  }" + (i < chamados.size() - 1 ? "," : ""));
                bw.newLine();
            }

            bw.write("]");
        }
        System.out.println("[ARQUIVO] Chamados exportados para: " + caminhoArquivo);
    }

    // ── Utilitários internos ──────────────────────────────────────────────────

    private String extrairDetalhe(AtivoTI a) {
        if (a instanceof Servidor s) {
            return "IP=" + s.getIpEstatico() + " SO=" + s.getSistemaOperacional()
                    + " RAM=" + s.getCapacidadeRAM() + "GB";
        } else if (a instanceof EstacaoTrabalho et) {
            return "Dept=" + et.getDepartamento() + " Usuario=" + et.getUsuarioAlocado();
        } else if (a instanceof DispositivoRede dr) {
            return "Portas=" + dr.getNumeroPortas();
        }
        return "";
    }

    // Escapa campo CSV: envolve em aspas duplas se contém vírgula, aspas ou newline
    private String escaparCsv(String valor) {
        if (valor == null) return "";
        if (valor.contains(",") || valor.contains("\"") || valor.contains("\n")) {
            return "\"" + valor.replace("\"", "\"\"") + "\"";
        }
        return valor;
    }

    // Serializa string JSON com escape básico
    private String jsonStr(String valor) {
        if (valor == null) return "null";
        return "\"" + valor
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                + "\"";
    }
}
