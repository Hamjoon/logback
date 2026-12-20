package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.conditional.ThenModel;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import org.mockito.Mockito;

public class ThenModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a mock Context (ThenModelHandler expects a Context in its constructor)
        Context mockContext = Mockito.mock(Context.class);
        ThenModelHandler handler = new ThenModelHandler(mockContext);

        // Act: retrieve the supported model class
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Assert: it must be ThenModel.class
        assertEquals(ThenModel.class, supportedClass);
    }
}
