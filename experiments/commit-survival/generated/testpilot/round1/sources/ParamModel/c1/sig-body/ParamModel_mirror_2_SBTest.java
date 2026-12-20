package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link ParamModel#mirror(Model)}.
 */
public class ParamModel_mirror_2_SBTest {

    @Test
    public void testMirror() throws Exception {
        // --- prepare source ParamModel with a specific value
        ParamModel source = new ParamModel();
        Field valueField = ParamModel.class.getDeclaredField("value");
        valueField.setAccessible(true);
        valueField.set(source, "sourceValue");

        // --- prepare target ParamModel with a different initial value
        ParamModel target = new ParamModel();
        valueField.set(target, "initialTargetValue");

        // --- invoke mirror and verify that the value is copied
        target.mirror(source);
        assertEquals("sourceValue", valueField.get(target));

        // --- verify that a ClassCastException is thrown when a non‑ParamModel
        //     instance is supplied (the method casts the argument to ParamModel)
        class DummyModel extends Model { /* empty */ }
        Model dummy = new DummyModel();

        try {
            target.mirror(dummy);
            fail("Expected ClassCastException when mirroring a non‑ParamModel instance");
        } catch (ClassCastException expected) {
            // expected path
        }
    }
}
