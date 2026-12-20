package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ImportModel;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ImportModel_mirror_2_STest {

    @Test
    public void testMirror() throws Exception {
        // create two distinct instances
        ImportModel source = new ImportModel();
        ImportModel target = new ImportModel();

        // collect all non‑static, non‑final instance fields from ImportModel and its super‑classes
        List<Field> fields = new ArrayList<>();
        Class<?> cls = ImportModel.class;
        while (cls != null && cls != Object.class) {
            for (Field f : cls.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) || Modifier.isFinal(f.getModifiers())) {
                    continue; // ignore static/final fields
                }
                f.setAccessible(true);
                fields.add(f);
            }
            cls = cls.getSuperclass();
        }

        // assign deterministic test values to the source fields
        for (Field f : fields) {
            Class<?> type = f.getType();
            Object testValue = defaultValueFor(type);
            f.set(source, testValue);
        }

        // invoke the protected mirror method (visible because test class is in the same package)
        target.mirror(source);

        // verify that every *mirrored* field has been copied correctly
        // The ImportModel class deliberately does NOT copy the 'handled' flag (it is
        // managed internally).  Therefore we skip that field in the verification.
        for (Field f : fields) {
            if ("handled".equals(f.getName())) {
                // skip fields that are intentionally not mirrored
                continue;
            }
            Object expected = f.get(source);
            Object actual   = f.get(target);
            assertEquals("Field '" + f.getName() + "' was not mirrored correctly", expected, actual);
        }
    }

    /**
     * Returns a simple deterministic value for the given type.
     * For unsupported reference types we return {@code null}.
     */
    private Object defaultValueFor(Class<?> type) {
        if (type == boolean.class || type == Boolean.class) {
            return true;
        }
        if (type == byte.class || type == Byte.class) {
            return (byte) 1;
        }
        if (type == short.class || type == Short.class) {
            return (short) 2;
        }
        if (type == int.class || type == Integer.class) {
            return 42;
        }
        if (type == long.class || type == Long.class) {
            return 42L;
        }
        if (type == float.class || type == Float.class) {
            return 3.14f;
        }
        if (type == double.class || type == Double.class) {
            return 6.28d;
        }
        if (type == char.class || type == Character.class) {
            return 'c';
        }
        if (type == String.class) {
            return "testValue";
        }
        // For any other reference type we simply use null – the mirror method should still copy the reference.
        return null;
    }
}
