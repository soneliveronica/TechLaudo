package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Cliente;
import model.Equipamento;
import model.OrdemServico;

public class OrdemServicoDAO {

    public void inserir(OrdemServico os) throws SQLException {
        String sql = "INSERT INTO ordens_servico (data_entrada, servico_contratado, problema_relatado, status_os, id_equipamento) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setDate(1, Date.valueOf(os.getDataEntrada()));
            stmt.setString(2, os.getServicoContratado());
            stmt.setString(3, os.getProblemaRelatado());
            stmt.setString(4, os.getStatusOs());
            stmt.setInt(5, os.getEquipamento().getIdEquipamento());
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    os.setIdOs(keys.getInt(1));
                }
            }
        }
    }

    public void atualizar(OrdemServico os) throws SQLException {
        String sql = "UPDATE ordens_servico SET data_entrada = ?, servico_contratado = ?, problema_relatado = ?, status_os = ?, id_equipamento = ? WHERE id_os = ?";
        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(os.getDataEntrada()));
            stmt.setString(2, os.getServicoContratado());
            stmt.setString(3, os.getProblemaRelatado());
            stmt.setString(4, os.getStatusOs());
            stmt.setInt(5, os.getEquipamento().getIdEquipamento());
            stmt.setInt(6, os.getIdOs());
            stmt.executeUpdate();
        }
    }

    public void excluir(int idOs) throws SQLException {
        String sql = "DELETE FROM ordens_servico WHERE id_os = ?";
        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idOs);
            stmt.executeUpdate();
        }
    }

    public List<OrdemServico> listar(String filtroStatus) throws SQLException {
        List<OrdemServico> lista = new ArrayList<>();
        boolean filtrar = filtroStatus != null && !filtroStatus.equalsIgnoreCase("Todas");

        String sql = "SELECT o.*, e.tipo, e.processador, e.placa_mae, e.memoria_ram, e.id_cliente, "
                + "c.nome_completo, c.telefone_whatsapp, c.email "
                + "FROM ordens_servico o "
                + "INNER JOIN equipamentos e ON o.id_equipamento = e.id_equipamento "
                + "INNER JOIN clientes c ON e.id_cliente = c.id_cliente ";
        if (filtrar) {
            sql += "WHERE o.status_os = ? ";
        }
        sql += "ORDER BY o.id_os";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            if (filtrar) {
                stmt.setString(1, filtroStatus);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Cliente c = new Cliente(
                            rs.getInt("id_cliente"),
                            rs.getString("nome_completo"),
                            rs.getString("telefone_whatsapp"),
                            rs.getString("email")
                    );
                    Equipamento eq = new Equipamento(
                            rs.getInt("id_equipamento"),
                            rs.getString("tipo"),
                            rs.getString("processador"),
                            rs.getString("placa_mae"),
                            rs.getString("memoria_ram"),
                            c
                    );
                    lista.add(new OrdemServico(
                            rs.getInt("id_os"),
                            rs.getDate("data_entrada").toLocalDate(),
                            rs.getString("servico_contratado"),
                            rs.getString("problema_relatado"),
                            rs.getString("status_os"),
                            eq
                    ));
                }
            }
        }
        return lista;
    }

    public int contarPorStatus(String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM ordens_servico WHERE status_os = ?";
        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }
}