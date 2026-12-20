package ch.qos.logback.core.model;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class InsertFromJNDIModel_hashCode_9_STest {

    /**
     * Utility that sets a (possibly private) field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException(
                    "Unable to set field '" + fieldName + "' on " + target.getClass().getName(), e);
        }
    }

    @Test
    public void testHashCode() {
        // two freshly created instances should have identical hash codes
        InsertFromJNDIModel m1 = new InsertFromJNDIModel();
        InsertFromJNDIModel m2 = new InsertFromJNDIModel();
        assertEquals("Default instances must produce the same hash code",
                m1.hashCode(), m2.hashCode());

        // hashCode must be stable for the same object
        int first = m1.hashCode();
        int second = m1.hashCode();
        assertEquals("hashCode must be consistent across invocations", first, second);

        // after mutating a significant field the hash code should change
        setField(m1, "name", "myName");
        int afterNameChange = m1.hashCode();
        assertNotEquals("Changing the name should affect the hash code", first, afterNameChange);

        // a second object with the same state must now have the same hash code as the first
        setField(m2, "name", "myName");
        assertEquals("Objects with identical state must have identical hash codes",
                m1.hashCode(), m2.hashCode());

        // further mutation should again change the hash code
        setField(m1, "jndiName", "java:comp/env/myJndi");
        int afterJndiChange = m1.hashCode();
        assertNotEquals("Changing the JNDI name should affect the hash code",
                afterNameChange, afterJndiChange);
    }
}
