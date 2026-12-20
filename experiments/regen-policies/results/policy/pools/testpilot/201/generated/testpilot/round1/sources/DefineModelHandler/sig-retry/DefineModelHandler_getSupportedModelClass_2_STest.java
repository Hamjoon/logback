package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.DefineModel;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class DefineModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // DefineModelHandler requires a Context instance. Use the simple concrete
        // implementation ContextBase provided by Logback.
        Context context = new ContextBase();
        DefineModelHandler handler = new DefineModelHandler(context);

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
