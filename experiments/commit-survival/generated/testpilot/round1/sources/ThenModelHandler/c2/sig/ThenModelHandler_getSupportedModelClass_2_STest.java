package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.conditional.ThenModel;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link ThenModelHandler#getSupportedModelClass()}.
 */
public class ThenModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a mock Context required by the handler's constructor
        Context mockContext = Mockito.mock(Context.class);

        // Act: instantiate the handler and invoke the protected method (accessible because
        // this test class is in the same package)
        ThenModelHandler handler = new ThenModelHandler(mockContext);
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Assert: the handler should report ThenModel.class as the supported model class
        assertEquals("ThenModelHandler should support ThenModel class", ThenModel.class, supportedClass);
    }
}
