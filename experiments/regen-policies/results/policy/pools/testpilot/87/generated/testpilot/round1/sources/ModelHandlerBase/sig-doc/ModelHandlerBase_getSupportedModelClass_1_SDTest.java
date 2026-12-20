package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;

/**
 * Tests the protected {@code getSupportedModelClass()} method of {@link ModelHandlerBase}.
 * <p>
 * The default implementation of {@code ModelHandlerBase#getSupportedModelClass()} returns
 * {@link Model}. This test verifies that behaviour.
 */
public class ModelHandlerBase_getSupportedModelClass_1_SDTest {

    /**
     * Concrete subclass that simply exposes the protected {@code getSupportedModelClass()}
     * method for testing.
     */
    private static class TestHandler extends ModelHandlerBase {

        TestHandler(Context context) {
            // ModelHandlerBase does not have a public constructor that takes a Context,
            // but it inherits {@code setContext} from {@link ch.qos.logback.core.spi.ContextAwareBase}.
            setContext(context);
        }

        /** No‑op implementation – the test does not need real handling logic. */
        @Override
        public void handle(Model model) {
            // intentionally left blank
        }

        /** Exposes the protected method so the test can call it. */
        Class<? extends Model> exposeGetSupportedModelClass() {
            return getSupportedModelClass();
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: a mock Context (the handler does not use it for this test)
        Context mockContext = Mockito.mock(Context.class);
        TestHandler handler = new TestHandler(mockContext);

        // Act: retrieve the supported model class
        Class<? extends Model> supportedClass = handler.exposeGetSupportedModelClass();

        // Assert: the default implementation should return Model.class
        assertEquals(Model.class, supportedClass);
    }
}
