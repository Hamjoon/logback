package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.BeanDescriptionCache;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.model.ImplicitModel;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;

/**
 * Tests the protected {@code getSupportedModelClass()} method of {@link ImplicitModelHandler}.
 * A concrete subclass is created inside the test that supplies a known {@link ImplicitModel}
 * subclass via the super‑constructor. The test then verifies that the value returned by the
 * protected method matches the supplied class.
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
     *   <li>passes {@link DummyImplicitModel} to the {@link ImplicitModelHandler} constructor.</li>
     * </ul>
     */
    private static class DummyHandler extends ImplicitModelHandler {

        DummyHandler(Context context, BeanDescriptionCache cache) {
            // The super‑constructor expects the model class, the context and the cache.
            super(DummyImplicitModel.class, context, cache);
        }

        @Override
        public void handleModel(ImplicitModel model, ComponentModel parent) {
            // No‑op – not needed for this test.
        }

        /**
         * Public wrapper that simply forwards to the protected method.
         */
        public Class<? extends ImplicitModel> exposeSupportedModelClass() {
            // The method is protected in the superclass; we can call it here.
            return super.getSupportedModelClass();
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a handler with mocked Context and BeanDescriptionCache.
        Context mockContext = Mockito.mock(Context.class);
        BeanDescriptionCache mockCache = Mockito.mock(BeanDescriptionCache.class);
        DummyHandler handler = new DummyHandler(mockContext, mockCache);

        // Act: retrieve the class reported by the handler.
        Class<? extends ImplicitModel> supportedClass = handler.exposeSupportedModelClass();

        // Assert: it must be the DummyImplicitModel class we declared.
        assertEquals(DummyImplicitModel.class, supportedClass);
    }
}
