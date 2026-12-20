package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

public class ModelHandlerBase_getSupportedModelClass_1_SBTest {

    /**
     * Minimal concrete implementation of {@link ModelHandlerBase} so that we can
     * invoke the protected {@code getSupportedModelClass()} method.
     */
    private static class DummyModelHandler extends ModelHandlerBase {
        @Override
        public void addModel(Model model) {
            // No‑op for testing purposes.
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // No‑op for testing purposes.
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a concrete instance of the abstract base class.
        ModelHandlerBase handler = new DummyModelHandler();

        // Act: invoke the protected method (accessible because we are in a subclass context).
        Class<? extends Model> supportedClass = handler.getSupportedModelClass();

        // Assert: the default implementation should return Model.class.
        assertSame("The supported model class should be Model.class", Model.class, supportedClass);
    }
}
