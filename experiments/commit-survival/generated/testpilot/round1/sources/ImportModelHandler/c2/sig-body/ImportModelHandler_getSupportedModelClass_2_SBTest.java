package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ImportModel;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;

public class ImportModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a mock Context required by the handler's constructor
        Context mockContext = Mockito.mock(Context.class);

        // Act: instantiate the handler and invoke the method under test
        ImportModelHandler handler = new ImportModelHandler(mockContext);
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Assert: the returned class must be ImportModel.class
        assertEquals(ImportModel.class, supportedClass);
    }
}
