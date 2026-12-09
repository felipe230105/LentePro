package com.example.lentepro.dao;

import com.example.lentepro.connection.ConexionBD;
import com.example.lentepro.model.CamaraMV;
import com.example.lentepro.model.EquipoMV;
import com.example.lentepro.model.FocoMV;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ArriendoDao {

    // Lista todos los equipos guardados en la tabla
    public List<EquipoMV> listarTodos() {
        List<EquipoMV> equipos = new ArrayList<>();
        String sql = "SELECT id_equi, id_tp_equi, rut_cli, marca_equi, modelo_equi, " +
                "estado_equi, dias_arriendo_equi, mega_pixeles, tipo_lente, potencia_watts, tipo_luz " +
                "FROM equipo";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                EquipoMV equipo = mapearEquipo(rs);
                if (equipo != null) {
                    equipos.add(equipo);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return equipos;
    }

    // Busca un equipo por su codigo y devuelve null si no existe
    public EquipoMV buscarPorId(String idEquipo) {
        String sql = "SELECT id_equi, id_tp_equi, rut_cli, marca_equi, modelo_equi, " +
                "estado_equi, dias_arriendo_equi, mega_pixeles, tipo_lente, potencia_watts, tipo_luz " +
                "FROM equipo WHERE id_equi = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, idEquipo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearEquipo(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Revisa R2 y guarda un equipo nuevo
    public void insertar(EquipoMV equipo) {
        if (equipo == null) {
            throw new IllegalArgumentException("El equipo no puede ser nulo");
        }

        String sql = "INSERT INTO equipo (id_equi, id_tp_equi, rut_cli, marca_equi, modelo_equi, " +
                "estado_equi, dias_arriendo_equi, mega_pixeles, tipo_lente, potencia_watts, tipo_luz) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = ConexionBD.getConnection()) {
            validarReglasCupo(con, equipo, true);

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, equipo.getId());
                ps.setInt(3, equipo.getRut_cliente());
                ps.setString(4, equipo.getMarca());
                ps.setString(5, equipo.getModelo());
                ps.setString(6, equipo.getEstado());
                ps.setInt(7, equipo.getDiasArriendo());
                rellenarCamposPorTipo(ps, equipo, 2, 8, 9, 10, 11);

                ps.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Revisa R2 y actualiza los datos de un equipo existente
    public void actualizar(EquipoMV equipo) {
        if (equipo == null) {
            throw new IllegalArgumentException("El equipo no puede ser nulo");
        }

        String sql = "UPDATE equipo SET id_tp_equi = ?, rut_cli = ?, marca_equi = ?, modelo_equi = ?, " +
                "estado_equi = ?, dias_arriendo_equi = ?, mega_pixeles = ?, tipo_lente = ?, " +
                "potencia_watts = ?, tipo_luz = ? WHERE id_equi = ?";

        try (Connection con = ConexionBD.getConnection()) {
            validarReglasCupo(con, equipo, false);

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(2, equipo.getRut_cliente());
                ps.setString(3, equipo.getMarca());
                ps.setString(4, equipo.getModelo());
                ps.setString(5, equipo.getEstado());
                ps.setInt(6, equipo.getDiasArriendo());
                rellenarCamposPorTipo(ps, equipo, 1, 7, 8, 9, 10);
                ps.setString(11, equipo.getId());

                int filasAfectadas = ps.executeUpdate();
                if (filasAfectadas == 0) {
                    throw new IllegalStateException("No existe un equipo con el codigo: " + equipo.getId());
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Elimina un equipo de la tabla segun su codigo
    public void eliminar(String idEquipo) {
        String sql = "DELETE FROM equipo WHERE id_equi = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, idEquipo);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Comprueba solo R2: maximo 4 equipos arrendados por cliente si no esta devuelto
    private void validarReglasCupo(Connection con, EquipoMV equipo, boolean esInsercion) throws SQLException {
        String estado = equipo.getEstado() != null ? equipo.getEstado().trim() : "";
        if ("Devuelto".equalsIgnoreCase(estado)) {
            return;
        }

        String idExcluir = esInsercion ? null : equipo.getId();

        int activosCliente = contarActivosCliente(con, equipo.getRut_cliente(), idExcluir);
        if (activosCliente >= 4) {
            throw new IllegalStateException("El cliente ya tiene el maximo de 4 equipos arrendados");
        }
    }

    // Carga los datos propios de camara o foco y deja en null los que no aplican
    private void rellenarCamposPorTipo(PreparedStatement ps, EquipoMV equipo,
                                       int idxTipo, int idxMp, int idxLente,
                                       int idxWatts, int idxLuz) throws SQLException {
        if (equipo instanceof CamaraMV) {
            CamaraMV camara = (CamaraMV) equipo;
            ps.setInt(idxTipo, 1);
            ps.setInt(idxMp, camara.getMegaPixeles());
            ps.setString(idxLente, camara.getTipo_lente());
            ps.setNull(idxWatts, Types.NUMERIC);
            ps.setNull(idxLuz, Types.VARCHAR);
        } else if (equipo instanceof FocoMV) {
            FocoMV foco = (FocoMV) equipo;
            ps.setInt(idxTipo, 2);
            ps.setNull(idxMp, Types.NUMERIC);
            ps.setNull(idxLente, Types.VARCHAR);
            ps.setInt(idxWatts, foco.getPotenciaWatts());
            ps.setString(idxLuz, foco.getTipoLuz());
        } else {
            throw new IllegalArgumentException("Tipo de equipo no soportado " + equipo.getClass().getSimpleName());
        }
    }

    // Crea un objeto CamaraMV o FocoMV con los datos de una fila
    private EquipoMV mapearEquipo(ResultSet rs) throws SQLException {
        int tipo = rs.getInt("id_tp_equi");
        String id = rs.getString("id_equi");
        int rutCli = rs.getInt("rut_cli");
        String marca = rs.getString("marca_equi");
        String modelo = rs.getString("modelo_equi");
        String estado = rs.getString("estado_equi");
        int dias = rs.getInt("dias_arriendo_equi");

        if (tipo == 1) {
            return new CamaraMV(
                    id, marca, modelo, estado, dias, rutCli,
                    rs.getInt("mega_pixeles"),
                    rs.getString("tipo_lente")
            );
        } else if (tipo == 2) {
            return new FocoMV(
                    id, marca, modelo, estado, dias, rutCli,
                    rs.getInt("potencia_watts"),
                    rs.getString("tipo_luz")
            );
        }
        return null;
    }

    // Cuenta cuantos equipos no devueltos tiene el cliente
    private int contarActivosCliente(Connection con, int rutCli, String excluirIdEquipo) throws SQLException {
        String sql = excluirIdEquipo == null
                ? "SELECT COUNT(*) FROM equipo WHERE rut_cli = ? AND estado_equi <> 'Devuelto'"
                : "SELECT COUNT(*) FROM equipo WHERE rut_cli = ? AND estado_equi <> 'Devuelto' AND id_equi <> ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, rutCli);
            if (excluirIdEquipo != null) {
                ps.setString(2, excluirIdEquipo);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }
}