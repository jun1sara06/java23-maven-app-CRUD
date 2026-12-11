package com.example.integracion;

import com.example.config.DatabaseConfig;
import com.example.dao.JdbcUsuarioDao;
import com.example.modelo.Usuario;
import com.example.servicio.UsuarioServicio;
import org.dbunit.Assertion;
import org.dbunit.DBTestCase;
import org.dbunit.IDatabaseTester;
import org.dbunit.JdbcDatabaseTester;
import org.dbunit.database.IDatabaseConnection;
import org.dbunit.dataset.IDataSet;
import org.dbunit.dataset.ITable;
import org.dbunit.dataset.filter.DefaultColumnFilter;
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

public class UsuarioServicioIT extends DBTestCase {

    private static final String DATASET_INICIAL = "/datasets/usuarios.xml";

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
                schema);
    }

    @Override
    protected void setUpDatabaseConfig(org.dbunit.database.DatabaseConfig config) {
        config.setProperty(org.dbunit.database.DatabaseConfig.PROPERTY_DATATYPE_FACTORY, new MySqlDataTypeFactory());
        config.setProperty(org.dbunit.database.DatabaseConfig.PROPERTY_METADATA_HANDLER, new MySqlMetadataHandler());
    }

    @Override
    protected IDataSet getDataSet() throws Exception {
        return cargarXmlDataSet(DATASET_INICIAL);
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
        usuarioServicio.crear("Sofia Gomez", "sofia@example.com", "clave789");

        ITable tablaEsperada = cargarXmlDataSet("/datasets/usuarios-esperado-crear.xml").getTable("usuarios");
        ITable tablaActual = obtenerTablaUsuariosSinColumnasExtra(new String[] { "id", "creado_en", "actualizado_en" });

        Assertion.assertEquals(tablaEsperada, tablaActual);
    }

    public void testBorrarUsuario() throws Exception {
        usuarioServicio.borrar(2L);

        ITable tablaEsperada = cargarXmlDataSet("/datasets/usuarios-esperado-borrar.xml").getTable("usuarios");
        ITable tablaActual = obtenerTablaUsuariosSinColumnasExtra(new String[] { "creado_en", "actualizado_en" });

        Assertion.assertEquals(tablaEsperada, tablaActual);
    }

    public void testActualizarPassword() throws Exception {
        usuarioServicio.actualizarPassword(1L, "nuevoPassword2026");

        ITable tablaEsperada = cargarXmlDataSet("/datasets/usuarios-esperado-actualizar-password.xml")
                .getTable("usuarios");
        ITable tablaActual = obtenerTablaUsuariosSinColumnasExtra(new String[] { "creado_en", "actualizado_en" });

        Assertion.assertEquals(tablaEsperada, tablaActual);
    }

    public void testBuscarPorEmail() throws Exception {
        Usuario encontrado = usuarioServicio.buscarPorEmail("ana@example.com");

        ITable tablaEsperada = cargarXmlDataSet(DATASET_INICIAL).getTable("usuarios");
        ITable tablaActual = obtenerTablaUsuariosSinColumnasExtra(new String[] { "creado_en", "actualizado_en" });

        Assertion.assertEquals(tablaEsperada, tablaActual);
        assertEquals(tablaEsperada.getValue(0, "email").toString(), encontrado.getEmail());
    }

    public void testBuscarTodos() throws Exception {
        List<Usuario> todos = usuarioServicio.buscarTodos();

        ITable tablaEsperada = cargarXmlDataSet(DATASET_INICIAL).getTable("usuarios");
        ITable tablaActual = obtenerTablaUsuariosSinColumnasExtra(new String[] { "creado_en", "actualizado_en" });

        Assertion.assertEquals(tablaEsperada, tablaActual);
        assertEquals(tablaEsperada.getRowCount(), todos.size());
    }

    private IDataSet cargarXmlDataSet(String ruta) throws Exception {
        InputStream resource = getClass().getResourceAsStream(ruta);
        assertNotNull("No se encontro el archivo XML: " + ruta, resource);
        return new FlatXmlDataSetBuilder()
                .setColumnSensing(true)
                .build(resource);
    }

    private ITable obtenerTablaUsuariosSinColumnasExtra(String[] columnasIgnoradas) throws Exception {
        IDatabaseConnection connection = getConnection();
        try {
            ITable tablaCompleta = connection.createDataSet().getTable("usuarios");
            return DefaultColumnFilter.excludedColumnsTable(tablaCompleta, columnasIgnoradas);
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
                stmt.execute("CREATE DATABASE IF NOT EXISTS `" + dbName
                        + "` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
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
        String dbName = (queryStart >= 0 ? url.substring(pathStart + 1, queryStart) : url.substring(pathStart + 1))
                .trim();
        return dbName.isEmpty() ? null : dbName;
    }
}
