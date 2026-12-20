package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the protected {@code mirror(Model)} method of {@link InsertFromJNDIModel}.
 * The test creates a source instance, populates all mutable fields via reflection,
 * invokes {@code mirror} on a fresh target instance and then verifies that every
 * field value has been copied correctly.
 */
public class InsertFromJNDIModel_mirror_2_STest {

    @Test
    public void testMirror() throws Exception {
        // Create source model and give it distinct values for every mutable field.
        InsertFromJNDIModel source = new InsertFromJNDIModel();
        Map<String, Object> expectedValues = new HashMap<>();

        for (Field field : InsertFromJNDIModel.class.getDeclaredFields()) {
            // Skip static or final fields – they are not part of the mutable state.
            if (java.lang.reflect.Modifier.isStatic(field.getModifiers())
                    || java.lang.reflect.Modifier.isFinal(field.getModifiers())) {
                continue;
            }
            field.setAccessible(true);
            Class<?> type = field.getType();
            Object value;
            if (type == String.class) {
                value = "src-" + field.getName();
            } else if (type == boolean.class) {
                value = true;
            } else if (type == int.class) {
                value = 42;
            } else if (type == long.class) {
                value = 123L;
            } else if (type == double.class) {
                value = 3.14;
            } else if (type == float.class) {
                value = 2.71f;
            } else {
                // For any other reference type, just use a generic Object.
                value = new Object();
            }
            field.set(source, value);
            expectedValues.put(field.getName(), value);
        }

        // Create a fresh target model and invoke the protected mirror method.
        InsertFromJNDIModel target = new InsertFromJNDIModel();
        // The method is protected and we are in the same package, so we can call it directly.
        target.mirror(source);

        // Verify that each mutable field has been copied from source to target.
        for (Field field : InsertFromJNDIModel.class.getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(field.getModifiers())
                    || java.lang.reflect.Modifier.isFinal(field.getModifiers())) {
                continue;
            }
            field.setAccessible(true);
            Object expected = expectedValues.get(field.getName());
            Object actual = field.get(target);
            assertEquals("Field '" + field.getName() + "' was not mirrored correctly",
                    expected, actual);
        }
    }
}
