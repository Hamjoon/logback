package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

public class ModelHandlerBase_getSupportedModelClass_1_SDTest {

    /**
     * Minimal concrete implementation of {@link ModelHandlerBase} that does not
     * override {@code getSupportedModelClass()}. This allows us to test the
     * default behaviour of the protected method.
     */
    private static class TestHandler extends ModelHandlerBase<Model> {
        @Override
        public void handle(Model model) {
            // No‑op – implementation not needed for this test.
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        TestHandler handler = new TestHandler();

        // The default implementation of ModelHandlerBase#getSupportedModelClass()
        // should return the generic Model class.
        Class<? extends Model> supportedClass = handler.getSupportedModelClass();

        assertEquals("The default supported model class should be Model.class",
                Model.class, supportedClass);
    }
}
