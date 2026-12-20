package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ImportModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ImportModel_getClassName_3_STest {

    @Test
    public void testGetClassName() {
        // Arrange: create an ImportModel and set a known class name
        ImportModel importModel = new ImportModel();
        String expectedClassName = "org.example.MyTestClass";
        importModel.setClassName(expectedClassName);

        // Act: retrieve the class name via the getter
        String actualClassName = importModel.getClassName();

        // Assert: the getter should return the exact value that was set
        assertEquals("The class name returned by getClassName() should match the value set via setClassName()", 
                     expectedClassName, actualClassName);
    }
}
