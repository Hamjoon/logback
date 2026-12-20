package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ImportModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ImportModel_getClassName_3_STest {

    @Test
    public void testGetClassName() {
        // Create a fresh ImportModel instance – the class name should be null initially.
        ImportModel importModel = new ImportModel();
        assertNull("Class name should be null before it is set", importModel.getClassName());

        // Define a sample fully‑qualified class name and set it on the model.
        String expectedClassName = "ch.qos.logback.core.Appender";
        importModel.setClassName(expectedClassName);

        // Verify that getClassName returns exactly the value that was set.
        assertEquals("getClassName should return the value set via setClassName",
                     expectedClassName, importModel.getClassName());
    }
}
