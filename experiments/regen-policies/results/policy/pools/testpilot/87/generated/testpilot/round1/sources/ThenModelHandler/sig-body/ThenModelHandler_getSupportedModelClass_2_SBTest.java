package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.conditional.ThenModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ThenModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a mock Context required by the ThenModelHandler constructor
        Context mockContext = Mockito.mock(Context.class);
        ThenModelHandler handler = new ThenModelHandler(mockContext);

        // Act: invoke the method under test
        Class<?> result = handler.getSupportedModelClass();

        // Assert: the returned class should be ThenModel.class
        assertEquals("ThenModelHandler should support ThenModel class", ThenModel.class, result);
    }
}
