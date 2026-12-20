package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class IfModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // Create a minimal Context required by the IfModelHandler constructor
        Context context = new ContextBase();

        // Instantiate the handler with the required Context argument
        IfModelHandler handler = new IfModelHandler(context);

        // Access the protected method via reflection
        Method method = IfModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        method.setAccessible(true);

        // Invoke the method and capture the result
        @SuppressWarnings("unchecked")
        Class<IfModel> result = (Class<IfModel>) method.invoke(handler);

        // Verify that the returned class is exactly IfModel.class
        assertEquals("The supported model class should be IfModel.class", IfModel.class, result);
    }
}
