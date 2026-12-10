package com.example.dao;

import com.example.config.DatabaseConfig;
import com.example.excepcion.EmailDuplicadoException;
import com.example.excepcion.PersistenciaException;
import com.example.modelo.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Implementacion JDBC de {@link UsuarioDao} para MySQL 8.x.
 */
public class JdbcUsuarioDao implements UsuarioDao {

    private static final int MYSQL_DUPLICATE_ENTRY_ERROR_CODE = 1062;

    @FunctionalInterface
    public interface ConnectionSupplier {
        Connection get() throws SQLException;
    }

    private final ConnectionSupplier connectionSupplier;

    public JdbcUsuarioDao(DatabaseConfig config) {
        this(Objects.requireNonNull(config, "La configuracion de BD no puede ser nula")::openConnection);
    }

    public JdbcUsuarioDao(ConnectionSupplier connectionSupplier) {
        this.connectionSupplier = Objects.requireNonNull(connectionSupplier, "El proveedor de conexiones no puede ser nulo");
    }

    /**
     * Crea la tabla {@code usuarios} si aun no existe en el esquema actual.
     */
    public void inicializarTabla() {
        String sql = """
                CREATE TABLE IF NOT EXISTS usuarios (
                    id BIGINT NOT NULL AUTO_INCREMENT,
                    nombre VARCHAR(150) NOT NULL,
                    email VARCHAR(190) NOT NULL,
                    password VARCHAR(255) NOT NULL,
                    activo TINYINT(1) NOT NULL DEFAULT 1,
                    creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    actualizado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                    PRIMARY KEY (id),
                    CONSTRAINT uk_usuarios_email UNIQUE (email)
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
                """;
        try (Connection conn = connectionSupplier.get();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            throw new PersistenciaException("Error al inicializar la tabla usuarios", e);
        }
    }

    @Override
    public Usuario save(Usuario usuario) {
        Objects.requireNonNull(usuario, "El usuario no puede ser nulo");
        if (usuario.getId() == null) {
            return insertar(usuario);
        }
        return actualizarOInsertarConId(usuario);
    }

    @Override
    public Optional<Usuario> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        String sql = "SELECT id, nombre, email, password, activo FROM usuarios WHERE id = ?";
        try (Connection conn = connectionSupplier.get();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar usuario por id: " + id, e);
        }
    }

    @Override
    public Optional<Usuario> findByEmail(String email) {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }
        String sql = "SELECT id, nombre, email, password, activo FROM usuarios WHERE LOWER(email) = LOWER(?) LIMIT 1";
        try (Connection conn = connectionSupplier.get();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar usuario por correo: " + email, e);
        }
    }

    @Override
    public List<Usuario> findAll() {
        String sql = "SELECT id, nombre, email, password, activo FROM usuarios ORDER BY id ASC";
        try (Connection conn = connectionSupplier.get();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            List<Usuario> usuarios = new ArrayList<>();
            while (rs.next()) {
                usuarios.add(mapRow(rs));
            }
            return List.copyOf(usuarios);
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar usuarios", e);
        }
    }

    @Override
    public boolean existsById(Long id) {
        if (id == null) {
            return false;
        }
        String sql = "SELECT 1 FROM usuarios WHERE id = ? LIMIT 1";
        try (Connection conn = connectionSupplier.get();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al verificar existencia del usuario con id: " + id, e);
        }
    }

    @Override
    public boolean deleteById(Long id) {
        if (id == null) {
            return false;
        }
        String sql = "DELETE FROM usuarios WHERE id = ?";
        try (Connection conn = connectionSupplier.get();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar usuario con id: " + id, e);
        }
    }

    private Usuario insertar(Usuario usuario) {
        String sql = "INSERT INTO usuarios (nombre, email, password, activo) VALUES (?, ?, ?, ?)";
        try (Connection conn = connectionSupplier.get();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, usuario.getNombre());
            stmt.setString(2, usuario.getEmail());
            stmt.setString(3, usuario.getPassword());
            stmt.setBoolean(4, usuario.isActivo());
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new PersistenciaException("MySQL no devolvio el id generado", null);
                }
                long generatedId = keys.getLong(1);
                return new Usuario(generatedId, usuario.getNombre(), usuario.getEmail(), usuario.getPassword(), usuario.isActivo());
            }
        } catch (SQLException e) {
            throw traducirSqlException("Error al insertar usuario", usuario.getEmail(), e);
        }
    }

    private Usuario actualizarOInsertarConId(Usuario usuario) {
        String updateSql = "UPDATE usuarios SET nombre = ?, email = ?, password = ?, activo = ? WHERE id = ?";
        try (Connection conn = connectionSupplier.get();
             PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
            updateStmt.setString(1, usuario.getNombre());
            updateStmt.setString(2, usuario.getEmail());
            updateStmt.setString(3, usuario.getPassword());
            updateStmt.setBoolean(4, usuario.isActivo());
            updateStmt.setLong(5, usuario.getId());

            int updatedRows = updateStmt.executeUpdate();
            if (updatedRows > 0) {
                return new Usuario(usuario);
            }

            String insertSql = "INSERT INTO usuarios (id, nombre, email, password, activo) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                insertStmt.setLong(1, usuario.getId());
                insertStmt.setString(2, usuario.getNombre());
                insertStmt.setString(3, usuario.getEmail());
                insertStmt.setString(4, usuario.getPassword());
                insertStmt.setBoolean(5, usuario.isActivo());
                insertStmt.executeUpdate();
                return new Usuario(usuario);
            }
        } catch (SQLException e) {
            throw traducirSqlException("Error al guardar usuario con id: " + usuario.getId(), usuario.getEmail(), e);
        }
    }

    private RuntimeException traducirSqlException(String mensaje, String email, SQLException e) {
        if (e.getErrorCode() == MYSQL_DUPLICATE_ENTRY_ERROR_CODE) {
            return new EmailDuplicadoException(email);
        }
        return new PersistenciaException(mensaje, e);
    }

    private Usuario mapRow(ResultSet rs) throws SQLException {
        return new Usuario(
                rs.getLong("id"),
                rs.getString("nombre"),
                rs.getString("email"),
                rs.getString("password"),
                rs.getBoolean("activo")
        );
    }
}
