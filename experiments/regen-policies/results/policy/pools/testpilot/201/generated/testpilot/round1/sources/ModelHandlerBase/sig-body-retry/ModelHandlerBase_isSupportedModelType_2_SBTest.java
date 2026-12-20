package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the protected {@code isSupportedModelType(Model)} method of {@link ModelHandlerBase}.
 */
public class ModelHandlerBase_isSupportedModelType_2_SBTest {

    // Simple Model implementations for the test
    static class SupportedModel extends Model {
        // no‑op – just a marker
    }

    static class UnsupportedModel extends Model {
        // no‑op – just a marker
    }

    /**
     * Concrete handler that declares {@link SupportedModel} as the supported type.
     * It also captures the last error message so the test can assert on it.
     */
    static class TestHandler extends ModelHandlerBase {
        private String lastErrorMessage;

        @Override
        protected Class<? extends Model> getSupportedModelClass() {
            return SupportedModel.class;
        }

        @Override
        public void addError(String msg) {
            this.lastErrorMessage = msg;
            super.addError(msg);
        }

        public String getLastErrorMessage() {
            return lastErrorMessage;
        }

        // Required abstract method from ModelHandlerBase
        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // No‑op for this test
        }
    }

    @Test
    public void testIsSupportedModelType() {
        // Arrange
        TestHandler handler = new TestHandler();
        // ModelHandlerBase expects a Context; a mock is sufficient.
        handler.setContext(Mockito.mock(Context.class));

        Model supported = new SupportedModel();
        Model unsupported = new UnsupportedModel();

        // Act & Assert – supported model
        assertTrue("Handler should accept a supported model type", handler.isSupportedModelType(supported));
        assertNull("No error should be recorded for a supported model", handler.getLastErrorMessage());

        // Act & Assert – unsupported model
        assertFalse("Handler should reject an unsupported model type", handler.isSupportedModelType(unsupported));
        String error = handler.getLastErrorMessage();
        assertNotNull("An error message must be recorded for an unsupported model", error);
        assertThat("Error message must contain the supported class name",
                error, Matchers.containsString(SupportedModel.class.getName()));
    }
}
