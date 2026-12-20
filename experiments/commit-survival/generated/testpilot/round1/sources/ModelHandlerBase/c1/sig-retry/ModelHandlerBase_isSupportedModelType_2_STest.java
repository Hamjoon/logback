package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import static org.junit.Assert.*;

public class ModelHandlerBase_isSupportedModelType_2_STest {

    /* --------------------------------------------------------------------- *
     * Simple concrete Model implementations for testing.
     * In Logback, Model is a concrete class, therefore we must *extend* it.
     * --------------------------------------------------------------------- */
    static class ModelA extends Model {
        private static final long serialVersionUID = 1L;
    }

    static class ModelB extends Model {
        private static final long serialVersionUID = 1L;
    }

    /**
     * Concrete subclass of {@link ModelHandlerBase} that
     * <ul>
     *   <li>exposes the protected {@code isSupportedModelType} method, and</li>
     *   <li>allows the test to specify which {@link Model} subclass is supported.</li>
     * </ul>
     */
    static class TestHandler extends ModelHandlerBase {

        private final Class<? extends Model> supportedClass;

        /**
         * @param context        the Logback {@link Context} required by the super‑class
         * @param supportedClass the {@link Model} subclass that this handler should accept
         */
        TestHandler(Context context, Class<? extends Model> supportedClass) {
            super(context);
            this.supportedClass = supportedClass;
        }

        /** Expose the protected method for the test. */
        boolean isSupported(Model model) {
            return super.isSupportedModelType(model);
        }

        /** Required abstract method – not used in this test. */
        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // no‑op
        }

        /** The method that {@link ModelHandlerBase} uses to decide support. */
        @Override
        protected Class<? extends Model> getSupportedModelClass() {
            return supportedClass;
        }
    }

    @Test
    public void testIsSupportedModelType() {
        // a minimal Context implementation required by ModelHandlerBase
        Context context = new ContextBase();

        // Handler that supports ModelA
        TestHandler handler = new TestHandler(context, ModelA.class);

        // Positive case: ModelA should be reported as supported
        assertTrue("ModelA should be reported as supported",
                handler.isSupported(new ModelA()));

        // Negative case: ModelB should NOT be supported
        assertFalse("ModelB should be reported as unsupported",
                handler.isSupported(new ModelB()));
    }
}
