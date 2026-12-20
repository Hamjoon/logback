package ch.qos.logback.core.sift;

import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SiftModelHandler_getSupportedModelClass_2_SBTest {

    /**
     * Subclass that exposes the protected {@code getSupportedModelClass()} method as public
     * so it can be invoked from the test. It also supplies the required {@link Context}
     * to the {@link SiftModelHandler} constructor.
     */
    private static class ExposedSiftModelHandler extends SiftModelHandler {
        public ExposedSiftModelHandler() {
            // SiftModelHandler requires a Context; use a simple ContextBase implementation.
            super(new ContextBase());
        }

        @Override
        public Class<SiftModel> getSupportedModelClass() {
            // Call the original protected implementation
            return super.getSupportedModelClass();
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        ExposedSiftModelHandler handler = new ExposedSiftModelHandler();
        Class<SiftModel> supportedClass = handler.getSupportedModelClass();

        // Verify that the returned class is exactly SiftModel.class
        assertEquals("The supported model class should be SiftModel.class",
                SiftModel.class, supportedClass);
    }
}
