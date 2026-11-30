package com.example;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Servicio con la lógica de negocio CRUD para {@link Usuario}.
 * Recibe {@link UsuarioDao} por constructor para facilitar pruebas unitarias con Mockito.
 */
public class UsuarioService {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final UsuarioDao usuarioDao;

    public UsuarioService(UsuarioDao usuarioDao) {
        this.usuarioDao = Objects.requireNonNull(usuarioDao, "El DAO de usuario no puede ser nulo");
    }

    /**
     * Crea y registra un nuevo usuario activo validando nombre, correo y unicidad.
     */
    public Usuario crear(String nombre, String email) {
        String nombreValido = validarYNormalizarNombre(nombre);
        String emailValido = validarYNormalizarEmail(email);
        verificarEmailDisponible(emailValido, null);

        Usuario nuevoUsuario = new Usuario(null, nombreValido, emailValido, true);
        return usuarioDao.save(nuevoUsuario);
    }

    /**
     * Obtiene un usuario por su identificador o lanza {@link UsuarioNoEncontradoException}.
     */
    public Usuario obtenerPorId(Long id) {
        validarId(id);
        return usuarioDao.findById(id)
                .orElseThrow(() -> new UsuarioNoEncontradoException(id));
    }

    /**
     * Devuelve todos los usuarios registrados.
     */
    public List<Usuario> listarTodos() {
        return usuarioDao.findAll();
    }

    /**
     * Devuelve únicamente los usuarios activos.
     */
    public List<Usuario> listarActivos() {
        return usuarioDao.findAll().stream()
                .filter(Usuario::isActivo)
                .toList();
    }

    /**
     * Actualiza nombre y correo de un usuario existente, validando que el correo no pertenezca a otro usuario.
     */
    public Usuario actualizar(Long id, String nuevoNombre, String nuevoEmail) {
        validarId(id);
        String nombreValido = validarYNormalizarNombre(nuevoNombre);
        String emailValido = validarYNormalizarEmail(nuevoEmail);

        Usuario existente = obtenerPorId(id);
        verificarEmailDisponible(emailValido, id);

        existente.setNombre(nombreValido);
        existente.setEmail(emailValido);
        return usuarioDao.save(existente);
    }

    /**
     * Activa o desactiva un usuario existente.
     */
    public Usuario cambiarEstado(Long id, boolean activo) {
        Usuario existente = obtenerPorId(id);
        existente.setActivo(activo);
        return usuarioDao.save(existente);
    }

    /**
     * Elimina un usuario por su identificador o lanza {@link UsuarioNoEncontradoException} si no existe.
     */
    public void eliminar(Long id) {
        validarId(id);
        if (!usuarioDao.deleteById(id)) {
            throw new UsuarioNoEncontradoException(id);
        }
    }

    private void validarId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("El id debe ser un número positivo");
        }
    }

    private String validarYNormalizarNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        }
        return nombre.trim();
    }

    private String validarYNormalizarEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("El correo electrónico no puede estar vacío");
        }
        String emailNormalizado = email.trim().toLowerCase(Locale.ROOT);
        if (!EMAIL_PATTERN.matcher(emailNormalizado).matches()) {
            throw new IllegalArgumentException("El formato del correo electrónico no es válido");
        }
        return emailNormalizado;
    }

    private void verificarEmailDisponible(String email, Long idExcluido) {
        usuarioDao.findByEmail(email).ifPresent(existente -> {
            if (idExcluido == null || !idExcluido.equals(existente.getId())) {
                throw new EmailDuplicadoException(email);
            }
        });
    }
}
