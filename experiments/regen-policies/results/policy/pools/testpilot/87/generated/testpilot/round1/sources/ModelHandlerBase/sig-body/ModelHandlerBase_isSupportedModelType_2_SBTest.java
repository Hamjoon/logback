package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the protected {@code isSupportedModelType(Model)} method of {@link ModelHandlerBase}.
 * The test creates a concrete subclass of {@code ModelHandlerBase} that exposes the method
 * and captures any error messages produced by {@code addError(String)}.
 */
public class ModelHandlerBase_isSupportedModelType_2_SBTest {

    /**
     * Concrete handler used only for testing. It receives the supported model class via
     * constructor, forwards {@code isSupportedModelType} through a public method and
     * records any error message passed to {@code addError}.
     */
    private static class TestHandler extends ModelHandlerBase {
        private final Class<? extends Model> supportedModelClass;
        private String errorMessage;

        TestHandler(Class<? extends Model> supportedModelClass) {
            this.supportedModelClass = supportedModelClass;
        }

        @Override
        protected Class<? extends Model> getSupportedModelClass() {
            return supportedModelClass;
        }

        @Override
        protected void addError(String msg) {
            this.errorMessage = msg;
        }

        String getErrorMessage() {
            return errorMessage;
        }

        /** Exposes the protected method for the test. */
        boolean callIsSupportedModelType(Model model) {
            return super.isSupportedModelType(model);
        }
    }

    @Test
    public void testIsSupportedModelType() {
        // Create two distinct mock Model instances.
        Model supportedModel = Mockito.mock(Model.class);
        Model unsupportedModel = Mockito.mock(Model.class);

        // The handler is configured to accept the exact class of 'supportedModel'.
        TestHandler handler = new TestHandler(supportedModel.getClass());

        // ---- supported case -------------------------------------------------
        boolean supportedResult = handler.callIsSupportedModelType(supportedModel);
        assertTrue("Handler should accept a model of the supported type", supportedResult);
        assertNull("No error should be recorded for a supported model", handler.getErrorMessage());

        // ---- unsupported case -----------------------------------------------
        boolean unsupportedResult = handler.callIsSupportedModelType(unsupportedModel);
        assertFalse("Handler should reject a model of a different type", unsupportedResult);
        assertNotNull("An error message should be recorded for an unsupported model",
                handler.getErrorMessage());
        // Verify that the error message mentions the expected supported class.
        assertThat(handler.getErrorMessage(),
                Matchers.containsString(handler.getSupportedModelClass().toString()));
    }
}
