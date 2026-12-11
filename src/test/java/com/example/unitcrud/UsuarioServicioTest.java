package com.example.unitcrud;

import com.example.dao.UsuarioDao;
import com.example.excepcion.EmailDuplicadoException;
import com.example.excepcion.UsuarioNoEncontradoException;
import com.example.modelo.Usuario;
import com.example.servicio.UsuarioServicio;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServicioTest {

    @Mock
    private UsuarioDao usuarioDao;

    @InjectMocks
    private UsuarioServicio usuarioServicio;

    @Test
    void crearUsuarioCaminoFeliz() {
        Usuario guardado = new Usuario(1L, "Ana Lopez", "ana@correo.com", "secreto123", true);
        when(usuarioDao.findByEmail("ana@correo.com")).thenReturn(Optional.empty());
        when(usuarioDao.save(any(Usuario.class))).thenReturn(guardado);

        Usuario resultado = usuarioServicio.crear("Ana Lopez", "ana@correo.com", "secreto123");

        assertThat(resultado.getId()).isEqualTo(1L);
        assertThat(resultado.getEmail()).isEqualTo("ana@correo.com");
        verify(usuarioDao).save(any(Usuario.class));
    }

    @Test
    void crearUsuarioCorreoYaExisteNoFeliz() {
        Usuario existente = new Usuario(1L, "Ana Lopez", "ana@correo.com", "secreto123", true);
        when(usuarioDao.findByEmail("ana@correo.com")).thenReturn(Optional.of(existente));

        assertThrows(EmailDuplicadoException.class,
                () -> usuarioServicio.crear("Otra Ana", "ana@correo.com", "clave456"));

        verify(usuarioDao, never()).save(any(Usuario.class));
    }

    @Test
    void borrarUsuarioCaminoFeliz() {
        when(usuarioDao.deleteById(1L)).thenReturn(true);

        usuarioServicio.borrar(1L);

        verify(usuarioDao).deleteById(1L);
    }

    @Test
    void borrarUsuarioNoExisteNoFeliz() {
        when(usuarioDao.deleteById(99L)).thenReturn(false);

        assertThrows(UsuarioNoEncontradoException.class, () -> usuarioServicio.borrar(99L));

        verify(usuarioDao).deleteById(99L);
    }

    @Test
    void actualizarPasswordCaminoFeliz() {
        Usuario existente = new Usuario(1L, "Ana Lopez", "ana@correo.com", "vieja123", true);
        when(usuarioDao.findById(1L)).thenReturn(Optional.of(existente));
        when(usuarioDao.save(any(Usuario.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        Usuario actualizado = usuarioServicio.actualizarPassword(1L, "nueva456");

        assertThat(actualizado.getPassword()).isEqualTo("nueva456");
        verify(usuarioDao).save(existente);
    }

    @Test
    void actualizarPasswordNoExisteNoFeliz() {
        when(usuarioDao.findById(99L)).thenReturn(Optional.empty());

        assertThrows(UsuarioNoEncontradoException.class, () -> usuarioServicio.actualizarPassword(99L, "nueva456"));

        verify(usuarioDao, never()).save(any(Usuario.class));
    }

    @Test
    void buscarPorEmailCaminoFeliz() {
        Usuario existente = new Usuario(1L, "Ana Lopez", "ana@correo.com", "secreto123", true);
        when(usuarioDao.findByEmail("ana@correo.com")).thenReturn(Optional.of(existente));

        Usuario encontrado = usuarioServicio.buscarPorEmail("ana@correo.com");

        assertThat(encontrado.getNombre()).isEqualTo("Ana Lopez");
        verify(usuarioDao).findByEmail("ana@correo.com");
    }

    @Test
    void buscarPorIdCaminoFeliz() {
        Usuario existente = new Usuario(1L, "Ana Lopez", "ana@correo.com", "secreto123", true);
        when(usuarioDao.findById(1L)).thenReturn(Optional.of(existente));

        Usuario encontrado = usuarioServicio.buscarPorId(1L);

        assertThat(encontrado.getId()).isEqualTo(1L);
        verify(usuarioDao).findById(1L);
    }

    @Test
    void buscarTodosCaminoFeliz() {
        List<Usuario> lista = List.of(
                new Usuario(1L, "Ana Lopez", "ana@correo.com", "secreto123", true),
                new Usuario(2L, "Luis Perez", "luis@correo.com", "clave789", true));
        when(usuarioDao.findAll()).thenReturn(lista);

        List<Usuario> resultado = usuarioServicio.buscarTodos();

        assertThat(resultado).hasSize(2);
        verify(usuarioDao).findAll();
    }
}
