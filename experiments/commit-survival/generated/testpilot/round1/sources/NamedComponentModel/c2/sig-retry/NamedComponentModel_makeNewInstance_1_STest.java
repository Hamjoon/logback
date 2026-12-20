package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class NamedComponentModel_makeNewInstance_1_STest {

    // Subclass that exposes the protected makeNewInstance() method
    private static class TestModel extends NamedComponentModel {
        public NamedComponentModel callMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() throws Exception {
        // Create an original instance and give it a non‑default state
        TestModel original = new TestModel();

        // Try to set the "name" property via a setter if it exists,
        // otherwise set the private field directly.
        try {
            original.getClass()
                    .getMethod("setName", String.class)
                    .invoke(original, "original");
        } catch (NoSuchMethodException ignored) {
            java.lang.reflect.Field nameField = NamedComponentModel.class.getDeclaredField("name");
            nameField.setAccessible(true);
            nameField.set(original, "original");
        }

        // Invoke the method under test
        NamedComponentModel newInstance = original.callMakeNewInstance();

        // Verify a new, distinct object is returned
        assertNotSame("makeNewInstance should return a different object", original, newInstance);

        // The implementation of makeNewInstance in NamedComponentModel returns a
        // plain NamedComponentModel instance, not the concrete subclass.
        // Adjust the expectation accordingly.
        assertEquals("Returned instance should be of NamedComponentModel class",
                NamedComponentModel.class, newInstance.getClass());

        // The new instance must have default (null) values for its fields
        java.lang.reflect.Field nameField = NamedComponentModel.class.getDeclaredField("name");
        nameField.setAccessible(true);
        Object nameValue = nameField.get(newInstance);
        assertNull("New instance should have a null name", nameValue);
    }
}
