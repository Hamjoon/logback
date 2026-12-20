package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.ImportModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ImportModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create the handler instance
        ImportModelHandler handler = new ImportModelHandler();

        // Act: invoke the protected method (accessible because the test is in the same package)
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Assert: the returned class must be ImportModel.class
        assertNotNull("Supported model class should not be null", supportedClass);
        assertEquals("Supported model class should be ImportModel.class",
                ImportModel.class, supportedClass);
    }
}
