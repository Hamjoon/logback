package ch.qos.logback.core.model;

import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SerializeModelModel_equals_4_STest {

    @Test
    public void testEquals() throws Exception {
        // create two fresh instances
        SerializeModelModel m1 = new SerializeModelModel();
        SerializeModelModel m2 = new SerializeModelModel();

        // set identical field values via reflection (avoids reliance on setters)
        setField(m1, "className", "com.example.MyClass");
        setField(m2, "className", "com.example.MyClass");

        setField(m1, "file", "output.log");
        setField(m2, "file", "output.log");

        setField(m1, "append", Boolean.TRUE);
        setField(m2, "append", Boolean.TRUE);

        setField(m1, "bufferSize", Integer.valueOf(8192));
        setField(m2, "bufferSize", Integer.valueOf(8192));

        // objects with identical state must be equal and have the same hash code
        assertTrue(m1.equals(m2));
        assertTrue(m2.equals(m1));
        assertEquals(m1.hashCode(), m2.hashCode());

        // change a single field – equality must break
        setField(m2, "bufferSize", Integer.valueOf(4096));
        assertFalse(m1.equals(m2));
        assertFalse(m2.equals(m1));

        // equals must return false for null and for objects of other types
        assertFalse(m1.equals(null));
        assertFalse(m1.equals("some string"));
    }

    /**
     * Helper that sets a private field reflectively, walking up the class hierarchy
     * if the field is declared in a superclass.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Class<?> clazz = target.getClass();
        Field field = null;
        // Walk up the hierarchy until we find the field or run out of classes
        while (clazz != null) {
            try {
                field = clazz.getDeclaredField(fieldName);
                break; // found it
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            }
        }
        if (field == null) {
            throw new NoSuchFieldException(
                "Field '" + fieldName + "' not found in class hierarchy of " + target.getClass());
        }
        field.setAccessible(true);
        field.set(target, value);
    }
}
