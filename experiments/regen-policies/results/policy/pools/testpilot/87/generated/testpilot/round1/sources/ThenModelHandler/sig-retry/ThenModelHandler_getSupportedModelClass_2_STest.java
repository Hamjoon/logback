package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.conditional.ThenModel;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;

public class ThenModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // Create a mock Context – the constructor of ThenModelHandler requires it,
        // but the method under test does not use the context.
        Context mockContext = mock(Context.class);

        // Instantiate the handler with the mocked Context
        ThenModelHandler handler = new ThenModelHandler(mockContext);

        // Access the protected method via reflection
        Method getSupportedModelClassMethod = ThenModelHandler.class
                .getDeclaredMethod("getSupportedModelClass");
        getSupportedModelClassMethod.setAccessible(true);

        // Invoke the method and capture the result
        @SuppressWarnings("unchecked")
        Class<ThenModel> result = (Class<ThenModel>) getSupportedModelClassMethod.invoke(handler);

        // Verify that the returned class is exactly ThenModel.class
        assertEquals("The supported model class should be ThenModel.class",
                ThenModel.class, result);
    }
}
