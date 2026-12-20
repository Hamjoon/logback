package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

public class ModelHandlerBase_isSupportedModelType_2_STest {

    // Simple concrete Model implementations for testing
    static class ModelA implements Model {}
    static class ModelB implements Model {}

    /**
     * Concrete subclass of ModelHandlerBase that exposes the protected
     * {@code isSupportedModelType} method and allows us to specify which
     * {@link Model} class is considered supported.
     */
    static class TestHandler extends ModelHandlerBase {

        private final Class<? extends Model> supportedClass;

        TestHandler(Class<? extends Model> supportedClass) {
            this.supportedClass = supportedClass;
        }

        // Expose the protected method for the test
        boolean isSupported(Model model) {
            return super.isSupportedModelType(model);
        }

        // Required abstract method – not used in this test
        @Override
        public void handle(Model model) {
            // no‑op
        }

        // The method that ModelHandlerBase uses to decide support
        @Override
        protected Class<? extends Model> getSupportedModelClass() {
            return supportedClass;
        }
    }

    @Test
    public void testIsSupportedModelType() {
        // Handler that supports ModelA
        TestHandler handler = new TestHandler(ModelA.class);

        // Positive case: ModelA should be supported
        assertTrue("ModelA should be reported as supported",
                handler.isSupported(new ModelA()));

        // Negative case: ModelB should NOT be supported
        assertFalse("ModelB should be reported as unsupported",
                handler.isSupported(new ModelB()));
    }
}
