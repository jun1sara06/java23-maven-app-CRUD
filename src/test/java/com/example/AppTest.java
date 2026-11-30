package com.example;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AppTest {

    private final App app = new App();

    @Test
    @DisplayName("Debe saludar por defecto si el nombre es nulo o vacío")
    void testGreetingDefault() {
        assertEquals("¡Hola, Mundo!", app.getGreeting(null));
        assertEquals("¡Hola, Mundo!", app.getGreeting(""));
        assertEquals("¡Hola, Mundo!", app.getGreeting("   "));
    }

    @Test
    @DisplayName("Debe saludar personalizadamente con el nombre provisto")
    void testGreetingCustom() {
        assertEquals("¡Hola, Java 23!", app.getGreeting("Java 23"));
    }
}

