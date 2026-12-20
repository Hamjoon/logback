package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.ShutdownHookModel;
import org.junit.Test;

import static org.junit.Assert.*;

public class ShutdownHookModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create an instance of the handler with a minimal Context implementation
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(new ContextBase());

        // Act: invoke the method under test
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Assert: verify that the returned class is exactly ShutdownHookModel.class
        assertEquals(ShutdownHookModel.class, supportedClass);
    }
}
