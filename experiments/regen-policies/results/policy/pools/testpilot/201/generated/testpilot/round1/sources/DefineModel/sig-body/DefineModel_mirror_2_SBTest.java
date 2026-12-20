package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link DefineModel#mirror(Model)}.
 */
public class DefineModel_mirror_2_SBTest {

    @Test
    public void testMirror() throws Exception {
        // ----- arrange -------------------------------------------------------
        // source DefineModel with a known scopeStr value
        DefineModel source = new DefineModel();
        Field scopeField = DefineModel.class.getDeclaredField("scopeStr");
        scopeField.setAccessible(true);
        scopeField.set(source, "myTestScope");

        // target DefineModel that will receive the mirrored state
        DefineModel target = new DefineModel();

        // ----- act -----------------------------------------------------------
        // mirror the source into the target
        target.mirror(source);

        // ----- assert --------------------------------------------------------
        // the protected field scopeStr must have been copied
        assertEquals("myTestScope", scopeField.get(target));

        // ----- negative test -------------------------------------------------
        // passing a Model that is not a DefineModel must result in a ClassCastException
        Model notDefineModel = new Model() {
            // No additional behaviour required for this test
        };
        try {
            target.mirror(notDefineModel);
            fail("Expected ClassCastException when mirroring a non‑DefineModel instance");
        } catch (ClassCastException expected) {
            // expected path – test passes
        }
    }
}
