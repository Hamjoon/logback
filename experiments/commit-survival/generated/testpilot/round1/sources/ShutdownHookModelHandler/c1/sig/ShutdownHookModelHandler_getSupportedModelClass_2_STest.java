package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ShutdownHookModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ShutdownHookModelHandler#getSupportedModelClass()}.
 */
public class ShutdownHookModelHandler_getSupportedModelClass_2_STest {

    /**
     * Simple concrete subclass that exposes the protected {@code getSupportedModelClass}
     * method for testing.
     */
    private static class TestHandler extends ShutdownHookModelHandler {
        TestHandler(Context context) {
            super(context);
        }

        Class<ShutdownHookModel> exposeSupportedModelClass() {
            return super.getSupportedModelClass();
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a handler with a mocked Context (the handler does not use it for this method)
        Context mockContext = Mockito.mock(Context.class);
        TestHandler handler = new TestHandler(mockContext);

        // Act: retrieve the supported model class
        Class<ShutdownHookModel> supportedClass = handler.exposeSupportedModelClass();

        // Assert: it must be exactly ShutdownHookModel.class
        assertEquals("The supported model class should be ShutdownHookModel.class",
                ShutdownHookModel.class, supportedClass);
    }
}
