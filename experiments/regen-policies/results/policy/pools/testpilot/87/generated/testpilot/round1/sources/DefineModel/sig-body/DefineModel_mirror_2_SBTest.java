package ch.qos.logback.core.model;

import ch.qos.logback.core.model.DefineModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link DefineModel#mirror(Model)}.
 */
public class DefineModel_mirror_2_SBTest {

    @Test
    public void testMirror() throws Exception {
        // ----- arrange -------------------------------------------------------
        // source DefineModel with a non‑null scopeStr
        DefineModel source = new DefineModel();
        Field scopeField = DefineModel.class.getDeclaredField("scopeStr");
        scopeField.setAccessible(true);
        scopeField.set(source, "myTestScope");

        // target DefineModel that will receive the mirrored state
        DefineModel target = new DefineModel();
        // ensure the initial state is different (null) so we can see the change
        assertNull(scopeField.get(target));

        // ----- act -----------------------------------------------------------
        // invoke the protected mirror method (accessible because we are in the same package)
        target.mirror(source);

        // ----- assert --------------------------------------------------------
        // the scopeStr must have been copied from source to target
        assertEquals("myTestScope", scopeField.get(target));

        // also verify that calling mirror with a non‑DefineModel Model throws
        // a ClassCastException (the implementation casts the argument to DefineModel)
        Model notDefineModel = Mockito.mock(Model.class);
        try {
            target.mirror(notDefineModel);
            fail("Expected ClassCastException when mirroring a non‑DefineModel instance");
        } catch (ClassCastException expected) {
            // expected path
        }
    }
}
