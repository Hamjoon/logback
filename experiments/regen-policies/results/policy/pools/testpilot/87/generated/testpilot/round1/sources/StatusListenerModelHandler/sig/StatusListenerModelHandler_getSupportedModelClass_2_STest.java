package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.StatusListenerModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link StatusListenerModelHandler#getSupportedModelClass()}.
 */
public class StatusListenerModelHandler_getSupportedModelClass_2_STest {

    /**
     * A concrete subclass that exposes the protected {@code getSupportedModelClass}
     * method for testing.
     */
    private static class ExposedHandler extends StatusListenerModelHandler {
        ExposedHandler(Context context) {
            super(context);
        }

        Class<?> exposeSupportedModelClass() {
            return getSupportedModelClass();
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a mock Context and the test handler
        Context mockContext = Mockito.mock(Context.class);
        ExposedHandler handler = new ExposedHandler(mockContext);

        // Act: invoke the protected method via the exposing subclass
        Class<?> supportedClass = handler.exposeSupportedModelClass();

        // Assert: the returned class must be StatusListenerModel.class
        assertEquals("The supported model class should be StatusListenerModel.class",
                StatusListenerModel.class, supportedClass);
    }
}
