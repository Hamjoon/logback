package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the protected {@code mirror(Model)} method of {@link ComponentModel}.
 * The test creates two concrete instances of a minimal subclass, populates
 * all mutable (non‑static, non‑final) fields of the source instance via
 * reflection, invokes {@code mirror} on the target instance and finally
 * asserts that each field has been copied correctly.
 */
public class ComponentModel_mirror_2_STest {

    // Minimal concrete subclass so we can instantiate ComponentModel.
    private static class TestComponent extends ComponentModel {
        // No additional behaviour – we just need a concrete class.
    }

    @Test
    public void testMirror() throws Exception {
        // Create source and target instances.
        TestComponent source = new TestComponent();
        TestComponent target = new TestComponent();

        // Prepare distinct test values for each mutable field.
        Map<Field, Object> testValues = new HashMap<>();

        // Walk through all declared fields of ComponentModel (including private ones).
        for (Field f : ComponentModel.class.getDeclaredFields()) {
            // Skip static or final fields – they are not expected to be mirrored.
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers())
                    || java.lang.reflect.Modifier.isFinal(f.getModifiers())) {
                continue;
            }
            f.setAccessible(true);
            Class<?> type = f.getType();
            Object value;
            if (type == int.class) {
                value = 42;
            } else if (type == long.class) {
                value = 123456789L;
            } else if (type == boolean.class) {
                value = true;
            } else if (type == double.class) {
                value = 3.14159;
            } else if (type == float.class) {
                value = 2.718f;
            } else if (type == short.class) {
                value = (short) 7;
            } else if (type == byte.class) {
                value = (byte) 1;
            } else if (type == char.class) {
                value = 'X';
            } else if (type == String.class) {
                value = "testString";
            } else {
                // For any other reference type, use a simple new Object().
                value = new Object();
            }
            f.set(source, value);
            testValues.put(f, value);
        }

        // Invoke the protected mirror method (accessible because we are in the same package).
        target.mirror(source);

        // Verify that each mutable field has been copied.
        for (Map.Entry<Field, Object> entry : testValues.entrySet()) {
            Field f = entry.getKey();
            Object expected = entry.getValue();
            Object actual = f.get(target);
            assertEquals("Field '" + f.getName() + "' was not mirrored correctly", expected, actual);
        }
    }
}
