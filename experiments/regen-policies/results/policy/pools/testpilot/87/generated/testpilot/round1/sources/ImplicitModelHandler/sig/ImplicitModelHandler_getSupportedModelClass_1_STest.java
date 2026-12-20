package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.ImplicitModelHandler;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.joran.action.ImplicitModelData;
import org.junit.Test;

import static org.junit.Assert.*;

public class ImplicitModelHandler_getSupportedModelClass_1_STest {

    /**
     * Minimal concrete implementation of {@link ImplicitModelHandler} that
     * returns {@link ImplicitModelData} as the supported model class.
     */
    private static class TestHandler extends ImplicitModelHandler {

        @Override
        protected Class<? extends ImplicitModel> getSupportedModelClass() {
            // The class we expect the handler to report as supported.
            return ImplicitModelData.class;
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
        assertEquals("The supported model class should be ImplicitModelData",
                ImplicitModelData.class, supportedClass);
    }
}
