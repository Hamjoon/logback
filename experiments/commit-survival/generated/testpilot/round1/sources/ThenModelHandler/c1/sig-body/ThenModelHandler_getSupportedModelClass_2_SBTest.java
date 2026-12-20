package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ThenModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a mock ModelInterpretationContext (required by the handler's constructor)
        ModelInterpretationContext mockContext = Mockito.mock(ModelInterpretationContext.class);

        // Act: instantiate the handler and invoke getSupportedModelClass()
        ThenModelHandler handler = new ThenModelHandler(mockContext);
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Assert: the returned class should be exactly ThenModel.class
        assertEquals("ThenModelHandler should support ThenModel class", ThenModel.class, supportedClass);
    }
}
