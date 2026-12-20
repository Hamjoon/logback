package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.conditional.ThenModel;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link ThenModelHandler#getSupportedModelClass()}.
 */
public class ThenModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a mock Context (required by the handler's constructor)
        Context mockContext = Mockito.mock(Context.class);

        // Act: instantiate the handler and invoke the method under test
        ThenModelHandler handler = new ThenModelHandler(mockContext);
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Assert: the handler must report {@link ThenModel}.class as the supported model class
        assertEquals("Supported model class should be ThenModel.class", ThenModel.class, supportedClass);
    }
}
