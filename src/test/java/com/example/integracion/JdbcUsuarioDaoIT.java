package com.example.integracion;

import com.example.config.DatabaseConfig;
import com.example.dao.JdbcUsuarioDao;
import com.example.excepcion.EmailDuplicadoException;
import com.example.excepcion.UsuarioNoEncontradoException;
import com.example.modelo.Usuario;
import com.example.servicio.UsuarioServicio;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Pruebas de integracion contra MySQL real (ejecutadas por Failsafe con {@code mvn verify}).
 * Usa la base de datos {@code usuarios_test_db} (configurable con DB_URL, DB_USER y DB_PASSWORD).
 */
@DisplayName("Pruebas de integracion de JdbcUsuarioDao con MySQL")
class JdbcUsuarioDaoIT {

    private static DatabaseConfig config;
    private static JdbcUsuarioDao dao;

    @BeforeAll
    static void initDatabase() throws SQLException {
        config = DatabaseConfig.forDatabase("usuarios_test_db");
        asegurarBaseDeDatosDePruebas(config);
        dao = new JdbcUsuarioDao(config);
        dao.inicializarTabla();
    }

    @BeforeEach
    void limpiarTabla() throws SQLException {
        try (Connection conn = config.openConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("TRUNCATE TABLE usuarios");
        }
    }

    @Test
    @DisplayName("Debe insertar con ID autogenerado en MySQL y recuperar por ID")
    void guardarYBuscarPorId() {
        Usuario guardado = dao.save(new Usuario("Ana Lopez", "ana@example.com", "clave123"));

        assertThat(guardado.getId()).isEqualTo(1L);
        assertThat(guardado.getPassword()).isEqualTo("clave123");
        assertThat(dao.findById(1L)).contains(guardado);
    }

    @Test
    @DisplayName("findByEmail debe encontrar coincidencia ignorando mayusculas y espacios")
    void findByEmailCaseInsensitive() {
        Usuario guardado = dao.save(new Usuario("Ana Lopez", "ana@example.com", "clave123"));

        assertThat(dao.findByEmail("  ANA@EXAMPLE.COM ")).contains(guardado);
        assertThat(dao.findByEmail("noexiste@example.com")).isEmpty();
    }

    @Test
    @DisplayName("Debe actualizar un registro existente y listar todos ordenados por ID")
    void actualizarYListarOrdenados() {
        Usuario u1 = dao.save(new Usuario("Ana", "ana@example.com", "clave123"));
        Usuario u2 = dao.save(new Usuario("Luis", "luis@example.com", "clave456"));

        u1.setNombre("Ana Maria");
        u1.setPassword("nuevaClave");
        u1.setActivo(false);
        Usuario actualizado = dao.save(u1);

        assertThat(dao.findAll()).containsExactly(actualizado, u2);
    }

    @Test
    @DisplayName("La restriccion UNIQUE de MySQL en email debe lanzar EmailDuplicadoException")
    void restriccionUniqueEmail() {
        dao.save(new Usuario("Ana", "repetido@example.com", "clave123"));

        assertThatThrownBy(() -> dao.save(new Usuario("Otra", "repetido@example.com", "clave456")))
                .isInstanceOf(EmailDuplicadoException.class)
                .hasMessageContaining("repetido@example.com");
    }

    @Test
    @DisplayName("existsById y deleteById deben reflejar el estado real en MySQL")
    void existsByIdYDeleteById() {
        Usuario guardado = dao.save(new Usuario("Ana", "ana@example.com", "clave123"));

        assertThat(dao.existsById(guardado.getId())).isTrue();
        assertThat(dao.deleteById(guardado.getId())).isTrue();
        assertThat(dao.existsById(guardado.getId())).isFalse();
        assertThat(dao.deleteById(guardado.getId())).isFalse();
    }

    @Test
    @DisplayName("Flujo completo CRUD con UsuarioServicio conectado a MySQL")
    void flujoCompletoCrudConUsuarioServicio() {
        UsuarioServicio servicio = new UsuarioServicio(dao);

        Usuario ana = servicio.crear("  Ana Lopez  ", "  ANA@EXAMPLE.COM ", "clave123");
        Usuario luis = servicio.crear("Luis Perez", "luis@example.com", "clave456");

        Usuario anaActualizada = servicio.actualizarPassword(ana.getId(), "claveNueva999");

        assertThat(servicio.buscarPorId(ana.getId())).isEqualTo(anaActualizada);
        assertThat(servicio.buscarPorEmail("ana@example.com").getPassword()).isEqualTo("claveNueva999");
        assertThat(servicio.buscarTodos()).hasSize(2);

        servicio.borrar(luis.getId());
        assertThatThrownBy(() -> servicio.buscarPorId(luis.getId()))
                .isInstanceOf(UsuarioNoEncontradoException.class);
    }

    private static void asegurarBaseDeDatosDePruebas(DatabaseConfig targetConfig) throws SQLException {
        String url = targetConfig.url();
        int schemeEnd = url.indexOf("://");
        int pathStart = schemeEnd >= 0 ? url.indexOf('/', schemeEnd + 3) : -1;
        if (pathStart < 0) {
            return;
        }
        int queryStart = url.indexOf('?', pathStart);
        String dbName = (queryStart >= 0 ? url.substring(pathStart + 1, queryStart) : url.substring(pathStart + 1)).trim();
        if (dbName.isEmpty()) {
            return;
        }
        String query = queryStart >= 0 ? url.substring(queryStart) : "";
        String serverUrl = url.substring(0, pathStart + 1) + query;

        try (Connection conn = DriverManager.getConnection(serverUrl, targetConfig.user(), targetConfig.password());
             Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE DATABASE IF NOT EXISTS `" + dbName + "` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
        }
    }
}
