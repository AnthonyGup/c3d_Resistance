package cunoc.compi2.c3d_resistance;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class C3dResistanceApplicationTests {

    @Test
    void mainClassIsLoadable() {
        assertDoesNotThrow(() -> Class.forName("cunoc.compi2.c3d_resistance.C3dResistanceApplication"));
    }

}
