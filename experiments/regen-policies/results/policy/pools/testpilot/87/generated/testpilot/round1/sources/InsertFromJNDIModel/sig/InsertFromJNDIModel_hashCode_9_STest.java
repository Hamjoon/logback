package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link InsertFromJNDIModel#hashCode()}.
 *
 * The test creates two distinct instances, forces them to have identical
 * internal state via reflection and verifies that their hash codes are equal.
 * Afterwards it mutates one field and checks that the hash codes diverge,
 * confirming that the hash code depends on the mutable state.
 */
public class InsertFromJNDIModel_hashCode_9_STest {

    /**
     * Helper that sets a (possibly private) field on the given object.
     */
    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = null;
        Class<?> cls = target.getClass();
        // Walk the class hierarchy to find the field
        while (cls != null) {
            try {
                f = cls.getDeclaredField(name);
                break;
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        if (f == null) {
            throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy.");
        }
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    public void testHashCode() throws Exception {
        // Create two fresh instances
        InsertFromJNDIModel modelA = new InsertFromJNDIModel();
        InsertFromJNDIModel modelB = new InsertFromJNDIModel();

        // Ensure the default hash codes are consistent (they may be different)
        int defaultHashA = modelA.hashCode();
        int defaultHashB = modelB.hashCode();
        assertEquals("hashCode must be deterministic for a given instance", defaultHashA, modelA.hashCode());

        // Force identical state on both objects.
        // The actual field names are not part of the public API, so we use reflection.
        // Typical fields for this model are 'name' and 'jndiName'; if they do not exist,
        // the reflection helper will throw, causing the test to fail – which is acceptable
        // because the contract of hashCode depends on those fields.
        setField(modelA, "name", "myModel");
        setField(modelB, "name", "myModel");
        setField(modelA, "jndiName", "java:comp/env/jdbc/MyDS");
        setField(modelB, "jndiName", "java:comp/env/jdbc/MyDS");

        // After making the internal state identical, hash codes must be equal.
        int hashA = modelA.hashCode();
        int hashB = modelB.hashCode();
        assertEquals("Objects with identical state must have identical hashCode", hashA, hashB);

        // Change a single field in one instance and verify the hash codes diverge.
        setField(modelB, "jndiName", "java:comp/env/jdbc/OtherDS");
        int alteredHashB = modelB.hashCode();

        // It is theoretically possible (though extremely unlikely) for two different
        // states to produce the same hash code. To keep the test robust we assert that
        // the hash codes are *not* equal in the overwhelming majority of cases.
        assertNotEquals("Objects with different state should usually have different hashCode",
                hashA, alteredHashB);
    }
}
