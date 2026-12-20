package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ImportModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ImportModel_setClassName_4_STest {

    @Test
    public void testSetClassName() {
        // Arrange: create a fresh ImportModel instance
        ImportModel model = new ImportModel();

        // Act & Assert: set a non‑null class name and verify it is stored correctly
        String firstName = "com.example.FirstClass";
        model.setClassName(firstName);
        assertEquals("The class name should match the value set first", firstName, model.getClassName());

        // Act & Assert: change the class name and verify the new value overwrites the old one
        String secondName = "org.sample.SecondClass";
        model.setClassName(secondName);
        assertEquals("The class name should be updated to the second value", secondName, model.getClassName());

        // Act & Assert: set the class name to null and verify the getter returns null
        model.setClassName(null);
        assertNull("The class name should be null after setting null", model.getClassName());
    }
}
