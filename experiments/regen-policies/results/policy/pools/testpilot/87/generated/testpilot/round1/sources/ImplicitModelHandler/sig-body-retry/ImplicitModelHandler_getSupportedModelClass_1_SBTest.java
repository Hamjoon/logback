package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.model.BeanDescriptionCache;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

/**
 * Test for {@link ImplicitModelHandler#getSupportedModelClass()}.
 */
public class ImplicitModelHandler_getSupportedModelClass_1_SBTest {

    /**
     * Minimal concrete subclass that exposes the protected {@code getSupportedModelClass}
     * method for testing.
     */
    private static class TestHandler extends ImplicitModelHandler {

        /**
         * Constructs a {@code TestHandler} with the minimal required arguments for the
         * {@link ImplicitModelHandler} super‑class.
         */
        public TestHandler() {
            super(new ContextBase(), new BeanDescriptionCache());
        }

        @Override
        public void handleModel(ImplicitModel model, ComponentModel parent) {
            // No‑op – not needed for this test.
        }

        /**
         * Public wrapper that simply delegates to the protected method in the super class.
         */
        public Class<? extends ImplicitModel> getSupportedModelClassPublic() {
            return super.getSupportedModelClass();
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        TestHandler handler = new TestHandler();
        Class<? extends ImplicitModel> supportedClass = handler.getSupportedModelClassPublic();
        assertEquals("ImplicitModelHandler should report ImplicitModel as the supported class",
                ImplicitModel.class, supportedClass);
    }
}
