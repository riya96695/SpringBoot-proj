package dwig.dwig;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class AppTest {

    @Test
    void moduleConstantIsConfigured() {
        assertEquals("dwig-solar-estimation", App.MODULE_NAME);
    }
}
