package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.model.ImplicitModel;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;

/**
 * Tests the protected {@code getSupportedModelClass()} method of {@link ImplicitModelHandler}.
 * A concrete subclass is created inside the test that overrides the method to return a
 * known {@link ImplicitModel} subclass. The test then verifies that the overridden value
 * is returned correctly.
 */
public class ImplicitModelHandler_getSupportedModelClass_1_STest {

    /**
     * Simple {@link ImplicitModel} implementation used only for the purpose of this test.
     */
    private static class DummyImplicitModel extends ImplicitModel {
        // No additional behaviour required.
    }

    /**
     * Concrete {@link ImplicitModelHandler} that:
     * <ul>
     *   <li>exposes the protected {@code getSupportedModelClass()} via a public method, and</li>
     *   <li>overrides it to return {@link DummyImplicitModel}.</li>
     * </ul>
     */
    private static class DummyHandler extends ImplicitModelHandler {

        DummyHandler(Context context) {
            // ContextAwareBase (superclass of ImplicitModelHandler) provides setContext().
            setContext(context);
        }

        @Override
        public void handleModel(ImplicitModel model, ComponentModel parent) {
            // No‑op – not needed for this test.
        }

        @Override
        protected Class<? extends ImplicitModel> getSupportedModelClass() {
            return DummyImplicitModel.class;
        }

        /**
         * Public wrapper that simply forwards to the protected method.
         */
        public Class<? extends ImplicitModel> exposeSupportedModelClass() {
            return super.getSupportedModelClass();
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a handler with a mocked Context.
        Context mockContext = Mockito.mock(Context.class);
        DummyHandler handler = new DummyHandler(mockContext);

        // Act: retrieve the class reported by the handler.
        Class<? extends ImplicitModel> supportedClass = handler.exposeSupportedModelClass();

        // Assert: it must be the DummyImplicitModel class we declared.
        assertEquals(DummyImplicitModel.class, supportedClass);
    }
}
