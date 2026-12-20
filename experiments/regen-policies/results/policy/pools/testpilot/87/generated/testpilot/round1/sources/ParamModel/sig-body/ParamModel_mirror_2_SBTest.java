package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@link ParamModel#mirror(Model)} implementation.
 */
public class ParamModel_mirror_2_SBTest {

    @Test
    public void testMirror() throws Exception {
        // Arrange: create two concrete instances of ParamModel
        TestParamModel source = new TestParamModel();
        TestParamModel target = new TestParamModel();

        // Access the (presumably) protected 'value' field via reflection
        Field valueField = ParamModel.class.getDeclaredField("value");
        valueField.setAccessible(true);

        // 1) Normal copy – source has a non‑null value
        valueField.set(source, "expectedValue");
        target.callMirror(source);                     // invoke the protected mirror method
        assertEquals("The value field should be copied from source to target",
                     "expectedValue", valueField.get(target));

        // 2) Null copy – source value is null, target should also become null
        valueField.set(source, null);
        target.callMirror(source);
        assertNull("When the source value is null, the target value must become null",
                   valueField.get(target));
    }

    /**
     * Simple concrete subclass that exposes the protected {@code mirror} method
     * for testing purposes.
     */
    private static class TestParamModel extends ParamModel {
        /** Calls the protected {@code mirror} implementation of {@link ParamModel}. */
        void callMirror(Model that) {
            super.mirror(that);
        }
    }
}
