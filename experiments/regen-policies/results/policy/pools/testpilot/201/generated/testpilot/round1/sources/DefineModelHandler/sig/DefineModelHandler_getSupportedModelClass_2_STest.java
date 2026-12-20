package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.DefineModel;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class DefineModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // Create an instance of the handler. The default constructor is public in the
        // Logback source; if it were not, we could obtain it via reflection as well.
        DefineModelHandler handler = new DefineModelHandler();

        // Access the protected method via reflection.
        Method getSupportedModelClassMethod = DefineModelHandler.class
                .getDeclaredMethod("getSupportedModelClass");
        getSupportedModelClassMethod.setAccessible(true);

        // Invoke the method and capture the result.
        @SuppressWarnings("unchecked")
        Class<DefineModel> result = (Class<DefineModel>) getSupportedModelClassMethod.invoke(handler);

        // Verify that the returned class is exactly DefineModel.class.
        assertEquals("DefineModelHandler should support DefineModel class",
                DefineModel.class, result);
    }
}
