package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ImportModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ImportModel_setClassName_4_STest {

    @Test
    public void testSetClassName() {
        // Create a fresh ImportModel instance
        ImportModel model = new ImportModel();

        // Verify that the initial class name is null (default state)
        assertNull("Initial className should be null", model.getClassName());

        // Set a non‑null class name and verify the getter returns the same value
        String firstClassName = "com.example.MyClass";
        model.setClassName(firstClassName);
        assertEquals("Class name should be set to the provided value",
                firstClassName, model.getClassName());

        // Set another class name to ensure the field can be overwritten
        String secondClassName = "org.sample.AnotherClass";
        model.setClassName(secondClassName);
        assertEquals("Class name should be updated to the new value",
                secondClassName, model.getClassName());

        // Finally, set the class name to null and verify the getter reflects this
        model.setClassName(null);
        assertNull("Class name should be null after setting null", model.getClassName());
    }
}
