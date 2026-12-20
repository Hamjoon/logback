package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;

public class IfModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // Create a minimal Context required by the IfModelHandler constructor
        Context context = new ContextBase();

        // Instantiate the handler with the required Context
        IfModelHandler handler = new IfModelHandler(context);

        // Access the protected method via reflection
        Method getSupportedModelClassMethod = IfModelHandler.class
                .getDeclaredMethod("getSupportedModelClass");
        getSupportedModelClassMethod.setAccessible(true);

        // Invoke the method and verify the returned class
        Class<?> returnedClass = (Class<?>) getSupportedModelClassMethod.invoke(handler);
        assertEquals("The supported model class should be IfModel.class",
                IfModel.class, returnedClass);
    }
}
