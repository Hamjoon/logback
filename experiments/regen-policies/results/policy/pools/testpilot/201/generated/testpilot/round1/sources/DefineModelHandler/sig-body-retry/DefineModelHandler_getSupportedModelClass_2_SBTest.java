package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.DefineModel;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class DefineModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // Create an instance of the class under test, providing a minimal Context implementation.
        DefineModelHandler handler = new DefineModelHandler(new ContextBase());

        // Access the protected method via reflection.
        Method getSupportedModelClassMethod = DefineModelHandler.class
                .getDeclaredMethod("getSupportedModelClass");
        getSupportedModelClassMethod.setAccessible(true);

        // Invoke the method and capture the result.
        @SuppressWarnings("unchecked")
        Class<DefineModel> result = (Class<DefineModel>) getSupportedModelClassMethod.invoke(handler);

        // Verify that the returned class is exactly DefineModel.class.
        assertEquals("DefineModelHandler#getSupportedModelClass() should return DefineModel.class",
                DefineModel.class, result);
    }
}
