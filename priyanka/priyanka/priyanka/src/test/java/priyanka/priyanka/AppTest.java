package priyanka.priyanka;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class AppTest {

    @Test
    void moduleConstantIsConfigured() {
        assertEquals("priyanka-sales-pipeline", App.MODULE_NAME);
    }
}
