package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;

public class ImportModelHandler_getSupportedModelClass_2_SBTest {

    /**
     * A concrete subclass of {@link ImportModelHandler} that exposes the protected
     * {@code getSupportedModelClass()} method via a public wrapper.
     */
    private static class TestImportModelHandler extends ImportModelHandler {

        /**
         * Calls the {@link ImportModelHandler} constructor that requires a {@link Context}.
         */
        public TestImportModelHandler() {
            super(new ContextBase());
        }

        @Override
        protected void handle(ImportModel model, Context context) {
            // No‑op implementation – not needed for this test.
        }

        /**
         * Exposes the protected method for testing.
         *
         * @return the class object returned by {@code ImportModelHandler#getSupportedModelClass()}
         */
        public Class<ImportModel> exposeSupportedModelClass() {
            return super.getSupportedModelClass();
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        TestImportModelHandler handler = new TestImportModelHandler();
        Class<ImportModel> supportedClass = handler.exposeSupportedModelClass();

        // The handler should report ImportModel.class as the supported model type.
        assertEquals("ImportModelHandler should support ImportModel.class",
                ImportModel.class, supportedClass);
    }
}
