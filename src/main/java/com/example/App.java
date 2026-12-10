package com.example;

import com.example.dao.InMemoryUsuarioDao;
import com.example.modelo.Usuario;
import com.example.servicio.UsuarioServicio;

public class App {

    public String getGreeting(String name) {
        if (name == null || name.isBlank()) {
            return "Hola, Mundo!";
        }
        return "Hola, " + name + "!";
    }

    public static void main(String[] args) {
        App app = new App();
        String message = app.getGreeting("Java 23");
        System.out.println(message);
        System.out.println("Proyecto Maven ejecutandose con Java " + Runtime.version());

        UsuarioServicio usuarioServicio = new UsuarioServicio(new InMemoryUsuarioDao());
        Usuario ana = usuarioServicio.crear("Ana Lopez", "ana@example.com", "clave123");
        Usuario luis = usuarioServicio.crear("Luis Perez", "luis@example.com", "clave456");
        System.out.println("Usuarios creados: " + usuarioServicio.buscarTodos());

        usuarioServicio.actualizarPassword(ana.getId(), "nuevaClave789");
        usuarioServicio.borrar(luis.getId());
        System.out.println("Usuarios finales: " + usuarioServicio.buscarTodos());
    }
}
