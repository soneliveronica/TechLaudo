package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Cliente;
import model.Equipamento;

public class EquipamentoDAO {

    public void inserir(Equipamento eq) throws SQLException {
        String sql = "INSERT INTO equipamentos (tipo, processador, placa_mae, memoria_ram, id_cliente) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, eq.getTipo());
            stmt.setString(2, eq.getProcessador());
            stmt.setString(3, eq.getPlacaMae());
            stmt.setString(4, eq.getMemoriaRam());
            stmt.setInt(5, eq.getCliente().getIdCliente());
            stmt.executeUpdate();
        }
    }

    public void atualizar(Equipamento eq) throws SQLException {
        String sql = "UPDATE equipamentos SET tipo = ?, processador = ?, placa_mae = ?, memoria_ram = ?, id_cliente = ? WHERE id_equipamento = ?";
        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, eq.getTipo());
            stmt.setString(2, eq.getProcessador());
            stmt.setString(3, eq.getPlacaMae());
            stmt.setString(4, eq.getMemoriaRam());
            stmt.setInt(5, eq.getCliente().getIdCliente());
            stmt.setInt(6, eq.getIdEquipamento());
            stmt.executeUpdate();
        }
    }

    public void excluir(int idEquipamento) throws SQLException {
        String sql = "DELETE FROM equipamentos WHERE id_equipamento = ?";
        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idEquipamento);
            stmt.executeUpdate();
        }
    }

    public List<Equipamento> listar(String filtro) throws SQLException {
        List<Equipamento> lista = new ArrayList<>();
        boolean temFiltro = filtro != null && !filtro.trim().isEmpty();
        String sql = "SELECT e.*, c.nome_completo, c.telefone_whatsapp, c.email "
                + "FROM equipamentos e "
                + "INNER JOIN clientes c ON e.id_cliente = c.id_cliente ";
        if (temFiltro) {
            sql += "WHERE c.nome_completo LIKE ? OR e.tipo LIKE ? OR e.processador LIKE ? ";
        }
        sql += "ORDER BY e.id_equipamento";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            if (temFiltro) {
                String termo = "%" + filtro.trim() + "%";
                stmt.setString(1, termo);
                stmt.setString(2, termo);
                stmt.setString(3, termo);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Cliente c = new Cliente(
                            rs.getInt("id_cliente"),
                            rs.getString("nome_completo"),
                            rs.getString("telefone_whatsapp"),
                            rs.getString("email")
                    );
                    lista.add(new Equipamento(
                            rs.getInt("id_equipamento"),
                            rs.getString("tipo"),
                            rs.getString("processador"),
                            rs.getString("placa_mae"),
                            rs.getString("memoria_ram"),
                            c
                    ));
                }
            }
        }
        return lista;
    }

    public boolean possuiOrdensServico(int idEquipamento) throws SQLException {
        String sql = "SELECT COUNT(*) FROM ordens_servico WHERE id_equipamento = ?";
        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idEquipamento);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }
}