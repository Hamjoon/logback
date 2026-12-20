package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelHandlerBase#getSupportedModelClass()}.
 */
public class ModelHandlerBase_getSupportedModelClass_1_SBDTest {

    /**
     * Concrete subclass that simply exposes the protected {@code getSupportedModelClass()}
     * method for testing.
     */
    private static class TestHandler extends ModelHandlerBase {

        TestHandler(Context context) {
            // ModelHandlerBase has a constructor that accepts a Context.
            super(context);
        }

        /** Exposes the protected method as public for the test. */
        public Class<? extends Model> publicGetSupportedModelClass() {
            return getSupportedModelClass();
        }

        /** Minimal implementation required by the abstract base class. */
        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // No‑op for this test.
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: mock a Context (the handler does not use it for this method)
        Context mockContext = Mockito.mock(Context.class);
        TestHandler handler = new TestHandler(mockContext);

        // Act: invoke the method under test
        Class<? extends Model> supportedClass = handler.publicGetSupportedModelClass();

        // Assert: the default implementation should return Model.class
        assertEquals("The default supported model class should be Model.class",
                     Model.class, supportedClass);
        // Additionally, ensure the returned class is assignable from Model
        assertTrue("Returned class must be assignable to Model",
                   Model.class.isAssignableFrom(supportedClass));
    }
}
