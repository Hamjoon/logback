package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ShutdownHookModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ShutdownHookModelHandler_getSupportedModelClass_2_STest {

    // Minimal concrete subclass to expose the protected method
    private static class TestHandler extends ShutdownHookModelHandler {

        public TestHandler(Context context) {
            super(context);
        }

        @Override
        public void handle(ShutdownHookModel model, Context context) {
            // No‑op for this test
        }

        public Class<ShutdownHookModel> exposeGetSupportedModelClass() {
            return super.getSupportedModelClass();
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        Context context = new ContextBase();          // simple concrete Context implementation
        TestHandler handler = new TestHandler(context);
        Class<ShutdownHookModel> supportedClass = handler.exposeGetSupportedModelClass();
        assertEquals("The supported model class should be ShutdownHookModel.class",
                     ShutdownHookModel.class, supportedClass);
    }
}
