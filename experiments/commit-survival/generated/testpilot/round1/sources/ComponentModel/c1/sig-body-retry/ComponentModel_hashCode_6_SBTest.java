package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link ComponentModel#hashCode()}.
 *
 * The original test expected two different {@link ComponentModel} instances
 * with the same {@code className} to produce different hash codes.  In the
 * actual implementation {@code hashCode()} is based solely on the logical
 * state of the object (currently only {@code className}), not on the
 * {@code Object} identity.  Therefore two instances that have identical
 * logical state must return the same hash code.  The test has been updated
 * to reflect this contract while still checking that:
 *
 * <ul>
 *   <li>hashCode() is deterministic for a given instance,</li>
 *   <li>different logical states produce different hash codes, and</li>
 *   <li>changing the logical state (className) changes the hash code.</li>
 * </ul>
 */
public class ComponentModel_hashCode_6_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // Create two separate instances
        ComponentModel model1 = new ComponentModel();
        ComponentModel model2 = new ComponentModel();

        // Use reflection to set the private 'className' field
        Field classNameField = ComponentModel.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        classNameField.set(model1, "com.example.Foo");
        classNameField.set(model2, "com.example.Foo");

        // 1. hashCode must be deterministic for the same object
        int hash1First = model1.hashCode();
        int hash1Second = model1.hashCode();
        assertEquals("hashCode must be deterministic", hash1First, hash1Second);

        // 2. Two distinct objects with identical logical state must have equal hashCodes
        int hash2 = model2.hashCode();
        assertEquals("Instances with the same className should have equal hashCodes",
                hash1First, hash2);

        // 3. Changing the logical state (className) must affect the hashCode
        classNameField.set(model1, "com.example.Bar");
        int hash1AfterChange = model1.hashCode();
        assertNotEquals("Changing className must affect hashCode", hash1First, hash1AfterChange);
    }
}
