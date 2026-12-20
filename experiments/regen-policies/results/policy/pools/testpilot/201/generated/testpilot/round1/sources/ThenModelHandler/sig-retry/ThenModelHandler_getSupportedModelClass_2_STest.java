package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.conditional.ThenModelHandler;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ThenModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a mock Context required by the handler's constructor
        Context context = Mockito.mock(Context.class);

        // Act: instantiate the handler and invoke the protected method (accessible because we are in the same package)
        ThenModelHandler handler = new ThenModelHandler(context);
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Assert: the handler should report ThenModel.class as the supported model class
        assertEquals("Supported model class should be ThenModel", ThenModel.class, supportedClass);
    }
}
