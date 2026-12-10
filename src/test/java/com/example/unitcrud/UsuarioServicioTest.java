package com.example.unitcrud;

import com.example.dao.UsuarioDao;
import com.example.excepcion.EmailDuplicadoException;
import com.example.excepcion.UsuarioNoEncontradoException;
import com.example.modelo.Usuario;
import com.example.servicio.UsuarioServicio;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas unitarias de UsuarioServicio")
class UsuarioServicioTest {

    @Mock
    private UsuarioDao usuarioDao;

    @InjectMocks
    private UsuarioServicio usuarioServicio;

    @Nested
    @DisplayName("constructor")
    class ConstructorTests {

        @Test
        @DisplayName("Debe lanzar NullPointerException si el DAO es nulo")
        void constructorConDaoNulo() {
            assertThatThrownBy(() -> new UsuarioServicio(null))
                    .isInstanceOf(NullPointerException.class)
                    .hasMessageContaining("DAO");
        }
    }

    @Nested
    @DisplayName("crear")
    class CrearTests {

        @Test
        @DisplayName("Debe normalizar datos, guardar usuario activo con password y devolverlo")
        void crearUsuarioExitoso() {
            Usuario guardado = new Usuario(1L, "Ana Lopez", "ana@example.com", "secreto123", true);
            when(usuarioDao.findByEmail("ana@example.com")).thenReturn(Optional.empty());
            when(usuarioDao.save(any(Usuario.class))).thenReturn(guardado);

            Usuario resultado = usuarioServicio.crear("  Ana Lopez  ", "  ANA@EXAMPLE.COM ", "secreto123");

            ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
            verify(usuarioDao).save(captor.capture());

            Usuario enviadoAlDao = captor.getValue();
            assertThat(enviadoAlDao.getId()).isNull();
            assertThat(enviadoAlDao.getNombre()).isEqualTo("Ana Lopez");
            assertThat(enviadoAlDao.getEmail()).isEqualTo("ana@example.com");
            assertThat(enviadoAlDao.getPassword()).isEqualTo("secreto123");
            assertThat(enviadoAlDao.isActivo()).isTrue();

            assertThat(resultado).isEqualTo(guardado);
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"   ", "\t\n"})
        @DisplayName("Debe lanzar IllegalArgumentException si el nombre es nulo o vacio")
        void crearConNombreInvalido(String nombreInvalido) {
            assertThatThrownBy(() -> usuarioServicio.crear(nombreInvalido, "ana@example.com", "clave123"))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("nombre");

            verify(usuarioDao, never()).save(any());
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"   ", "sin-arroba", "usuario@", "@dominio.com", "usuario@dominio", "a b@dominio.com"})
        @DisplayName("Debe lanzar IllegalArgumentException si el correo es invalido")
        void crearConEmailInvalido(String emailInvalido) {
            assertThatThrownBy(() -> usuarioServicio.crear("Ana Lopez", emailInvalido, "clave123"))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("correo");

            verify(usuarioDao, never()).save(any());
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"   ", "\t"})
        @DisplayName("Debe lanzar IllegalArgumentException si el password es nulo o vacio")
        void crearConPasswordInvalido(String passwordInvalido) {
            assertThatThrownBy(() -> usuarioServicio.crear("Ana Lopez", "ana@example.com", passwordInvalido))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("password");

            verify(usuarioDao, never()).save(any());
        }

        @Test
        @DisplayName("Debe lanzar EmailDuplicadoException si el correo ya existe")
        void crearConEmailDuplicado() {
            Usuario existente = new Usuario(1L, "Ana", "ana@example.com", "clave123", true);
            when(usuarioDao.findByEmail("ana@example.com")).thenReturn(Optional.of(existente));

            assertThatThrownBy(() -> usuarioServicio.crear("Otra Ana", "ANA@example.com", "clave456"))
                    .isInstanceOf(EmailDuplicadoException.class)
                    .hasMessageContaining("ana@example.com");

            verify(usuarioDao, never()).save(any());
        }
    }

    @Nested
    @DisplayName("buscarPorId")
    class BuscarPorIdTests {

        @Test
        @DisplayName("Debe devolver el usuario cuando existe")
        void buscarPorIdExistente() {
            Usuario esperado = new Usuario(1L, "Ana", "ana@example.com", "clave123", true);
            when(usuarioDao.findById(1L)).thenReturn(Optional.of(esperado));

            Usuario resultado = usuarioServicio.buscarPorId(1L);

            assertThat(resultado).isEqualTo(esperado);
        }

        @ParameterizedTest
        @ValueSource(longs = {0L, -1L, -100L})
        @DisplayName("Debe lanzar IllegalArgumentException si el id no es positivo")
        void buscarPorIdNoPositivo(Long idInvalido) {
            assertThatThrownBy(() -> usuarioServicio.buscarPorId(idInvalido))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("id");

            verify(usuarioDao, never()).findById(any());
        }

        @Test
        @DisplayName("Debe lanzar IllegalArgumentException si el id es nulo")
        void buscarPorIdNulo() {
            assertThatThrownBy(() -> usuarioServicio.buscarPorId(null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("id");

            verify(usuarioDao, never()).findById(any());
        }

        @Test
        @DisplayName("Debe lanzar UsuarioNoEncontradoException si no existe el id")
        void buscarPorIdNoEncontrado() {
            when(usuarioDao.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> usuarioServicio.buscarPorId(99L))
                    .isInstanceOf(UsuarioNoEncontradoException.class)
                    .hasMessageContaining("99");
        }
    }

    @Nested
    @DisplayName("buscarPorEmail")
    class BuscarPorEmailTests {

        @Test
        @DisplayName("Debe normalizar el correo y devolver el usuario cuando existe")
        void buscarPorEmailExistente() {
            Usuario esperado = new Usuario(1L, "Ana", "ana@example.com", "clave123", true);
            when(usuarioDao.findByEmail("ana@example.com")).thenReturn(Optional.of(esperado));

            Usuario resultado = usuarioServicio.buscarPorEmail("  ANA@EXAMPLE.COM ");

            assertThat(resultado).isEqualTo(esperado);
        }

        @Test
        @DisplayName("Debe lanzar UsuarioNoEncontradoException cuando no existe el correo")
        void buscarPorEmailNoEncontrado() {
            when(usuarioDao.findByEmail("noexiste@example.com")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> usuarioServicio.buscarPorEmail("noexiste@example.com"))
                    .isInstanceOf(UsuarioNoEncontradoException.class)
                    .hasMessageContaining("noexiste@example.com");
        }
    }

    @Nested
    @DisplayName("buscarTodos")
    class BuscarTodosTests {

        @Test
        @DisplayName("Debe devolver todos los usuarios del DAO")
        void buscarTodos() {
            List<Usuario> usuarios = List.of(
                    new Usuario(1L, "Ana", "ana@example.com", "clave123", true),
                    new Usuario(2L, "Luis", "luis@example.com", "clave456", false)
            );
            when(usuarioDao.findAll()).thenReturn(usuarios);

            assertThat(usuarioServicio.buscarTodos()).containsExactlyElementsOf(usuarios);
        }
    }

    @Nested
    @DisplayName("actualizarPassword")
    class ActualizarPasswordTests {

        @Test
        @DisplayName("Debe actualizar el password de un usuario existente y guardarlo")
        void actualizarPasswordExitoso() {
            Usuario existente = new Usuario(1L, "Ana", "ana@example.com", "claveVieja", true);
            Usuario guardado = new Usuario(1L, "Ana", "ana@example.com", "claveNueva", true);

            when(usuarioDao.findById(1L)).thenReturn(Optional.of(existente));
            when(usuarioDao.save(any(Usuario.class))).thenReturn(guardado);

            Usuario resultado = usuarioServicio.actualizarPassword(1L, "claveNueva");

            ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
            verify(usuarioDao).save(captor.capture());
            assertThat(captor.getValue().getPassword()).isEqualTo("claveNueva");
            assertThat(resultado.getPassword()).isEqualTo("claveNueva");
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"   "})
        @DisplayName("Debe lanzar IllegalArgumentException si el nuevo password esta vacio")
        void actualizarPasswordInvalido(String passwordInvalido) {
            Usuario existente = new Usuario(1L, "Ana", "ana@example.com", "claveVieja", true);
            when(usuarioDao.findById(1L)).thenReturn(Optional.of(existente));

            assertThatThrownBy(() -> usuarioServicio.actualizarPassword(1L, passwordInvalido))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("password");

            verify(usuarioDao, never()).save(any());
        }

        @Test
        @DisplayName("Debe lanzar UsuarioNoEncontradoException si el usuario no existe")
        void actualizarPasswordUsuarioInexistente() {
            when(usuarioDao.findById(404L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> usuarioServicio.actualizarPassword(404L, "claveNueva"))
                    .isInstanceOf(UsuarioNoEncontradoException.class);

            verify(usuarioDao, never()).save(any());
        }
    }

    @Nested
    @DisplayName("borrar")
    class BorrarTests {

        @Test
        @DisplayName("Debe borrar el usuario cuando existe")
        void borrarExistente() {
            when(usuarioDao.deleteById(1L)).thenReturn(true);

            usuarioServicio.borrar(1L);

            verify(usuarioDao).deleteById(1L);
        }

        @Test
        @DisplayName("Debe lanzar UsuarioNoEncontradoException cuando no existe")
        void borrarInexistente() {
            when(usuarioDao.deleteById(99L)).thenReturn(false);

            assertThatThrownBy(() -> usuarioServicio.borrar(99L))
                    .isInstanceOf(UsuarioNoEncontradoException.class)
                    .hasMessageContaining("99");
        }

        @Test
        @DisplayName("Debe lanzar IllegalArgumentException si el id es nulo o no positivo")
        void borrarConIdInvalido() {
            assertThatThrownBy(() -> usuarioServicio.borrar(null))
                    .isInstanceOf(IllegalArgumentException.class);
            assertThatThrownBy(() -> usuarioServicio.borrar(0L))
                    .isInstanceOf(IllegalArgumentException.class);

            verify(usuarioDao, never()).deleteById(any());
        }
    }
}
