package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class AppenderRefModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // Provide a concrete Context implementation required by the handler's constructor
        Context context = new ContextBase();
        AppenderRefModelHandler handler = new AppenderRefModelHandler(context);

        // Access the protected method via reflection
        Method getSupportedModelClass = AppenderRefModelHandler.class
                .getDeclaredMethod("getSupportedModelClass");
        getSupportedModelClass.setAccessible(true);

        // Invoke the method and capture the result
        @SuppressWarnings("unchecked")
        Class<? extends AppenderRefModel> result =
                (Class<? extends AppenderRefModel>) getSupportedModelClass.invoke(handler);

        // Verify that the returned class is exactly AppenderRefModel.class
        assertEquals("The supported model class should be AppenderRefModel",
                AppenderRefModel.class, result);
    }
}
