package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.ImportModel;
import org.junit.Test;

import static org.junit.Assert.*;

public class ImportModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a Context (required by the ImportModelHandler constructor)
        ContextBase context = new ContextBase();
        ImportModelHandler handler = new ImportModelHandler(context);

        // Act: invoke the protected method (accessible because the test is in the same package)
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Assert: the returned class must be ImportModel.class
        assertNotNull("Supported model class should not be null", supportedClass);
        assertEquals("Supported model class should be ImportModel.class",
                ImportModel.class, supportedClass);
    }
}
