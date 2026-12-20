package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ImportModel;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@code getSupportedModelClass()} method of {@link ImportModelHandler}.
 * The method is {@code protected}, therefore we expose it via a concrete subclass
 * defined inside the test.
 */
public class ImportModelHandler_getSupportedModelClass_2_SBTest {

    /**
     * Minimal concrete subclass that simply forwards to the real implementation
     * of {@link ImportModelHandler}.  The constructor mirrors the one used by the
     * production code (a {@link Context} argument).  If {@code ImportModelHandler}
     * later adds additional constructors, this subclass can be adapted without
     * affecting the test logic.
     */
    private static class TestHandler extends ImportModelHandler {
        TestHandler(Context context) {
            super(context);
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a mock Context (the handler does not use it for this method)
        Context mockContext = Mockito.mock(Context.class);
        TestHandler handler = new TestHandler(mockContext);

        // Act: invoke the protected method (visible to the subclass)
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Assert: the handler must report ImportModel.class as the supported model type
        assertEquals("ImportModelHandler should support ImportModel.class",
                ImportModel.class, supportedClass);
    }
}
