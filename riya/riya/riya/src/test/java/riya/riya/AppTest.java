package riya.riya;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class AppTest {

    @Test
    void moduleConstantIsConfigured() {
        assertEquals("riya-website-cms", App.MODULE_NAME);
    }
}
