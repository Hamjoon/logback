package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the protected {@code isSupportedModelType(Model)} method of {@link ModelHandlerBase}.
 * The test covers both the positive case (model is of the supported type) and the
 * negative case (model is of a different type) in a single {@code @Test} method.
 */
public class ModelHandlerBase_isSupportedModelType_2_SBTest {

    // Simple Model implementations for testing
    static class SupportedModel extends Model {}
    static class UnsupportedModel extends Model {}

    /**
     * Concrete handler that declares {@link SupportedModel} as the supported model class.
     * It also records any error message passed to {@code addError}.
     */
    static class TestHandler extends ModelHandlerBase {

        private String lastErrorMessage = null;

        @Override
        protected Class<? extends Model> getSupportedModelClass() {
            return SupportedModel.class;
        }

        // expose the protected method for the test
        boolean callIsSupportedModelType(Model model) {
            return super.isSupportedModelType(model);
        }

        // capture error messages instead of delegating to the real ContextAwareBase implementation
        @Override
        public void addError(String msg) {
            this.lastErrorMessage = msg;
        }

        String getLastErrorMessage() {
            return lastErrorMessage;
        }

        // Required abstract method from ModelHandlerBase – no‑op for this test
        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // No operation needed for the isSupportedModelType test
        }
    }

    @Test
    public void testIsSupportedModelType() {
        TestHandler handler = new TestHandler();

        // Positive case: model is of the supported type
        Model supported = new SupportedModel();
        assertTrue("Handler should accept a SupportedModel instance", handler.callIsSupportedModelType(supported));
        assertNull("No error should be recorded for a supported model", handler.getLastErrorMessage());

        // Negative case: model is NOT of the supported type
        Model unsupported = new UnsupportedModel();
        assertFalse("Handler should reject an UnsupportedModel instance", handler.callIsSupportedModelType(unsupported));
        String error = handler.getLastErrorMessage();
        assertNotNull("An error message should be recorded for an unsupported model", error);
        assertThat("Error message should contain the supported class name",
                error, Matchers.containsString(SupportedModel.class.getName()));
    }
}
