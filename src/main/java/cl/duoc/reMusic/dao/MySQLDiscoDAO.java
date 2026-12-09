package cl.duoc.reMusic.dao;

import cl.duoc.reMusic.model.*;
import cl.duoc.reMusic.conexion.ConexionBD;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Types;

public class MySQLDiscoDAO implements DiscoDAO {

    private static final int TIPO_CD_ESTANDAR=1;
    private static final int TIPO_EDICION_ESPECIAL=2;
    private static final int TIPO_BOX_SET=3;

    private static final String SQL_OBTENER_TODO = """
            SELECT d.codigo, d.id_tipo, d.titulo, d.artista, d.anio_edicion, d.condicion, d.estado,
                   d.cantidad_pistas, d.caratula_original, d.cantidad_cds, d.incluye_libreto, d.numerado,
                   c.rut, c.nombre, c.telefono
            FROM disco d JOIN consignador c  ON c.rut = d.rut_consignador ORDER BY d.codigo
            """;

    private static final String SQL_INSERTAR = """
            INSERT INTO disco (id_tipo, rut_consignador, titulo, artista, anio_edicion, condicion,
            estado, cantidad_pistas, caratula_original,  cantidad_cds, incluye_libreto, numerado, codigo)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String SQL_ACTUALIZAR = """
            UPDATE disco 
                SET id_tipo = ?, rut_consignador = ?, titulo = ?, artista = ?, anio_edicion = ?,
                condicion = ?, estado = ?, cantidad_pistas = ?, caratula_original = ?, cantidad_cds = ?,
                 incluye_libreto = ?, numerado = ?
            WHERE codigo = ?     
            """;

    private static final String SQL_ELIMINAR = "DELETE FROM disco WHERE codigo = ?";

    private static final String SQL_OBTENER_CONSIGNADORES ="SELECT rut, nombre, telefono FROM consignador ORDER BY nombre";

    private static final String SQL_INSERTAR_CONSIGNADOR = "INSERT INTO consignador (rut,nombre,telefono) VALUES (?, ?, ?)";

    @Override
    public List<Disco> obtenerTodos() throws PersistenciaException {
        List<Disco> discos = new ArrayList<>();

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_OBTENER_TODO);
             ResultSet rs = ps.executeQuery()){

            while(rs.next()){
                Consignador consignador = new Consignador(rs.getString("rut"), rs.getString("nombre"), rs.getString("telefono"));

                String codigo= rs.getString("codigo");
                String titulo = rs.getString("titulo");
                String artista = rs.getString("artista");
                int anio = rs.getInt("anio_edicion");
                String condicion = rs.getString("condicion");
                String estado = rs.getString("estado");
                int idTipo = rs.getInt("id_tipo");

                Disco disco;

                if (idTipo==TIPO_CD_ESTANDAR){
                    disco = new CdEstandar(codigo, titulo, artista, anio, condicion, estado, consignador, rs.getInt("cantidad_cds"),rs.getBoolean("caratula_original"));

                }else if (idTipo==TIPO_EDICION_ESPECIAL){
                    disco = new EdicionEspecial(codigo, titulo, artista, anio, condicion, estado, consignador,
                            rs.getInt("cantidad_cds"),rs.getBoolean("incluye_libreto"));
                }else if (idTipo==TIPO_BOX_SET){
                    disco = new BoxSet(codigo, titulo, artista, anio, condicion, estado, consignador,
                            rs.getInt("cantidad_cds"), rs.getBoolean("numerado"));
                }else {
                    throw new SQLException("Tipo de disco desconocido: " + idTipo);
                }
                discos.add(disco);
            }
            return discos;
        }catch(SQLException | IllegalArgumentException e){
            throw new PersistenciaException("No fue posible obtener los discos desde la base de datos", e);
        }
    }

}
