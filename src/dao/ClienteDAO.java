package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Cliente;

public class ClienteDAO {

    public void inserir(Cliente c) throws SQLException {
        String sql = "INSERT INTO clientes (nome_completo, telefone_whatsapp, email) VALUES (?, ?, ?)";
        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, c.getNomeCompleto());
            stmt.setString(2, c.getTelefoneWhatsapp());
            stmt.setString(3, c.getEmail());
            stmt.executeUpdate();
        }
    }

    public void atualizar(Cliente c) throws SQLException {
        String sql = "UPDATE clientes SET nome_completo = ?, telefone_whatsapp = ?, email = ? WHERE id_cliente = ?";
        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, c.getNomeCompleto());
            stmt.setString(2, c.getTelefoneWhatsapp());
            stmt.setString(3, c.getEmail());
            stmt.setInt(4, c.getIdCliente());
            stmt.executeUpdate();
        }
    }

    public void excluir(int idCliente) throws SQLException {
        String sql = "DELETE FROM clientes WHERE id_cliente = ?";
        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idCliente);
            stmt.executeUpdate();
        }
    }

    public List<Cliente> listar(String filtro) throws SQLException {
        List<Cliente> lista = new ArrayList<>();
        boolean temFiltro = filtro != null && !filtro.trim().isEmpty();
        String sql = temFiltro
                ? "SELECT * FROM clientes WHERE nome_completo LIKE ? OR telefone_whatsapp LIKE ? ORDER BY id_cliente"
                : "SELECT * FROM clientes ORDER BY id_cliente";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            if (temFiltro) {
                String termo = "%" + filtro.trim() + "%";
                stmt.setString(1, termo);
                stmt.setString(2, termo);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Cliente(
                            rs.getInt("id_cliente"),
                            rs.getString("nome_completo"),
                            rs.getString("telefone_whatsapp"),
                            rs.getString("email")
                    ));
                }
            }
        }
        return lista;
    }

    public boolean possuiEquipamentos(int idCliente) throws SQLException {
        String sql = "SELECT COUNT(*) FROM equipamentos WHERE id_cliente = ?";
        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idCliente);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }
}