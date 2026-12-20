package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code isSupportedModelType(Model)} method of {@link ModelHandlerBase}.
 */
public class ModelHandlerBase_isSupportedModelType_2_STest {

    @Test
    public void testIsSupportedModelType() {
        // two distinct mock Model instances
        Model supportedModel = Mockito.mock(Model.class);
        Model unsupportedModel = Mockito.mock(Model.class);

        // a handler that declares support for the concrete class of {@code supportedModel}
        TestHandler handler = new TestHandler(supportedModel.getClass());

        // the supported model must be recognised
        assertTrue("Supported model should be reported as supported",
                handler.isSupported(supportedModel));

        // a different model must be rejected
        assertFalse("Unsupported model should be reported as not supported",
                handler.isSupported(unsupportedModel));
    }

    /**
     * Minimal concrete subclass that exposes the protected method for testing.
     */
    private static class TestHandler extends ModelHandlerBase {
        private final Class<? extends Model> supportedClass;

        TestHandler(Class<? extends Model> supportedClass) {
            // ModelHandlerBase requires a Context; we provide a mock.
            super(Mockito.mock(Context.class));
            this.supportedClass = supportedClass;
        }

        @Override
        protected Class<? extends Model> getSupportedModelClass() {
            return supportedClass;
        }

        // The abstract methods of ModelHandlerBase are implemented as no‑ops.
        @Override
        public void startElement(Model model) {
            // no‑op
        }

        @Override
        public void endElement(Model model) {
            // no‑op
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // no‑op
        }

        /**
         * Public wrapper that delegates to the protected method under test.
         */
        public boolean isSupported(Model model) {
            return super.isSupportedModelType(model);
        }
    }
}
