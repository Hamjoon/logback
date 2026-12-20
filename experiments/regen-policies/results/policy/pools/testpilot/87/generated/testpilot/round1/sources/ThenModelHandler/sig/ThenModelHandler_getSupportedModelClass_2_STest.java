package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.model.conditional.ThenModel;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ThenModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // Create an instance of the handler (uses the default constructor)
        ThenModelHandler handler = new ThenModelHandler();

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
