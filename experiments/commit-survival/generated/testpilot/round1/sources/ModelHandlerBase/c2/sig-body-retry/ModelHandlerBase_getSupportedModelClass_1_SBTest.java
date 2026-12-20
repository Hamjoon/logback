package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;

public class ModelHandlerBase_getSupportedModelClass_1_SBTest {

    /**
     * Concrete subclass that simply exposes the protected {@code getSupportedModelClass()}
     * method as public so it can be exercised from the test.
     */
    private static class TestHandler extends ModelHandlerBase {
        // Minimal implementation of the abstract {@code handle} method.
        @Override
        public void handle(ModelInterpretationContext context, Model model) {
            // no‑op for this test
        }

        // Expose the protected method for testing.
        public Class<? extends Model> publicGetSupportedModelClass() {
            return super.getSupportedModelClass();
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        TestHandler handler = new TestHandler();
        Class<? extends Model> supportedClass = handler.publicGetSupportedModelClass();

        // The default implementation should return the generic Model class.
        assertEquals("The supported model class should be Model.class", Model.class, supportedClass);
    }
}
