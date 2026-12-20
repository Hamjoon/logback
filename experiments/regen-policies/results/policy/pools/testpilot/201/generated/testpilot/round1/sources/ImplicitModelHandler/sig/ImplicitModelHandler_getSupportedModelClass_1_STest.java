package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ImplicitModelHandler_getSupportedModelClass_1_STest {

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // Create a mock that calls real methods for the abstract class
        ImplicitModelHandler handler = Mockito.mock(ImplicitModelHandler.class, Mockito.CALLS_REAL_METHODS);

        // Access the protected method via reflection
        Method getSupportedModelClass = ImplicitModelHandler.class
                .getDeclaredMethod("getSupportedModelClass");
        getSupportedModelClass.setAccessible(true);

        // Invoke the method
        @SuppressWarnings("unchecked")
        Class<? extends ImplicitModel> result = (Class<? extends ImplicitModel>) getSupportedModelClass.invoke(handler);

        // Verify the result is not null
        assertNotNull("Supported model class should not be null", result);

        // Verify that the returned class is exactly ImplicitModel.class
        assertEquals("Supported model class should be ImplicitModel.class", ImplicitModel.class, result);
    }
}
