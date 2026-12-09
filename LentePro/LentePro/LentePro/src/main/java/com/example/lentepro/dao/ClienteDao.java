package com.example.lentepro.dao;

import com.example.lentepro.connection.ConexionBD;
import com.example.lentepro.model.ClienteMV;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDao {

    public List<ClienteMV> listarTodos() {
        List<ClienteMV> lista = new ArrayList<>();
        String sql = "SELECT rut_cli, dv_cli, nombre_cli, ap_pa_cli, ap_ma_cli, celular_cli FROM cliente";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new ClienteMV(
                        rs.getString("nombre_cli"),
                        rs.getString("ap_pa_cli"),
                        rs.getString("ap_ma_cli"),
                        rs.getString("dv_cli"),
                        rs.getInt("rut_cli"),
                        rs.getInt("celular_cli")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public ClienteMV buscarPorRut(int rut) {
        String sql = "SELECT rut_cli, dv_cli, nombre_cli, ap_pa_cli, ap_ma_cli, celular_cli FROM cliente WHERE rut_cli = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new ClienteMV(
                            rs.getString("nombre_cli"),
                            rs.getString("ap_pa_cli"),
                            rs.getString("ap_ma_cli"),
                            rs.getString("dv_cli"),
                            rs.getInt("rut_cli"),
                            rs.getInt("celular_cli")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void guardarOActualizar(ClienteMV cliente) throws SQLException {
        ClienteMV existente = buscarPorRut(cliente.getRut());
        if (existente == null) {
            String sql = "INSERT INTO cliente (rut_cli, dv_cli, nombre_cli, ap_pa_cli, ap_ma_cli, celular_cli) VALUES (?, ?, ?, ?, ?, ?)";
            try (Connection con = ConexionBD.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, cliente.getRut());
                ps.setString(2, cliente.getDv().toUpperCase());
                ps.setString(3, cliente.getNombre());
                ps.setString(4, cliente.getApellidoPaterno());
                ps.setString(5, cliente.getApellidoMaterno());
                ps.setInt(6, cliente.getFono());
                ps.executeUpdate();
            }
        } else {
            String sql = "UPDATE cliente SET dv_cli = ?, nombre_cli = ?, ap_pa_cli = ?, ap_ma_cli = ?, celular_cli = ? WHERE rut_cli = ?";
            try (Connection con = ConexionBD.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, cliente.getDv().toUpperCase());
                ps.setString(2, cliente.getNombre());
                ps.setString(3, cliente.getApellidoPaterno());
                ps.setString(4, cliente.getApellidoMaterno());
                ps.setInt(5, cliente.getFono());
                ps.setInt(6, cliente.getRut());
                ps.executeUpdate();
            }
        }
    }
}