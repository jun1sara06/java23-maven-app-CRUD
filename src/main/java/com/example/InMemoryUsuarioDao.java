package com.example;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Implementación en memoria de {@link UsuarioDao}.
 * Útil para ejecutar la aplicación sin base de datos y para pruebas de integración ligeras.
 */
public class InMemoryUsuarioDao implements UsuarioDao {

    private final Map<Long, Usuario> almacenamiento = new ConcurrentHashMap<>();
    private final AtomicLong secuencia = new AtomicLong(0);

    @Override
    public Usuario save(Usuario usuario) {
        Objects.requireNonNull(usuario, "El usuario no puede ser nulo");

        Usuario copia = new Usuario(usuario);
        if (copia.getId() == null) {
            copia.setId(secuencia.incrementAndGet());
        } else {
            secuencia.accumulateAndGet(copia.getId(), Math::max);
        }

        almacenamiento.put(copia.getId(), copia);
        return new Usuario(copia);
    }

    @Override
    public Optional<Usuario> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(almacenamiento.get(id)).map(Usuario::new);
    }

    @Override
    public Optional<Usuario> findByEmail(String email) {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }
        String emailNormalizado = email.trim();
        return almacenamiento.values().stream()
                .filter(u -> u.getEmail() != null && u.getEmail().equalsIgnoreCase(emailNormalizado))
                .findFirst()
                .map(Usuario::new);
    }

    @Override
    public List<Usuario> findAll() {
        return almacenamiento.values().stream()
                .sorted(Comparator.comparing(Usuario::getId))
                .map(Usuario::new)
                .toList();
    }

    @Override
    public boolean existsById(Long id) {
        return id != null && almacenamiento.containsKey(id);
    }

    @Override
    public boolean deleteById(Long id) {
        if (id == null) {
            return false;
        }
        return almacenamiento.remove(id) != null;
    }
}
