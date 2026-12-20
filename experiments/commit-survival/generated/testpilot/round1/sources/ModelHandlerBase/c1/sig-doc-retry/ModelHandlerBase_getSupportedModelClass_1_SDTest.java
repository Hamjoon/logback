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
     *
     * The class also exposes the protected {@code getSupportedModelClass()}
     * via a public wrapper so the test can invoke it.
     */
    private static class TestHandler extends ModelHandlerBase {
        @Override
        public void handle(Model model) {
            // No‑op – implementation not needed for this test.
        }

        /** Exposes the protected method for testing purposes. */
        public Class<? extends Model> getSupportedModelClassPublic() {
            return super.getSupportedModelClass();
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        TestHandler handler = new TestHandler();

        // The default implementation of ModelHandlerBase#getSupportedModelClass()
        // should return the generic Model class.
        Class<? extends Model> supportedClass = handler.getSupportedModelClassPublic();

        assertEquals("The default supported model class should be Model.class",
                Model.class, supportedClass);
    }
}
