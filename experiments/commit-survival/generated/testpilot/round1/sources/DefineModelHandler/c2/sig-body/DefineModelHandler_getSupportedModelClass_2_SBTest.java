package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.DefineModel;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;

public class DefineModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // Create an instance of the class under test.
        DefineModelHandler handler = new DefineModelHandler();

        // Access the protected method via reflection.
        Method method = DefineModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        method.setAccessible(true);

        // Invoke the method and verify the returned class.
        @SuppressWarnings("unchecked")
        Class<DefineModel> returnedClass = (Class<DefineModel>) method.invoke(handler);
        assertEquals("DefineModelHandler#getSupportedModelClass() should return DefineModel.class",
                DefineModel.class, returnedClass);
    }
}
