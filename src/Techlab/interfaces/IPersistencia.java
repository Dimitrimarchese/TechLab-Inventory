package Techlab.interfaces;

import Techlab.excecoes.EquipamentoNaoEncontradoException;

import java.sql.SQLException;
import java.util.List;

public interface IPersistencia<T> {
    void salvar(T objeto) throws SQLException;
    T buscarPorId(int id) throws SQLException, EquipamentoNaoEncontradoException;
    List<T> listarTodos() throws SQLException;
    void atualizar(T objeto) throws SQLException;
    void deletar(int id) throws SQLException;
}
