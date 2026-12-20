package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.DefineModel;
import org.junit.Test;

import static org.junit.Assert.*;

public class DefineModelHandler_getSupportedModelClass_2_SBTest {

    /**
     * Subclass that supplies a {@link ch.qos.logback.core.Context} instance required by
     * {@link DefineModelHandler}'s constructor and exposes the protected
     * {@code getSupportedModelClass()} method as a public method so it can be invoked
     * from the test.
     */
    private static class TestDefineModelHandler extends DefineModelHandler {

        /** Create the handler with a minimal {@link ContextBase} implementation. */
        TestDefineModelHandler() {
            super(new ContextBase());
        }

        /** Expose the protected method for testing. */
        public Class<? extends DefineModel> exposeGetSupportedModelClass() {
            return super.getSupportedModelClass();
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        TestDefineModelHandler handler = new TestDefineModelHandler();
        Class<? extends DefineModel> result = handler.exposeGetSupportedModelClass();
        assertEquals("DefineModelHandler should support DefineModel class",
                DefineModel.class, result);
    }
}
