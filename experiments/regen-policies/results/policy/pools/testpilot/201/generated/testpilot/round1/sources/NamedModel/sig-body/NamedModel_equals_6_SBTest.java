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

        // Two distinct instances with the same name should NOT be equal,
        // because the implementation first checks super.equals (which is
        // Object.equals) and that returns false for different references.
        DummyModel b = new DummyModel("alpha");
        assertFalse("Distinct instances with same name must not be equal", a.equals(b));

        // Two distinct instances with different names must also be unequal.
        DummyModel c = new DummyModel("beta");
        assertFalse("Distinct instances with different names must not be equal", a.equals(c));
    }
}
