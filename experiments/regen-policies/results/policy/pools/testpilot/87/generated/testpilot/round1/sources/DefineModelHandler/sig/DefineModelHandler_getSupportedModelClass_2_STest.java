package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.DefineModel;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;

public class DefineModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // Create a concrete instance of the handler
        DefineModelHandler handler = new DefineModelHandler();

        // Access the protected method via reflection
        Method getSupportedModelClassMethod = DefineModelHandler.class
                .getDeclaredMethod("getSupportedModelClass");
        getSupportedModelClassMethod.setAccessible(true);

        // Invoke the method and verify the returned class
        Class<?> returnedClass = (Class<?>) getSupportedModelClassMethod.invoke(handler);
        assertEquals("DefineModelHandler should support DefineModel class",
                DefineModel.class, returnedClass);
    }
}
