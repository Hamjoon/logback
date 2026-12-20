package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code mirror(Model)} method of {@link InsertFromJNDIModel}.
 * The test creates two instances, populates the source instance with distinct
 * values for every non‑static, non‑final field via reflection, invokes the
 * {@code mirror} method on the target instance and finally asserts that all
 * fields have been copied correctly.
 */
public class InsertFromJNDIModel_mirror_2_STest {

    @Test
    public void testMirror() throws Exception {
        // create source and target instances
        InsertFromJNDIModel source = new InsertFromJNDIModel();
        InsertFromJNDIModel target = new InsertFromJNDIModel();

        // Populate every non‑static, non‑final field of the source with a distinct value
        for (Field field : InsertFromJNDIModel.class.getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(field.getModifiers())
                    || java.lang.reflect.Modifier.isFinal(field.getModifiers())) {
                continue; // skip static/final fields
            }
            field.setAccessible(true);
            Class<?> type = field.getType();
            Object value;
            if (type == boolean.class) {
                value = true;
            } else if (type == byte.class) {
                value = (byte) 1;
            } else if (type == char.class) {
                value = 'a';
            } else if (type == short.class) {
                value = (short) 2;
            } else if (type == int.class) {
                value = 3;
            } else if (type == long.class) {
                value = 4L;
            } else if (type == float.class) {
                value = 5.0f;
            } else if (type == double.class) {
                value = 6.0;
            } else if (type == String.class) {
                value = "testValueFor_" + field.getName();
            } else {
                // For reference types we simply use null – the mirror method should copy null as‑is
                value = null;
            }
            field.set(source, value);
        }

        // Invoke the protected mirror method via reflection
        Method mirrorMethod = InsertFromJNDIModel.class.getDeclaredMethod("mirror", Model.class);
        mirrorMethod.setAccessible(true);
        mirrorMethod.invoke(target, source);

        // Verify that every field has been copied from source to target
        for (Field field : InsertFromJNDIModel.class.getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(field.getModifiers())
                    || java.lang.reflect.Modifier.isFinal(field.getModifiers())) {
                continue;
            }
            field.setAccessible(true);
            Object sourceValue = field.get(source);
            Object targetValue = field.get(target);
            assertEquals("Field '" + field.getName() + "' was not mirrored correctly",
                    sourceValue, targetValue);
        }
    }
}
