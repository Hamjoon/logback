package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class NamedModel_equals_6_SBTest {

    /**
     * Simple concrete subclass of {@link NamedModel} that allows us to set the
     * {@code name} field via reflection (the field is package‑private in the
     * original library). This lets us create distinct instances with controlled
     * state without relying on any public API that may not exist.
     */
    private static class DummyModel extends NamedModel {
        DummyModel(String name) {
            try {
                java.lang.reflect.Field nameField = NamedModel.class.getDeclaredField("name");
                nameField.setAccessible(true);
                nameField.set(this, name);
            } catch (Exception e) {
                throw new RuntimeException("Unable to set name field via reflection", e);
            }
        }
    }

    @Test
    public void testEquals() {
        // Reflexive: an object must be equal to itself.
        DummyModel a = new DummyModel("alpha");
        assertTrue("Object should be equal to itself", a.equals(a));

        // Null comparison must return false.
        assertFalse("Object should not be equal to null", a.equals(null));

        // Comparison with an object of a different class must return false.
        assertFalse("Object should not be equal to an instance of a different class",
                a.equals(new Object()));

        // Two distinct instances with the same name SHOULD be equal,
        // because NamedModel overrides equals to compare the {@code name} field.
        DummyModel b = new DummyModel("alpha");
        assertTrue("Distinct instances with same name must be equal", a.equals(b));
        assertTrue("Equality must be symmetric", b.equals(a));

        // Two distinct instances with different names must be unequal.
        DummyModel c = new DummyModel("beta");
        assertFalse("Distinct instances with different names must not be equal", a.equals(c));
        assertFalse("Equality must be symmetric", c.equals(a));
    }

    @Test
    public void testHashCodeConsistency() {
        DummyModel a = new DummyModel("gamma");
        DummyModel b = new DummyModel("gamma");
        // Equal objects must have the same hash code.
        assertTrue("Equal objects must have identical hash codes", a.equals(b));
        assertEquals("Hash codes of equal objects must match", a.hashCode(), b.hashCode());

        DummyModel c = new DummyModel("delta");
        // Unequal objects may have different hash codes (not required, but we check they are not forced equal).
        if (!a.equals(c)) {
            // It's acceptable for hash codes to collide, but a different value strengthens the test.
            assertNotEquals("Hash codes of unequal objects are expected to differ", a.hashCode(), c.hashCode());
        }
    }
}
