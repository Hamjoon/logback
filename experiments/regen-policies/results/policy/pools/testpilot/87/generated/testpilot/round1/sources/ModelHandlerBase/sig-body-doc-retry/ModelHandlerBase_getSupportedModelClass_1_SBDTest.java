package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import static org.junit.Assert.*;

public class ModelHandlerBase_getSupportedModelClass_1_SBDTest {

    /**
     * Minimal concrete implementation of {@link ModelHandlerBase} so that we can
     * instantiate it and invoke the protected {@code getSupportedModelClass()} method.
     */
    private static class DummyHandler extends ModelHandlerBase {
        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // No‑op – not needed for this test
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        DummyHandler handler = new DummyHandler();

        // The default implementation of ModelHandlerBase#getSupportedModelClass()
        // should return the generic Model class.
        Class<? extends Model> supported = handler.getSupportedModelClass();

        assertNotNull("Supported model class must not be null", supported);
        assertEquals("Default supported model class should be Model.class",
                Model.class, supported);
    }
}
