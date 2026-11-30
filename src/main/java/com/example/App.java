package com.example;

public class App {

    public String getGreeting(String name) {
        if (name == null || name.isBlank()) {
            return "¡Hola, Mundo!";
        }
        return "¡Hola, " + name + "!";
    }

    public static void main(String[] args) {
        App app = new App();
        String message = app.getGreeting("Java 23");
        System.out.println(message);
        System.out.println("Proyecto Maven ejecutándose con Java " + Runtime.version());

        UsuarioService usuarioService = new UsuarioService(new InMemoryUsuarioDao());
        Usuario ana = usuarioService.crear("Ana López", "ana@example.com");
        Usuario luis = usuarioService.crear("Luis Pérez", "luis@example.com");
        System.out.println("Usuarios creados: " + usuarioService.listarTodos());

        usuarioService.actualizar(ana.getId(), "Ana María López", "ana.maria@example.com");
        usuarioService.cambiarEstado(luis.getId(), false);
        System.out.println("Usuarios activos: " + usuarioService.listarActivos());

        usuarioService.eliminar(luis.getId());
        System.out.println("Usuarios finales: " + usuarioService.listarTodos());
    }
}

