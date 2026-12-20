package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Objects;

/**
 * Tests for {@link ComponentModel#equals(Object)}.
 *
 * The test covers the contract of {@code equals}:
 * <ul>
 *   <li>reflexivity</li>
 *   <li>symmetry</li>
 *   <li>null comparison</li>
 *   <li>different type comparison</li>
 *   <li>equality based on the {@code className} field</li>
 * </ul>
 */
public class ComponentModel_equals_7_SBTest {

    @Test
    public void testEquals() throws Exception {
        // Create two fresh instances
        ComponentModel a = new ComponentModel();
        ComponentModel b = new ComponentModel();

        // Helper to set the private 'className' field via reflection
        setClassName(a, "com.example.Foo");
        setClassName(b, "com.example.Foo");

        // Reflexive
        assertTrue("Object must be equal to itself", a.equals(a));

        // Symmetric and based on className
        assertTrue("Objects with same className must be equal", a.equals(b));
        assertTrue("Symmetry: b should equal a", b.equals(a));

        // Comparison with null must return false
        assertFalse("Object must not be equal to null", a.equals(null));

        // Comparison with a different type must return false
        assertFalse("Object must not be equal to an instance of another class", a.equals(new Object()));

        // Change className of b – now they must not be equal
        setClassName(b, "com.example.Bar");
        assertFalse("Objects with different className must not be equal", a.equals(b));
        assertFalse("Symmetry after change: b must not equal a", b.equals(a));

        // Verify that equals still respects the super.equals contract.
        // Since ComponentModel extends Object directly in this test environment,
        // super.equals is the default identity check, which we have already exercised.
    }

    /**
     * Uses reflection to set the private {@code className} field of a {@link ComponentModel}
     * instance. This avoids any dependency on the actual API of {@code ComponentModel}
     * (constructor, setter, etc.) which may not be public.
     *
     * @param model the instance whose field should be set
     * @param value the value to assign to {@code className}
     * @throws Exception if reflection fails
     */
    private static void setClassName(ComponentModel model, String value) throws Exception {
        Field field = ComponentModel.class.getDeclaredField("className");
        field.setAccessible(true);
        field.set(model, value);
    }
}
