package com.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Pruebas de InMemoryUsuarioDao")
class InMemoryUsuarioDaoTest {

    private InMemoryUsuarioDao dao;

    @BeforeEach
    void setUp() {
        dao = new InMemoryUsuarioDao();
    }

    @Test
    @DisplayName("save debe asignar ids autoincrementales cuando el id es nulo")
    void saveAsignaIdAutoincremental() {
        Usuario primero = dao.save(new Usuario("Ana", "ana@example.com"));
        Usuario segundo = dao.save(new Usuario("Luis", "luis@example.com"));

        assertThat(primero.getId()).isEqualTo(1L);
        assertThat(segundo.getId()).isEqualTo(2L);
    }

    @Test
    @DisplayName("save debe actualizar un usuario existente y ajustar la secuencia si recibe id manual")
    void saveActualizaYAjustaSecuencia() {
        Usuario manual = dao.save(new Usuario(10L, "Ana", "ana@example.com", true));
        Usuario actualizado = dao.save(new Usuario(10L, "Ana Editada", "ana.nueva@example.com", false));
        Usuario siguiente = dao.save(new Usuario("Luis", "luis@example.com"));

        assertThat(manual.getId()).isEqualTo(10L);
        assertThat(dao.findById(10L)).contains(actualizado);
        assertThat(siguiente.getId()).isEqualTo(11L);
    }

    @Test
    @DisplayName("save debe lanzar NullPointerException si el usuario es nulo")
    void saveUsuarioNulo() {
        assertThatThrownBy(() -> dao.save(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("El DAO debe aislar su estado interno mediante copias defensivas")
    void aislamientoCopiasDefensivas() {
        Usuario entrada = new Usuario("Ana", "ana@example.com");
        Usuario guardado = dao.save(entrada);

        entrada.setNombre("Mutado Entrada");
        guardado.setNombre("Mutado Salida");

        assertThat(dao.findById(guardado.getId()))
                .get()
                .extracting(Usuario::getNombre)
                .isEqualTo("Ana");
    }

    @Test
    @DisplayName("findById y existsById deben manejar ids existentes, inexistentes y nulos")
    void findByIdYExistsById() {
        Usuario guardado = dao.save(new Usuario("Ana", "ana@example.com"));

        assertThat(dao.findById(guardado.getId())).contains(guardado);
        assertThat(dao.findById(999L)).isEmpty();
        assertThat(dao.findById(null)).isEmpty();

        assertThat(dao.existsById(guardado.getId())).isTrue();
        assertThat(dao.existsById(999L)).isFalse();
        assertThat(dao.existsById(null)).isFalse();
    }

    @Test
    @DisplayName("findByEmail debe buscar ignorando mayúsculas y espacios")
    void findByEmailCaseInsensitive() {
        Usuario guardado = dao.save(new Usuario("Ana", "ana@example.com"));

        assertThat(dao.findByEmail("  ANA@EXAMPLE.COM ")).contains(guardado);
        assertThat(dao.findByEmail("otro@example.com")).isEmpty();
        assertThat(dao.findByEmail("   ")).isEmpty();
        assertThat(dao.findByEmail(null)).isEmpty();
    }

    @Test
    @DisplayName("findAll debe devolver los usuarios ordenados por id")
    void findAllOrdenados() {
        Usuario u2 = dao.save(new Usuario(2L, "Luis", "luis@example.com", true));
        Usuario u1 = dao.save(new Usuario(1L, "Ana", "ana@example.com", true));

        assertThat(dao.findAll()).containsExactly(u1, u2);
    }

    @Test
    @DisplayName("deleteById debe eliminar si existe y devolver false si no existe o es nulo")
    void deleteById() {
        Usuario guardado = dao.save(new Usuario("Ana", "ana@example.com"));

        assertThat(dao.deleteById(guardado.getId())).isTrue();
        assertThat(dao.existsById(guardado.getId())).isFalse();
        assertThat(dao.deleteById(guardado.getId())).isFalse();
        assertThat(dao.deleteById(null)).isFalse();
    }
}
