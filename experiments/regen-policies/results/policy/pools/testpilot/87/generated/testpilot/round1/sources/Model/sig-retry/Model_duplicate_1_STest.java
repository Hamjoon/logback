package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class Model_duplicate_1_STest {

    @Test
    public void testDuplicate() {
        // 1. duplicate(null) is expected to throw a NullPointerException
        try {
            Model.duplicate(null);
            fail("Model.duplicate(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected behaviour
        }

        // 2. Create a concrete Model instance using the public no‑arg constructor
        Model original = new Model();

        // 3. If the Model class defines a private field called "name", set it via reflection
        //    (the test must not fail if such a field does not exist)
        try {
            java.lang.reflect.Field nameField = Model.class.getDeclaredField("name");
            nameField.setAccessible(true);
            nameField.set(original, "testName");
        } catch (NoSuchFieldException | IllegalAccessException ignored) {
            // The Model class may not have a 'name' field – that's fine for this test.
        }

        // 4. Perform the duplication
        Model copy = Model.duplicate(original);

        // 5. Basic sanity checks
        assertNotNull("duplicate should not return null for a non‑null argument", copy);
        assertNotSame("duplicate must return a new instance", original, copy);
        assertEquals("duplicate must return an instance of the same class",
                     original.getClass(), copy.getClass());

        // 6. Verify that any reflected field values are copied
        try {
            java.lang.reflect.Field nameField = Model.class.getDeclaredField("name");
            nameField.setAccessible(true);
            Object originalValue = nameField.get(original);
            Object copyValue = nameField.get(copy);
            assertEquals("Field 'name' should be copied", originalValue, copyValue);
        } catch (NoSuchFieldException | IllegalAccessException ignored) {
            // If the field does not exist we simply skip this verification.
        }

        // 7. Ensure the copy is independent – mutating the original must not affect the copy
        try {
            java.lang.reflect.Field nameField = Model.class.getDeclaredField("name");
            nameField.setAccessible(true);
            nameField.set(original, "changed");
            Object copyValueAfterChange = nameField.get(copy);
            assertEquals("Copy must retain original field value after source mutation",
                         "testName", copyValueAfterChange);
        } catch (NoSuchFieldException | IllegalAccessException ignored) {
            // If the field does not exist we cannot perform this part of the test.
        }
    }
}
