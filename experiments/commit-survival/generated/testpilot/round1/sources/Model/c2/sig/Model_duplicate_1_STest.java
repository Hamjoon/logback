package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Tests for {@link Model#duplicate(Model)}.
 */
public class Model_duplicate_1_STest {

    @Test
    public void testDuplicate() throws Exception {
        // create a fresh instance
        Model original = new Model();

        // Try to set a non‑static field via reflection so we can verify the copy.
        Field testField = null;
        Object testValue = null;
        for (Field f : Model.class.getDeclaredFields()) {
            if (!Modifier.isStatic(f.getModifiers())) {
                testField = f;
                break;
            }
        }
        if (testField != null) {
            testField.setAccessible(true);
            Class<?> type = testField.getType();
            if (type == String.class) {
                testValue = "testValue";
            } else if (type == int.class || type == Integer.class) {
                testValue = 123;
            } else if (type == boolean.class || type == Boolean.class) {
                testValue = true;
            } else {
                // fallback: try to instantiate the field type with a no‑arg constructor
                try {
                    testValue = type.getDeclaredConstructor().newInstance();
                } catch (Exception ignored) {
                    // leave testValue null – we will only check the reference equality then
                }
            }
            if (testValue != null) {
                testField.set(original, testValue);
            }
        }

        // invoke the method under test
        Model copy = Model.duplicate(original);

        // basic sanity checks
        assertNotNull("duplicate should not return null for a non‑null argument", copy);
        assertNotSame("duplicate should return a different instance", original, copy);

        // if we managed to set a field, verify that the value was copied
        if (testField != null && testValue != null) {
            Object copiedValue = testField.get(copy);
            assertEquals("field value should be copied", testValue, copiedValue);
        }

        // verify that passing null yields null (the typical contract for a copy method)
        assertNull("duplicate(null) should return null", Model.duplicate(null));
    }
}
