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

    private static final String SQL_ACTUALIZAR_CONSIGNADOR = "UPDATE consignador SET nombre = ?, telefono = ? WHERE rut = ?";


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
                    disco = new CdEstandar(codigo, titulo, artista, anio, condicion, estado, consignador, rs.getInt("cantidad_pistas"),rs.getBoolean("caratula_original"));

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


    @Override
    public List <Consignador> obtenerConsignadores() throws PersistenciaException {
        List<Consignador> consignadores = new ArrayList<>();

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_OBTENER_CONSIGNADORES);
             ResultSet rs = ps.executeQuery()){

            while(rs.next()){
                consignadores.add(new Consignador(rs.getString("rut"), rs.getString("nombre"),rs.getString("telefono")));
            }return consignadores;
        }catch(SQLException | IllegalArgumentException e){
            throw new PersistenciaException("No fue posible obtener los datos del consignador desde la base de datos", e);
        }
    }

    @Override
    public void insertarConsignador(Consignador consignador) throws PersistenciaException {
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR_CONSIGNADOR)){

            ps.setString(1, consignador.getRut());
            ps.setString(2, consignador.getNombre());
            ps.setString(3, consignador.getTelefono());

            if (ps.executeUpdate() != 1){
                throw new PersistenciaException("No se pudo registrar al consignador");
            }

        }catch (SQLException e){
            throw new PersistenciaException("No se pudo registrar al consignador en la base de datos", e);
        }
    }

    @Override
    public void actualizarConsignador(Consignador consignador) throws PersistenciaException {
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR_CONSIGNADOR)) {
            ps.setString(1, consignador.getNombre());
            ps.setString(2, consignador.getTelefono());
            ps.setString(3, consignador.getRut());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar al consignador en la base de datos", e);
        }
    }

    @Override
    public void insertar(Disco disco) throws PersistenciaException {
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR)){asignarParametros(ps,disco);
            if (ps.executeUpdate() !=1){
                throw new PersistenciaException("No se pudo registrar al disco");}
        }catch (SQLException e){
            throw new PersistenciaException("No se pudo registrar al disco en la base de datos", e);
        }
    }

    @Override
    public void actualizar(Disco disco) throws PersistenciaException {

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR)){

            asignarParametros(ps,disco);

            if(ps.executeUpdate() != 1){
                throw new PersistenciaException("No se pudo encontrar el disco a actualizar en la  base de datos");
            }

        }catch (SQLException e){
            throw new PersistenciaException("No se pudo actualizar el disco en la base de datos", e);
        }

    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        if (codigo == null || codigo.isBlank()) {
            throw new PersistenciaException("No se pudo eliminar: código de disco inválido");
        }
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_ELIMINAR)) {

            ps.setString(1, codigo);

            if (ps.executeUpdate() != 1) {
                throw new PersistenciaException("No se pudo encontrar el disco a eliminar en la base de datos");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el disco en la base de datos", e);
        }
    }




    private void asignarParametros(PreparedStatement ps, Disco disco) throws SQLException{

        ps.setString(2, disco.getConsignador().getRut());
        ps.setString(3, disco.getTitulo());
        ps.setString(4, disco.getArtista());
        ps.setInt(5,disco.getAnioEdicion());
        ps.setString(6,disco.getCondicion());
        ps.setString(7,disco.getEstado());

        if (disco instanceof CdEstandar cd){
            ps.setInt(1, TIPO_CD_ESTANDAR);
            ps.setInt(8, cd.getCantidadPistas());
            ps.setBoolean(9, cd.isCaratulaOriginal());
            ps.setNull(10,Types.INTEGER);
            ps.setNull(11,Types.BOOLEAN);
            ps.setNull(12,Types.BOOLEAN);
        }else if (disco instanceof EdicionEspecial especial){
            ps.setInt(1, TIPO_EDICION_ESPECIAL);
            ps.setNull(8,Types.INTEGER);
            ps.setNull(9,Types.BOOLEAN);
            ps.setInt(10,especial.getCantidadCds());
            ps.setBoolean(11,especial.isIncluyeLibreto());
            ps.setNull(12,Types.BOOLEAN);
        }else if (disco instanceof BoxSet box){
            ps.setInt(1, TIPO_BOX_SET);
            ps.setNull(8,Types.INTEGER);
            ps.setNull(9,Types.BOOLEAN);
            ps.setInt(10,box.getCantidadCds());
            ps.setNull(11,Types.BOOLEAN);
            ps.setBoolean(12, box.isNumerado());
        }

        ps.setString(13, disco.getCodigo());


    }

}
