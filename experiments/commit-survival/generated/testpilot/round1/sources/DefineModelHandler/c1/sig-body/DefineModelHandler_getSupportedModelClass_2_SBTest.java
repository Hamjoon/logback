package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.DefineModel;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class DefineModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // Create an anonymous concrete instance of the abstract DefineModelHandler
        DefineModelHandler handler = new DefineModelHandler() {
            // No need to override anything; we just need a concrete instance.
        };

        // Access the protected method via reflection
        Method method = DefineModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        method.setAccessible(true);
        @SuppressWarnings("unchecked")
        Class<DefineModel> result = (Class<DefineModel>) method.invoke(handler);

        // Verify that the returned class is exactly DefineModel.class
        assertEquals("DefineModelHandler should support DefineModel class", DefineModel.class, result);
    }
}
