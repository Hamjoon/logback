package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.util.*;

/**
 * Tests the protected {@code mirror(Model)} method of {@link Model}.
 * The test creates two {@code Model} instances, populates all non‑static
 * fields of the source instance via reflection, invokes {@code mirror}
 * on the target instance and finally verifies that every field has been
 * copied correctly.
 */
public class Model_mirror_3_STest {

    @Test
    public void testMirror() throws Exception {
        // Create two independent Model instances
        Model source = new Model();
        Model target = new Model();

        // Prepare a map of sample values for each primitive / common reference type
        Map<Class<?>, Object> sampleValues = new HashMap<>();
        sampleValues.put(byte.class, (byte) 0x1);
        sampleValues.put(short.class, (short) 2);
        sampleValues.put(int.class, 42);
        sampleValues.put(long.class, 123456789L);
        sampleValues.put(float.class, 3.14f);
        sampleValues.put(double.class, 2.71828);
        sampleValues.put(char.class, 'x');
        sampleValues.put(boolean.class, true);
        sampleValues.put(String.class, "sampleString");
        sampleValues.put(Object.class, new Object());

        // Populate every non‑static field of the source instance
        Class<?> clazz = Model.class;
        while (clazz != null) {
            for (Field field : clazz.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(field.getModifiers())) {
                    continue; // ignore static fields
                }
                field.setAccessible(true);
                Class<?> type = field.getType();

                Object value = sampleValues.get(type);
                if (value == null) {
                    // Not a primitive we have a sample for – create a sensible default
                    if (!type.isPrimitive()) {
                        if (List.class.isAssignableFrom(type)) {
                            value = new ArrayList<>();
                        } else if (Set.class.isAssignableFrom(type)) {
                            value = new HashSet<>();
                        } else if (Map.class.isAssignableFrom(type)) {
                            value = new HashMap<>();
                        } else if (Collection.class.isAssignableFrom(type)) {
                            value = new ArrayList<>();
                        } else if (type.isArray()) {
                            value = Array.newInstance(type.getComponentType(), 0);
                        } else {
                            // Try to instantiate via a no‑arg constructor; if that fails, leave null
                            try {
                                value = type.getDeclaredConstructor().newInstance();
                            } catch (Exception ignored) {
                                value = null;
                            }
                        }
                    } else {
                        // Primitive defaults (zero / false) – already covered below
                        if (type == byte.class) value = (byte) 0;
                        else if (type == short.class) value = (short) 0;
                        else if (type == int.class) value = 0;
                        else if (type == long.class) value = 0L;
                        else if (type == float.class) value = 0f;
                        else if (type == double.class) value = 0d;
                        else if (type == char.class) value = '\0';
                        else if (type == boolean.class) value = false;
                    }
                }
                field.set(source, value);
            }
            clazz = clazz.getSuperclass();
        }

        // Invoke the protected mirror method (accessible because we are in the same package)
        target.mirror(source);

        // Verify that each field in target now equals the corresponding field in source
        clazz = Model.class;
        while (clazz != null) {
            for (Field field : clazz.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                field.setAccessible(true);
                Object expected = field.get(source);
                Object actual = field.get(target);
                assertEquals("Field '" + field.getName() + "' was not mirrored correctly",
                             expected, actual);
            }
            clazz = clazz.getSuperclass();
        }
    }
}
