package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;

/**
 * Unit tests for {@link ModelHandlerBase}.
 *
 * The tests use a concrete subclass of {@link ModelHandlerBase} that
 * overrides the protected {@code getSupportedModelClass()} method and
 * captures calls to {@code addError(String)} so that we can verify the
 * behaviour of {@code isSupportedModelType(Model)} without needing a
 * real {@link Context} implementation.
 */
public class ModelHandlerBaseTest {

    /**
     * Simple {@link Model} subclass used to represent the type that the
     * test handler claims to support.
     */
    private static class DummyModel extends Model {
        // No additional behaviour required for the tests.
    }

    /**
     * Concrete implementation of {@link ModelHandlerBase} for testing.
     * <p>
     * It:
     * <ul>
     *   <li>declares {@code DummyModel} as the supported model class,</li>
     *   <li>provides a public wrapper around the protected {@code isSupportedModelType},</li>
     *   <li>captures the last error message passed to {@code addError(String)}.</li>
     * </ul>
     */
    private static class TestHandler extends ModelHandlerBase {

        private String lastErrorMessage = null;

        TestHandler(Context context) {
            super(context);
        }

        @Override
        protected Class<? extends Model> getSupportedModelClass() {
            return DummyModel.class;
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
            // No‑op – not needed for the current test suite.
        }

        /**
         * Exposes the protected {@code isSupportedModelType} method for testing.
         */
        boolean checkSupported(Model model) {
            return isSupportedModelType(model);
        }

        @Override
        public void addError(String msg) {
            // Capture the message before delegating to the super implementation.
            this.lastErrorMessage = msg;
            super.addError(msg);
        }

        String getLastErrorMessage() {
            return lastErrorMessage;
        }
    }

    /**
     * Verifies that a model of the declared supported type is accepted and
     * that no error is recorded.
     */
    @Test
    public void testSupportedModelPositive() {
        TestHandler handler = new TestHandler(null); // passing null Context is acceptable for this test
        DummyModel dummy = new DummyModel();

        assertTrue("DummyModel should be reported as supported", handler.checkSupported(dummy));
        assertNull("No error should have been recorded for a supported model", handler.getLastErrorMessage());
    }

    /**
     * Verifies that a model of a non‑supported type is rejected, that the
     * method returns {@code false}, and that an appropriate error message
     * is recorded via {@code addError}.
     */
    @Test
    public void testSupportedModelNegative() {
        TestHandler handler = new TestHandler(null);
        Model genericModel = new Model(); // not a DummyModel

        assertFalse("Generic Model should NOT be reported as supported", handler.checkSupported(genericModel));

        String errorMsg = handler.getLastErrorMessage();
        assertNotNull("An error message should have been recorded for an unsupported model", errorMsg);
        assertThat(errorMsg, Matchers.containsString(DummyModel.class.getName()));
    }

    /**
     * The {@code toString()} implementation should return the fully qualified
     * class name of the concrete handler.
     */
    @Test
    public void testToStringReturnsClassName() {
        TestHandler handler = new TestHandler(null);
        assertEquals("toString() should return the class name",
                TestHandler.class.getName(),
                handler.toString());
    }

    /**
     * The default {@code postHandle} implementation does nothing and must not
     * throw any exception.
     */
    @Test
    public void testPostHandleDoesNotThrow() throws Exception {
        TestHandler handler = new TestHandler(null);
        DummyModel dummy = new DummyModel();
        // Passing {@code null} for ModelInterpretationContext is safe because the
        // default implementation does not use it.
        handler.postHandle(null, dummy);
        // If we reach this point, the method behaved as expected.
    }
}
