package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.DefineModel;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;

/**
 * Test for {@link DefineModelHandler#getSupportedModelClass()}.
 *
 * The original test failed because {@link DefineModelHandler} does not have a
 * no‑arg constructor – it requires a {@link ch.qos.logback.core.Context}
 * instance.  Using {@link ContextBase}, the default implementation of
 * {@code Context}, fixes the instantiation problem while keeping the test
 * focused on the protected method.
 */
public class DefineModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // Create an instance of the class under test with a concrete Context.
        DefineModelHandler handler = new DefineModelHandler(new ContextBase());

        // Access the protected method via reflection.
        Method method = DefineModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        method.setAccessible(true);

        // Invoke the method and verify the returned class.
        @SuppressWarnings("unchecked")
        Class<DefineModel> returnedClass = (Class<DefineModel>) method.invoke(handler);
        assertEquals(
                "DefineModelHandler#getSupportedModelClass() should return DefineModel.class",
                DefineModel.class,
                returnedClass);
    }
}
