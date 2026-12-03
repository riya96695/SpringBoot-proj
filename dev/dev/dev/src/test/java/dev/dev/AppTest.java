package dev.dev;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class AppTest {

    @Test
    void moduleConstantIsConfigured() {
        assertEquals("dev-lead-generation", App.MODULE_NAME);
    }
}
