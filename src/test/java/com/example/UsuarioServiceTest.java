package com.example;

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
@DisplayName("Pruebas unitarias de UsuarioService")
class UsuarioServiceTest {

    @Mock
    private UsuarioDao usuarioDao;

    @InjectMocks
    private UsuarioService usuarioService;

    @Nested
    @DisplayName("constructor")
    class ConstructorTests {

        @Test
        @DisplayName("Debe lanzar NullPointerException si el DAO es nulo")
        void constructorConDaoNulo() {
            assertThatThrownBy(() -> new UsuarioService(null))
                    .isInstanceOf(NullPointerException.class)
                    .hasMessageContaining("DAO");
        }
    }

    @Nested
    @DisplayName("crear")
    class CrearTests {

        @Test
        @DisplayName("Debe normalizar datos, guardar usuario activo y devolverlo")
        void crearUsuarioExitoso() {
            Usuario guardado = new Usuario(1L, "Ana López", "ana@example.com", true);
            when(usuarioDao.findByEmail("ana@example.com")).thenReturn(Optional.empty());
            when(usuarioDao.save(any(Usuario.class))).thenReturn(guardado);

            Usuario resultado = usuarioService.crear("  Ana López  ", "  ANA@EXAMPLE.COM ");

            ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
            verify(usuarioDao).save(captor.capture());

            Usuario enviadoAlDao = captor.getValue();
            assertThat(enviadoAlDao.getId()).isNull();
            assertThat(enviadoAlDao.getNombre()).isEqualTo("Ana López");
            assertThat(enviadoAlDao.getEmail()).isEqualTo("ana@example.com");
            assertThat(enviadoAlDao.isActivo()).isTrue();

            assertThat(resultado).isEqualTo(guardado);
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"   ", "\t\n"})
        @DisplayName("Debe lanzar IllegalArgumentException si el nombre es nulo o vacío")
        void crearConNombreInvalido(String nombreInvalido) {
            assertThatThrownBy(() -> usuarioService.crear(nombreInvalido, "ana@example.com"))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("nombre");

            verify(usuarioDao, never()).save(any());
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"   ", "sin-arroba", "usuario@", "@dominio.com", "usuario@dominio", "a b@dominio.com"})
        @DisplayName("Debe lanzar IllegalArgumentException si el correo es inválido")
        void crearConEmailInvalido(String emailInvalido) {
            assertThatThrownBy(() -> usuarioService.crear("Ana López", emailInvalido))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("correo");

            verify(usuarioDao, never()).save(any());
        }

        @Test
        @DisplayName("Debe lanzar EmailDuplicadoException si el correo ya existe")
        void crearConEmailDuplicado() {
            Usuario existente = new Usuario(1L, "Ana", "ana@example.com", true);
            when(usuarioDao.findByEmail("ana@example.com")).thenReturn(Optional.of(existente));

            assertThatThrownBy(() -> usuarioService.crear("Otra Ana", "ANA@example.com"))
                    .isInstanceOf(EmailDuplicadoException.class)
                    .hasMessageContaining("ana@example.com");

            verify(usuarioDao, never()).save(any());
        }
    }

    @Nested
    @DisplayName("obtenerPorId")
    class ObtenerPorIdTests {

        @Test
        @DisplayName("Debe devolver el usuario cuando existe")
        void obtenerPorIdExistente() {
            Usuario esperado = new Usuario(1L, "Ana", "ana@example.com", true);
            when(usuarioDao.findById(1L)).thenReturn(Optional.of(esperado));

            Usuario resultado = usuarioService.obtenerPorId(1L);

            assertThat(resultado).isEqualTo(esperado);
        }

        @ParameterizedTest
        @ValueSource(longs = {0L, -1L, -100L})
        @DisplayName("Debe lanzar IllegalArgumentException si el id no es positivo")
        void obtenerPorIdNoPositivo(Long idInvalido) {
            assertThatThrownBy(() -> usuarioService.obtenerPorId(idInvalido))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("id");

            verify(usuarioDao, never()).findById(any());
        }

        @Test
        @DisplayName("Debe lanzar IllegalArgumentException si el id es nulo")
        void obtenerPorIdNulo() {
            assertThatThrownBy(() -> usuarioService.obtenerPorId(null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("id");

            verify(usuarioDao, never()).findById(any());
        }

        @Test
        @DisplayName("Debe lanzar UsuarioNoEncontradoException si no existe el id")
        void obtenerPorIdNoEncontrado() {
            when(usuarioDao.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> usuarioService.obtenerPorId(99L))
                    .isInstanceOf(UsuarioNoEncontradoException.class)
                    .hasMessageContaining("99");
        }
    }

    @Nested
    @DisplayName("listarTodos y listarActivos")
    class ListarTests {

        @Test
        @DisplayName("listarTodos debe devolver todos los usuarios del DAO")
        void listarTodos() {
            List<Usuario> usuarios = List.of(
                    new Usuario(1L, "Ana", "ana@example.com", true),
                    new Usuario(2L, "Luis", "luis@example.com", false)
            );
            when(usuarioDao.findAll()).thenReturn(usuarios);

            assertThat(usuarioService.listarTodos()).containsExactlyElementsOf(usuarios);
        }

        @Test
        @DisplayName("listarActivos debe filtrar únicamente usuarios activos")
        void listarActivos() {
            Usuario ana = new Usuario(1L, "Ana", "ana@example.com", true);
            Usuario luis = new Usuario(2L, "Luis", "luis@example.com", false);
            Usuario sofia = new Usuario(3L, "Sofía", "sofia@example.com", true);
            when(usuarioDao.findAll()).thenReturn(List.of(ana, luis, sofia));

            assertThat(usuarioService.listarActivos()).containsExactly(ana, sofia);
        }
    }

    @Nested
    @DisplayName("actualizar")
    class ActualizarTests {

        @Test
        @DisplayName("Debe actualizar nombre y correo cuando el correo está disponible")
        void actualizarExitoso() {
            Usuario existente = new Usuario(1L, "Ana", "ana@example.com", true);
            Usuario actualizado = new Usuario(1L, "Ana María", "ana.maria@example.com", true);

            when(usuarioDao.findById(1L)).thenReturn(Optional.of(existente));
            when(usuarioDao.findByEmail("ana.maria@example.com")).thenReturn(Optional.empty());
            when(usuarioDao.save(any(Usuario.class))).thenReturn(actualizado);

            Usuario resultado = usuarioService.actualizar(1L, "  Ana María ", " ANA.MARIA@example.com ");

            ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
            verify(usuarioDao).save(captor.capture());
            assertThat(captor.getValue().getNombre()).isEqualTo("Ana María");
            assertThat(captor.getValue().getEmail()).isEqualTo("ana.maria@example.com");
            assertThat(resultado).isEqualTo(actualizado);
        }

        @Test
        @DisplayName("Debe permitir actualizar conservando el mismo correo del usuario")
        void actualizarConservandoMismoEmail() {
            Usuario existente = new Usuario(1L, "Ana", "ana@example.com", true);
            Usuario actualizado = new Usuario(1L, "Ana Actualizada", "ana@example.com", true);

            when(usuarioDao.findById(1L)).thenReturn(Optional.of(existente));
            when(usuarioDao.findByEmail("ana@example.com")).thenReturn(Optional.of(existente));
            when(usuarioDao.save(any(Usuario.class))).thenReturn(actualizado);

            Usuario resultado = usuarioService.actualizar(1L, "Ana Actualizada", "ANA@example.com");

            assertThat(resultado).isEqualTo(actualizado);
            verify(usuarioDao).save(any(Usuario.class));
        }

        @Test
        @DisplayName("Debe lanzar EmailDuplicadoException si el correo pertenece a otro usuario")
        void actualizarConEmailDeOtroUsuario() {
            Usuario existente = new Usuario(1L, "Ana", "ana@example.com", true);
            Usuario otroUsuario = new Usuario(2L, "Luis", "luis@example.com", true);

            when(usuarioDao.findById(1L)).thenReturn(Optional.of(existente));
            when(usuarioDao.findByEmail("luis@example.com")).thenReturn(Optional.of(otroUsuario));

            assertThatThrownBy(() -> usuarioService.actualizar(1L, "Ana", "luis@example.com"))
                    .isInstanceOf(EmailDuplicadoException.class)
                    .hasMessageContaining("luis@example.com");

            verify(usuarioDao, never()).save(any());
        }

        @Test
        @DisplayName("Debe lanzar UsuarioNoEncontradoException si el usuario a actualizar no existe")
        void actualizarUsuarioInexistente() {
            when(usuarioDao.findById(404L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> usuarioService.actualizar(404L, "Ana", "ana@example.com"))
                    .isInstanceOf(UsuarioNoEncontradoException.class);

            verify(usuarioDao, never()).save(any());
        }
    }

    @Nested
    @DisplayName("cambiarEstado")
    class CambiarEstadoTests {

        @Test
        @DisplayName("Debe desactivar un usuario existente y guardarlo")
        void desactivarUsuario() {
            Usuario existente = new Usuario(1L, "Ana", "ana@example.com", true);
            Usuario guardado = new Usuario(1L, "Ana", "ana@example.com", false);

            when(usuarioDao.findById(1L)).thenReturn(Optional.of(existente));
            when(usuarioDao.save(any(Usuario.class))).thenReturn(guardado);

            Usuario resultado = usuarioService.cambiarEstado(1L, false);

            ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
            verify(usuarioDao).save(captor.capture());
            assertThat(captor.getValue().isActivo()).isFalse();
            assertThat(resultado.isActivo()).isFalse();
        }

        @Test
        @DisplayName("Debe lanzar UsuarioNoEncontradoException si el usuario no existe")
        void cambiarEstadoUsuarioInexistente() {
            when(usuarioDao.findById(50L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> usuarioService.cambiarEstado(50L, false))
                    .isInstanceOf(UsuarioNoEncontradoException.class);

            verify(usuarioDao, never()).save(any());
        }
    }

    @Nested
    @DisplayName("eliminar")
    class EliminarTests {

        @Test
        @DisplayName("Debe eliminar el usuario cuando existe")
        void eliminarExistente() {
            when(usuarioDao.deleteById(1L)).thenReturn(true);

            usuarioService.eliminar(1L);

            verify(usuarioDao).deleteById(1L);
        }

        @Test
        @DisplayName("Debe lanzar UsuarioNoEncontradoException cuando no existe")
        void eliminarInexistente() {
            when(usuarioDao.deleteById(99L)).thenReturn(false);

            assertThatThrownBy(() -> usuarioService.eliminar(99L))
                    .isInstanceOf(UsuarioNoEncontradoException.class)
                    .hasMessageContaining("99");
        }

        @Test
        @DisplayName("Debe lanzar IllegalArgumentException si el id es nulo o no positivo")
        void eliminarConIdInvalido() {
            assertThatThrownBy(() -> usuarioService.eliminar(null))
                    .isInstanceOf(IllegalArgumentException.class);
            assertThatThrownBy(() -> usuarioService.eliminar(0L))
                    .isInstanceOf(IllegalArgumentException.class);

            verify(usuarioDao, never()).deleteById(any());
        }
    }
}
