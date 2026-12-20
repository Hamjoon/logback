package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.DefineModel;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;

/**
 * Test for {@link DefineModelHandler#getSupportedModelClass()}.
 *
 * The original test failed because {@link DefineModelHandler} does not have a no‑arg
 * constructor – it requires a {@link Context} instance.  We provide a minimal
 * {@link ContextBase} implementation, which satisfies the constructor contract
 * without pulling in any external mocking framework.
 */
public class DefineModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // Create a Context required by the handler's constructor
        Context context = new ContextBase();

        // Instantiate the handler with the context
        DefineModelHandler handler = new DefineModelHandler(context);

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
