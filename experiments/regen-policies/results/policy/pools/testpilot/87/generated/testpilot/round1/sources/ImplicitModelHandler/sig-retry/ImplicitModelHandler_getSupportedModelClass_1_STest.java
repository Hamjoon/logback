package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.ModelContext;
import org.junit.Test;

import static org.junit.Assert.*;

public class ImplicitModelHandler_getSupportedModelClass_1_STest {

    /**
     * Minimal concrete {@link ImplicitModel} implementation used only for the
     * purpose of this test.
     */
    private static class DummyModel implements ImplicitModel {
        // No behaviour required for the test.
    }

    /**
     * Minimal concrete implementation of {@link ImplicitModelHandler} that
     * returns {@link DummyModel} as the supported model class.
     */
    private static class TestHandler extends ImplicitModelHandler {

        TestHandler() {
            // The real {@link ImplicitModelHandler} constructor requires a
            // {@link ch.qos.logback.core.Context} and a {@link BeanDescriptionCache}.
            // For this test we can safely provide simple instances.
            super(new ContextBase(), new BeanDescriptionCache());
        }

        @Override
        protected Class<? extends ImplicitModel> getSupportedModelClass() {
            // The class we expect the handler to report as supported.
            return DummyModel.class;
        }

        @Override
        protected void handleModel(ImplicitModel model, ModelContext context) {
            // No‑op – not needed for this test.
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create the concrete handler.
        TestHandler handler = new TestHandler();

        // Act: invoke the protected method (accessible because the test is in the same package).
        Class<? extends ImplicitModel> supportedClass = handler.getSupportedModelClass();

        // Assert: the returned class must be the one we declared in the subclass.
        assertEquals("The supported model class should be DummyModel",
                DummyModel.class, supportedClass);
    }
}
