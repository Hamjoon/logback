package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link NamedModel#equals(Object)}.
 */
public class NamedModel_equals_6_SBTest {

    /**
     * Simple concrete subclass of {@link NamedModel} used for testing.
     */
    private static class TestNamedModel extends NamedModel {
        TestNamedModel(String name) {
            try {
                Field nameField = NamedModel.class.getDeclaredField("name");
                nameField.setAccessible(true);
                nameField.set(this, name);
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Test
    public void testEquals() {
        // Reflexive
        TestNamedModel a = new TestNamedModel("alpha");
        assertTrue("Object should be equal to itself", a.equals(a));

        // Null comparison
        assertFalse("Object should not be equal to null", a.equals(null));

        // Different class comparison
        assertFalse("Object should not be equal to an instance of another class", a.equals("alpha"));

        // Symmetric and same logical state
        TestNamedModel b = new TestNamedModel("alpha");
        assertTrue("Objects with same name should be equal", a.equals(b));
        assertTrue("Equality should be symmetric", b.equals(a));

        // Different name
        TestNamedModel c = new TestNamedModel("beta");
        assertFalse("Objects with different names should not be equal", a.equals(c));
        assertFalse("Equality should be symmetric for non‑equal objects", c.equals(a));
    }
}
