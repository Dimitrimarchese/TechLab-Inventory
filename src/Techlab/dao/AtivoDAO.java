package Techlab.dao;

import Techlab.db.ConexaoBanco;
import Techlab.excecoes.EquipamentoNaoEncontradoException;
import Techlab.interfaces.IConexaoBD;
import Techlab.interfaces.IPersistencia;
import Techlab.negocio.AtivoTI;
import Techlab.negocio.DispositivoRede;
import Techlab.negocio.EstacaoTrabalho;
import Techlab.negocio.Servidor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AtivoDAO implements IPersistencia<AtivoTI> {

    private final IConexaoBD conexaoBD = new ConexaoBanco();

    @Override
    public void salvar(AtivoTI ativo) throws SQLException {
        String sql = "INSERT INTO ativos (patrimonio, nome, categoria, detalhe_especifico) VALUES (?, ?, ?, ?)";

        try (Connection conexao = conexaoBD.obterConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, ativo.getcodigoPatrimonio());
            stmt.setString(2, ativo.getmodelo());
            stmt.setString(3, ativo.getClass().getSimpleName());
            stmt.setString(4, extrairDetalhe(ativo));
            stmt.executeUpdate();

            System.out.println("[LOG DAO] Ativo salvo: " + ativo.getcodigoPatrimonio());
        }
    }

    // FIX: lança EquipamentoNaoEncontradoException diretamente — não embala em SQLException
    @Override
    public AtivoTI buscarPorId(int id) throws SQLException, EquipamentoNaoEncontradoException {
        String sql = "SELECT id, patrimonio, nome, categoria, detalhe_especifico FROM ativos WHERE id = ?";

        try (Connection conexao = conexaoBD.obterConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearResultSetParaObjeto(rs);
                }
            }
        }

        throw new EquipamentoNaoEncontradoException(id);
    }

    @Override
    public List<AtivoTI> listarTodos() throws SQLException {
        List<AtivoTI> lista = new ArrayList<>();
        String sql = "SELECT id, patrimonio, nome, categoria, detalhe_especifico FROM ativos ORDER BY id ASC";

        try (Connection conexao = conexaoBD.obterConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                try {
                    lista.add(mapearResultSetParaObjeto(rs));
                } catch (EquipamentoNaoEncontradoException e) {
                    System.err.println("[WARN DAO] Falha ao mapear ativo: " + e.getMessage());
                }
            }
        }
        return lista;
    }

    @Override
    public void atualizar(AtivoTI ativo) throws SQLException {
        String sql = "UPDATE ativos SET patrimonio = ?, nome = ?, detalhe_especifico = ? WHERE id = ?";

        try (Connection conexao = conexaoBD.obterConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, ativo.getcodigoPatrimonio());
            stmt.setString(2, ativo.getmodelo());
            stmt.setString(3, extrairDetalhe(ativo));
            stmt.setInt(4, ativo.getid());
            stmt.executeUpdate();

            System.out.println("[LOG DAO] Ativo ID " + ativo.getid() + " atualizado.");
        }
    }

    @Override
    public void deletar(int id) throws SQLException {
        String sql = "DELETE FROM ativos WHERE id = ?";

        try (Connection conexao = conexaoBD.obterConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

            System.out.println("[LOG DAO] Ativo ID " + id + " removido.");
        }
    }

    // FIX: Servidor serializa IP|SO|RAM no pipe — sem perda de dados ao recarregar
    private String extrairDetalhe(AtivoTI ativo) {
        if (ativo instanceof Servidor s) {
            return s.getIpEstatico() + "|" + s.getSistemaOperacional() + "|" + s.getCapacidadeRAM();
        } else if (ativo instanceof EstacaoTrabalho et) {
            return et.getDepartamento() + "|" + et.getUsuarioAlocado();
        } else if (ativo instanceof DispositivoRede dr) {
            return String.valueOf(dr.getNumeroPortas());
        }
        return "";
    }

    // FIX: reconstrói Servidor com SO e RAM reais vindos do banco — não mais hard-coded
    private AtivoTI mapearResultSetParaObjeto(ResultSet rs)
            throws SQLException, EquipamentoNaoEncontradoException {

        int id            = rs.getInt("id");
        String patrimonio = rs.getString("patrimonio");
        String modelo     = rs.getString("nome");
        String categoria  = rs.getString("categoria");
        String detalhe    = rs.getString("detalhe_especifico");

        switch (categoria) {
            case "Servidor": {
                String[] partes = detalhe != null ? detalhe.split("\\|", -1) : new String[]{"", "", "0"};
                String ip  = partes.length > 0 ? partes[0] : "";
                String so  = partes.length > 1 ? partes[1] : "";
                int    ram = 0;
                try { ram = partes.length > 2 ? Integer.parseInt(partes[2]) : 0; }
                catch (NumberFormatException ignored) {}
                return new Servidor(id, patrimonio, modelo, "Ativo", null, ip, so, ram);
            }
            case "EstacaoTrabalho": {
                String[] partes = detalhe != null ? detalhe.split("\\|", -1) : new String[]{"", ""};
                String dept    = partes.length > 0 ? partes[0] : "";
                String usuario = partes.length > 1 ? partes[1] : "";
                return new EstacaoTrabalho(id, patrimonio, modelo, "Ativo", null, dept, usuario);
            }
            default: {
                int portas = 0;
                try { portas = Integer.parseInt(detalhe); } catch (NumberFormatException ignored) {}
                return new DispositivoRede(id, patrimonio, modelo, "Ativo", null, portas);
            }
        }
    }
}
