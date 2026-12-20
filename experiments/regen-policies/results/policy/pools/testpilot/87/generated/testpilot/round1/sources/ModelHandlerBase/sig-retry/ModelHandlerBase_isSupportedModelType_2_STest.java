package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ModelHandlerBase_isSupportedModelType_2_STest {

    // -------------------------------------------------------------------------
    // Dummy model classes used for the test
    // -------------------------------------------------------------------------
    /** A model type that the test handler claims to support. */
    private static class DummyModel extends Model {
        // No behaviour needed for this test
    }

    /** A model type that the test handler does NOT support. */
    private static class OtherModel extends Model {
        // No behaviour needed for this test
    }

    // -------------------------------------------------------------------------
    // Concrete handler exposing the protected method
    // -------------------------------------------------------------------------
    /**
     * Minimal concrete implementation of {@link ModelHandlerBase} that
     * declares {@code DummyModel} as the supported model type.
     */
    private static class TestHandler extends ModelHandlerBase<DummyModel> {

        TestHandler(Context context) {
            // ModelHandlerBase (via ContextAwareBase) provides setContext()
            setContext(context);
        }

        @Override
        protected Class<DummyModel> getSupportedModelClass() {
            return DummyModel.class;
        }

        @Override
        public void handleModel(DummyModel model) {
            // No‑op – not needed for this test
        }

        /** Exposes the protected {@code isSupportedModelType} for testing. */
        boolean isSupported(Model model) {
            return super.isSupportedModelType(model);
        }
    }

    // -------------------------------------------------------------------------
    // The single test method
    // -------------------------------------------------------------------------
    @Test
    public void testIsSupportedModelType() {
        Context context = new ContextBase();
        TestHandler handler = new TestHandler(context);

        // a model that should be accepted
        DummyModel supported = new DummyModel();
        assertTrue("DummyModel should be reported as supported", handler.isSupported(supported));

        // a model that should be rejected
        OtherModel unsupported = new OtherModel();
        assertFalse("OtherModel should be reported as unsupported", handler.isSupported(unsupported));
    }
}
