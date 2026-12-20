package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ModelHandlerBase_isSupportedModelType_2_SBTest {

    // -------------------------------------------------------------------------
    // Helper model classes used for the test
    // -------------------------------------------------------------------------
    /** A model type that the test handler claims to support. */
    public static class SupportedModel extends Model {
        // No additional behaviour required for the test
    }

    /** A model type that the test handler does NOT support. */
    public static class UnsupportedModel extends Model {
        // No additional behaviour required for the test
    }

    // -------------------------------------------------------------------------
    // Concrete handler used to expose the protected method under test
    // -------------------------------------------------------------------------
    /** Simple concrete implementation of ModelHandlerBase for testing purposes. */
    public static class TestHandler extends ModelHandlerBase {

        @Override
        protected Class<? extends Model> getSupportedModelClass() {
            return SupportedModel.class;
        }

        // The abstract class requires a concrete implementation of handle(...).
        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // No‑op – not needed for this test
        }
    }

    // -------------------------------------------------------------------------
    // The actual test
    // -------------------------------------------------------------------------
    @Test
    public void testIsSupportedModelType() {
        // Create a spy so we can verify that addError is invoked for the
        // unsupported case.
        TestHandler handler = Mockito.spy(new TestHandler());

        // Provide a (mock) Context – required by ContextAwareBase.
        Context mockContext = Mockito.mock(Context.class);
        handler.setContext(mockContext);

        // -----------------------------------------------------------------
        // 1. Supported model – should return true and NOT log an error.
        // -----------------------------------------------------------------
        Model supported = new SupportedModel();
        assertTrue("Handler should accept a SupportedModel instance",
                handler.isSupportedModelType(supported));

        // No error should have been recorded yet.
        Mockito.verify(handler, Mockito.never()).addError(Mockito.anyString());

        // -----------------------------------------------------------------
        // 2. Unsupported model – should return false and log an error.
        // -----------------------------------------------------------------
        Model unsupported = new UnsupportedModel();
        assertFalse("Handler should reject an UnsupportedModel instance",
                handler.isSupportedModelType(unsupported));

        // Verify that addError was called exactly once with the expected message.
        String expectedMessage = "This handler can only handle models of type [" + SupportedModel.class + "]";
        Mockito.verify(handler, Mockito.times(1)).addError(Mockito.eq(expectedMessage));
    }
}
