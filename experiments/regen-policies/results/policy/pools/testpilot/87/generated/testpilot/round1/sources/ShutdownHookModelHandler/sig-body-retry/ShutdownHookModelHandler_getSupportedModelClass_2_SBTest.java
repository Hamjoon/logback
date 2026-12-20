package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.ShutdownHookModel;
import org.junit.Test;

import static org.junit.Assert.*;

public class ShutdownHookModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Create a minimal Context implementation – ContextBase provides a concrete,
        // no‑op implementation suitable for this test.
        Context context = new ContextBase();

        // Instantiate the handler with the required Context argument.
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(context);

        // The method is protected, but we are in the same package, so we can call it directly.
        Class<ShutdownHookModel> supportedClass = handler.getSupportedModelClass();

        // Verify that the returned class is exactly ShutdownHookModel.class
        assertNotNull("Supported model class should not be null", supportedClass);
        assertEquals("Supported model class should be ShutdownHookModel",
                ShutdownHookModel.class, supportedClass);
    }
}
