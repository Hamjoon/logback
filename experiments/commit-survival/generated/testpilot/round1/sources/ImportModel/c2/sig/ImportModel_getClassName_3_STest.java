package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ImportModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ImportModel_getClassName_3_STest {

    @Test
    public void testGetClassName() {
        // Create a fresh ImportModel instance
        ImportModel importModel = new ImportModel();

        // By default the class name should be null
        assertNull("Class name should be null before it is set", importModel.getClassName());

        // Set a class name and verify that the getter returns the same value
        String expectedClassName = "com.example.MyClass";
        importModel.setClassName(expectedClassName);
        assertEquals("Getter should return the class name that was set", expectedClassName, importModel.getClassName());
    }
}
