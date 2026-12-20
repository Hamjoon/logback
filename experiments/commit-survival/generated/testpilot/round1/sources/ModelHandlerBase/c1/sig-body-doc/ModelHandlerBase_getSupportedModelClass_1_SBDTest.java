package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

public class ModelHandlerBase_getSupportedModelClass_1_SBDTest {

    /**
     * Minimal concrete implementation of {@link ModelHandlerBase} so that we can
     * invoke the protected {@code getSupportedModelClass()} method.
     */
    private static class TestHandler extends ModelHandlerBase {
        @Override
        public void handleModel(Model model) {
            // No‑op for testing purposes.
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        TestHandler handler = new TestHandler();
        Class<? extends Model> supportedClass = handler.getSupportedModelClass();
        assertEquals("The default implementation should return Model.class",
                     Model.class, supportedClass);
    }
}
