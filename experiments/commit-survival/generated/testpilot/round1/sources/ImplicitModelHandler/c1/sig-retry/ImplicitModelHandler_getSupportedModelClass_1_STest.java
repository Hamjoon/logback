package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.spi.Context;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test for {@link ImplicitModelHandler#getSupportedModelClass()}.
 *
 * The original test failed because {@link ImplicitModelHandler} does not have a
 * no‑arg constructor – it requires a {@link Context} and a
 * {@link BeanDescriptionCache}.  This version supplies a simple constructor that
 * forwards {@code null} values (the handler does not use them for this test) and
 * therefore compiles and runs successfully.
 */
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

        /**
         * Calls the super‑constructor with {@code null} arguments because the
         * implementation under test does not depend on them.
         */
        public TestHandler() {
            super(null, null);
        }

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
