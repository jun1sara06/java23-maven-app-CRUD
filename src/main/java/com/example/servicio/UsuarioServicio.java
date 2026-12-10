package com.example.servicio;

import com.example.dao.UsuarioDao;
import com.example.excepcion.EmailDuplicadoException;
import com.example.excepcion.UsuarioNoEncontradoException;
import com.example.modelo.Usuario;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Servicio con la logica de negocio CRUD para {@link Usuario}.
 * Recibe {@link UsuarioDao} por constructor para facilitar pruebas unitarias con Mockito.
 */
public class UsuarioServicio {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final UsuarioDao usuarioDao;

    public UsuarioServicio(UsuarioDao usuarioDao) {
        this.usuarioDao = Objects.requireNonNull(usuarioDao, "El DAO de usuario no puede ser nulo");
    }

    /**
     * Crea y registra un nuevo usuario activo validando nombre, correo, password y unicidad.
     */
    public Usuario crear(String nombre, String email, String password) {
        String nombreValido = validarYNormalizarNombre(nombre);
        String emailValido = validarYNormalizarEmail(email);
        String passwordValido = validarPassword(password);
        verificarEmailDisponible(emailValido);

        Usuario nuevoUsuario = new Usuario(null, nombreValido, emailValido, passwordValido, true);
        return usuarioDao.save(nuevoUsuario);
    }

    /**
     * Elimina un usuario por su identificador o lanza {@link UsuarioNoEncontradoException} si no existe.
     */
    public void borrar(Long id) {
        validarId(id);
        if (!usuarioDao.deleteById(id)) {
            throw new UsuarioNoEncontradoException(id);
        }
    }

    /**
     * Actualiza el password de un usuario existente.
     */
    public Usuario actualizarPassword(Long id, String nuevoPassword) {
        Usuario existente = buscarPorId(id);
        String passwordValido = validarPassword(nuevoPassword);
        existente.setPassword(passwordValido);
        return usuarioDao.save(existente);
    }

    /**
     * Busca un usuario por su correo electronico o lanza {@link UsuarioNoEncontradoException}.
     */
    public Usuario buscarPorEmail(String email) {
        String emailValido = validarYNormalizarEmail(email);
        return usuarioDao.findByEmail(emailValido)
                .orElseThrow(() -> new UsuarioNoEncontradoException("No se encontro el usuario con correo: " + emailValido));
    }

    /**
     * Busca un usuario por su identificador o lanza {@link UsuarioNoEncontradoException}.
     */
    public Usuario buscarPorId(Long id) {
        validarId(id);
        return usuarioDao.findById(id)
                .orElseThrow(() -> new UsuarioNoEncontradoException(id));
    }

    /**
     * Devuelve todos los usuarios registrados.
     */
    public List<Usuario> buscarTodos() {
        return usuarioDao.findAll();
    }

    private void validarId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("El id debe ser un numero positivo");
        }
    }

    private String validarYNormalizarNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre no puede estar vacio");
        }
        return nombre.trim();
    }

    private String validarYNormalizarEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("El correo electronico no puede estar vacio");
        }
        String emailNormalizado = email.trim().toLowerCase(Locale.ROOT);
        if (!EMAIL_PATTERN.matcher(emailNormalizado).matches()) {
            throw new IllegalArgumentException("El formato del correo electronico no es valido");
        }
        return emailNormalizado;
    }

    private String validarPassword(String password) {
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("El password no puede estar vacio");
        }
        return password;
    }

    private void verificarEmailDisponible(String email) {
        usuarioDao.findByEmail(email).ifPresent(existente -> {
            throw new EmailDuplicadoException(email);
        });
    }
}
