package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ImportModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ImportModel_setClassName_4_SBTest {

    @Test
    public void testSetClassName() {
        // Arrange
        ImportModel importModel = new ImportModel();
        String firstClassName = "com.example.FirstClass";
        String secondClassName = "org.sample.SecondClass";

        // Act & Assert 1: set a class name and verify it is stored correctly
        importModel.setClassName(firstClassName);
        assertEquals("Class name should be set to the first value", firstClassName, importModel.getClassName());

        // Act & Assert 2: change the class name and verify the new value overwrites the old one
        importModel.setClassName(secondClassName);
        assertEquals("Class name should be updated to the second value", secondClassName, importModel.getClassName());

        // Act & Assert 3: setting null should result in a null value (if the implementation permits it)
        importModel.setClassName(null);
        assertNull("Class name should be null after setting null", importModel.getClassName());
    }
}
