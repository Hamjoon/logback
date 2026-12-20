package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.ImplicitModel;
import org.junit.Test;
import static org.junit.Assert.*;

// ch.qos.logback.core.model.processor.ImplicitModelHandler
// protected Class<? extends ImplicitModel> getSupportedModelClass()
public class ImplicitModelHandler_getSupportedModelClass_1_STest {

    /**
     * A minimal concrete {@link ImplicitModel} used only for the purpose of this test.
     */
    private static class DummyImplicitModel extends ImplicitModel {
        // No additional behaviour required.
    }

    /**
     * A concrete subclass of {@link ImplicitModelHandler} that
     * <ul>
     *   <li>exposes the protected {@code getSupportedModelClass()} method via a public wrapper, and</li>
     *   <li>returns {@link DummyImplicitModel} as the supported model class.</li>
     * </ul>
     */
    private static class TestHandler extends ImplicitModelHandler {

        @Override
        protected Class<? extends ImplicitModel> getSupportedModelClass() {
            return DummyImplicitModel.class;
        }

        /**
         * Exposes the protected method for testing.
         */
        public Class<? extends ImplicitModel> exposeSupportedModelClass() {
            return super.getSupportedModelClass();
        }

        // The abstract {@code handle} method from the parent class must be implemented,
        // but its behaviour is irrelevant for this test.
        @Override
        public void handle(ImplicitModel model) {
            // No‑op
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        TestHandler handler = new TestHandler();
        Class<? extends ImplicitModel> supportedClass = handler.exposeSupportedModelClass();

        // Verify that the handler reports the class we declared it supports.
        assertEquals("The supported model class should be DummyImplicitModel",
                     DummyImplicitModel.class, supportedClass);
    }
}
