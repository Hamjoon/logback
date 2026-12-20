package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class DefineModelHandler_getSupportedModelClass_2_STest {

    /**
     * Verify that {@code DefineModelHandler#getSupportedModelClass()} returns the exact
     * {@code DefineModel.class}. The method is {@code protected}, therefore we access it
     * via reflection on a concrete (anonymous) subclass of {@code DefineModelHandler}.
     */
    @Test
    public void testGetSupportedModelClass() throws Exception {
        // Create a minimal concrete subclass – the only abstract method to implement is
        // {@code handle(DefineModel, Context)} which is irrelevant for this test.
        Context ctx = new ContextBase();
        DefineModelHandler handler = new DefineModelHandler(ctx) {
            @Override
            public void handle(DefineModel model, Context context) {
                // no‑op for test purposes
            }
        };

        // Use reflection to obtain the protected method.
        Method m = DefineModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        m.setAccessible(true);

        // Invoke the method on our handler instance.
        @SuppressWarnings("unchecked")
        Class<DefineModel> result = (Class<DefineModel>) m.invoke(handler);

        // Assert that the returned class is exactly DefineModel.class.
        assertEquals("DefineModelHandler should support DefineModel class",
                DefineModel.class, result);
    }
}
