package com.example.integracion;

import com.example.config.DatabaseConfig;
import com.example.dao.JdbcUsuarioDao;
import com.example.excepcion.EmailDuplicadoException;
import com.example.excepcion.UsuarioNoEncontradoException;
import com.example.modelo.Usuario;
import com.example.servicio.UsuarioServicio;
import org.dbunit.DBTestCase;
import org.dbunit.IDatabaseTester;
import org.dbunit.JdbcDatabaseTester;
import org.dbunit.database.IDatabaseConnection;
import org.dbunit.dataset.IDataSet;
import org.dbunit.dataset.ITable;
import org.dbunit.dataset.xml.FlatXmlDataSetBuilder;
import org.dbunit.ext.mysql.MySqlDataTypeFactory;
import org.dbunit.ext.mysql.MySqlMetadataHandler;
import org.dbunit.operation.DatabaseOperation;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Pruebas de integracion de {@link UsuarioServicio} con MySQL usando DbUnit y {@link DBTestCase}.
 * Carga el dataset {@code /datasets/usuarios.xml} antes de cada prueba mediante {@code CLEAN_INSERT}.
 */
public class UsuarioServicioIT extends DBTestCase {

    private static final String DATASET_PATH = "/datasets/usuarios.xml";

    private final DatabaseConfig dbConfig;
    private UsuarioServicio usuarioServicio;

    public UsuarioServicioIT(String name) {
        super(name);
        this.dbConfig = DatabaseConfig.forDatabase("usuarios_test_db");
    }

    @Override
    protected void setUp() throws Exception {
        asegurarEsquemaYTabla();
        super.setUp();
        this.usuarioServicio = new UsuarioServicio(new JdbcUsuarioDao(dbConfig));
    }

    @Override
    protected IDatabaseTester newDatabaseTester() throws Exception {
        String schema = extraerNombreBaseDatos(dbConfig.url());
        return new JdbcDatabaseTester(
                "com.mysql.cj.jdbc.Driver",
                dbConfig.url(),
                dbConfig.user(),
                dbConfig.password(),
                schema
        );
    }

    @Override
    protected void setUpDatabaseConfig(org.dbunit.database.DatabaseConfig config) {
        config.setProperty(org.dbunit.database.DatabaseConfig.PROPERTY_DATATYPE_FACTORY, new MySqlDataTypeFactory());
        config.setProperty(org.dbunit.database.DatabaseConfig.PROPERTY_METADATA_HANDLER, new MySqlMetadataHandler());
    }

    @Override
    protected IDataSet getDataSet() throws Exception {
        InputStream resource = getClass().getResourceAsStream(DATASET_PATH);
        assertThat(resource)
                .as("No se encontro el dataset DbUnit en " + DATASET_PATH)
                .isNotNull();
        return new FlatXmlDataSetBuilder()
                .setColumnSensing(true)
                .build(resource);
    }

    @Override
    protected DatabaseOperation getSetUpOperation() {
        return DatabaseOperation.CLEAN_INSERT;
    }

    @Override
    protected DatabaseOperation getTearDownOperation() {
        return DatabaseOperation.DELETE_ALL;
    }

    public void testCrearUsuario() throws Exception {
        Usuario creado = usuarioServicio.crear("  Sofia Gomez  ", "  SOFIA@EXAMPLE.COM ", "clave789");

        assertThat(creado.getId()).isNotNull().isPositive();
        assertThat(creado.getNombre()).isEqualTo("Sofia Gomez");
        assertThat(creado.getEmail()).isEqualTo("sofia@example.com");
        assertThat(creado.getPassword()).isEqualTo("clave789");
        assertThat(creado.isActivo()).isTrue();

        ITable tablaUsuarios = obtenerTablaUsuarios();
        assertThat(tablaUsuarios.getRowCount()).isEqualTo(3);
        assertThat(tablaUsuarios.getValue(2, "nombre")).isEqualTo("Sofia Gomez");
        assertThat(tablaUsuarios.getValue(2, "email")).isEqualTo("sofia@example.com");
        assertThat(tablaUsuarios.getValue(2, "password")).isEqualTo("clave789");
    }

    public void testCrearConEmailDuplicado() throws Exception {
        assertThatThrownBy(() -> usuarioServicio.crear("Otra Ana", "ANA@example.com", "clave999"))
                .isInstanceOf(EmailDuplicadoException.class)
                .hasMessageContaining("ana@example.com");

        assertThat(obtenerTablaUsuarios().getRowCount()).isEqualTo(2);
    }

    public void testBuscarPorIdYEmail() {
        Usuario ana = usuarioServicio.buscarPorId(1L);
        assertThat(ana.getNombre()).isEqualTo("Ana Lopez");
        assertThat(ana.getEmail()).isEqualTo("ana@example.com");
        assertThat(ana.getPassword()).isEqualTo("clave123");
        assertThat(ana.isActivo()).isTrue();

        Usuario luis = usuarioServicio.buscarPorEmail("  LUIS@EXAMPLE.COM ");
        assertThat(luis.getId()).isEqualTo(2L);

        assertThatThrownBy(() -> usuarioServicio.buscarPorId(999L))
                .isInstanceOf(UsuarioNoEncontradoException.class)
                .hasMessageContaining("999");

        assertThatThrownBy(() -> usuarioServicio.buscarPorEmail("noexiste@example.com"))
                .isInstanceOf(UsuarioNoEncontradoException.class);
    }

    public void testBuscarTodos() {
        List<Usuario> todos = usuarioServicio.buscarTodos();

        assertThat(todos)
                .extracting(Usuario::getNombre)
                .containsExactly("Ana Lopez", "Luis Perez");
    }

    public void testActualizarPassword() throws Exception {
        Usuario actualizado = usuarioServicio.actualizarPassword(1L, "nuevoPassword2026");

        assertThat(actualizado.getId()).isEqualTo(1L);
        assertThat(actualizado.getPassword()).isEqualTo("nuevoPassword2026");

        ITable tablaUsuarios = obtenerTablaUsuarios();
        assertThat(tablaUsuarios.getValue(0, "password")).isEqualTo("nuevoPassword2026");
    }

    public void testBorrarUsuario() throws Exception {
        usuarioServicio.borrar(2L);

        assertThat(usuarioServicio.buscarTodos())
                .extracting(Usuario::getId)
                .containsExactly(1L);
        assertThat(obtenerTablaUsuarios().getRowCount()).isEqualTo(1);
    }

    private ITable obtenerTablaUsuarios() throws Exception {
        IDatabaseConnection connection = getConnection();
        try {
            return connection.createDataSet().getTable("usuarios");
        } finally {
            connection.close();
        }
    }

    private void asegurarEsquemaYTabla() throws SQLException {
        String url = dbConfig.url();
        String dbName = extraerNombreBaseDatos(url);
        if (dbName != null) {
            int pathStart = url.indexOf('/', url.indexOf("://") + 3);
            int queryStart = url.indexOf('?', pathStart);
            String query = queryStart >= 0 ? url.substring(queryStart) : "";
            String serverUrl = url.substring(0, pathStart + 1) + query;

            try (Connection conn = DriverManager.getConnection(serverUrl, dbConfig.user(), dbConfig.password());
                 Statement stmt = conn.createStatement()) {
                stmt.execute("CREATE DATABASE IF NOT EXISTS `" + dbName + "` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
            }
        }
        new JdbcUsuarioDao(dbConfig).inicializarTabla();
    }

    private static String extraerNombreBaseDatos(String url) {
        int schemeEnd = url.indexOf("://");
        int pathStart = schemeEnd >= 0 ? url.indexOf('/', schemeEnd + 3) : -1;
        if (pathStart < 0) {
            return null;
        }
        int queryStart = url.indexOf('?', pathStart);
        String dbName = (queryStart >= 0 ? url.substring(pathStart + 1, queryStart) : url.substring(pathStart + 1)).trim();
        return dbName.isEmpty() ? null : dbName;
    }
}
