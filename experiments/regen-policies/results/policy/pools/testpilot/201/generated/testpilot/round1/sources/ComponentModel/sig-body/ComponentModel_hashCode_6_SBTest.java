package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link ComponentModel#hashCode()}.
 */
public class ComponentModel_hashCode_6_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // Two fresh instances – both have a null className initially.
        ComponentModel m1 = new ComponentModel();
        ComponentModel m2 = new ComponentModel();

        // hashCode should be consistent on the same object.
        int h1First = m1.hashCode();
        int h1Second = m1.hashCode();
        assertEquals("hashCode must be consistent on repeated calls", h1First, h1Second);

        // With identical (null) state the hash codes must be equal.
        assertEquals("Two objects with identical state should have equal hashCode", m1.hashCode(), m2.hashCode());

        // Use reflection to set the private 'className' field.
        Field classNameField = ComponentModel.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        classNameField.set(m1, "com.example.Foo");
        classNameField.set(m2, "com.example.Foo");

        // After giving both objects the same className they must still have equal hash codes.
        assertEquals("Objects with same className should have equal hashCode", m1.hashCode(), m2.hashCode());

        // Change the className of the second object.
        classNameField.set(m2, "com.example.Bar");

        // Now the hash codes should differ (very unlikely to collide).
        assertNotEquals("Objects with different className should have different hashCode", m1.hashCode(), m2.hashCode());
    }
}
