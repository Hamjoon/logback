package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.ShutdownHookModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ShutdownHookModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() {
        // Provide a minimal Context implementation required by the handler's constructor.
        Context context = new ContextBase();
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(context);

        Class<ShutdownHookModel> supportedClass = handler.getSupportedModelClass();

        // Verify that the returned class is exactly ShutdownHookModel.class
        assertEquals("The supported model class should be ShutdownHookModel.class",
                     ShutdownHookModel.class, supportedClass);

        // Additionally, ensure the returned class is a subclass of Model (type safety check)
        assertTrue("The supported class should be assignable to Model",
                   ch.qos.logback.core.model.Model.class.isAssignableFrom(supportedClass));
    }
}
