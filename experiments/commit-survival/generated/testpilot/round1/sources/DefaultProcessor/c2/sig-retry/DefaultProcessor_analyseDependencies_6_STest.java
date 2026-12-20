package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests the protected {@code analyseDependencies(Model)} method of {@link DefaultProcessor}.
 * The test creates a concrete subclass that exposes the protected method and invokes it
 * with a deep‑stubbed {@link Model}. The verification simply ensures that the method
 * completes without throwing an exception.
 */
public class DefaultProcessor_analyseDependencies_6_STest {

    /**
     * Concrete subclass that makes the protected {@code analyseDependencies}
     * method publicly accessible for testing. The required constructor arguments
     * are supplied via mocks.
     */
    private static class TestableProcessor extends DefaultProcessor {
        TestableProcessor(Context context, ModelInterpretationContext mic) {
            super(context, mic);
        }

        void callAnalyseDependencies(Model model) {
            analyseDependencies(model);
        }
    }

    @Test
    public void testAnalyseDependencies() throws Exception {
        // Arrange: create mocks for the constructor parameters and the model.
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);
        TestableProcessor processor = new TestableProcessor(mockContext, mockMic);
        Model mockModel = Mockito.mock(Model.class, Mockito.RETURNS_DEEP_STUBS);

        // Act: invoke the protected method via the public wrapper.
        processor.callAnalyseDependencies(mockModel);

        // Assert: the call should complete without throwing any exception.
        // No further verification is required because the internal contract of
        // analyseDependencies is not part of the public API.
    }
}
