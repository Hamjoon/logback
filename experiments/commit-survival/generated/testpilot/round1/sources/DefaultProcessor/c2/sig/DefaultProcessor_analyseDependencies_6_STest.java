package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

/**
 * Tests the protected {@code analyseDependencies(Model)} method of {@link DefaultProcessor}.
 * The test creates a concrete subclass that exposes the protected method and invokes it
 * with a deep‑stubbed {@link Model}. The verification ensures that the method executes
 * without throwing an exception and that it interacts with the model (e.g. calls
 * {@code getModelHandlerFactoryMethod()}) as part of its processing.
 */
public class DefaultProcessor_analyseDependencies_6_STest {

    /**
     * Simple concrete subclass that makes the protected {@code analyseDependencies}
     * method publicly accessible for testing.
     */
    private static class TestableProcessor extends DefaultProcessor {
        void callAnalyseDependencies(Model model) {
            analyseDependencies(model);
        }
    }

    @Test
    public void testAnalyseDependencies() throws Exception {
        // Arrange: create the testable processor and a deep‑stubbed model.
        TestableProcessor processor = new TestableProcessor();
        Model mockModel = Mockito.mock(Model.class, Mockito.RETURNS_DEEP_STUBS);

        // Act: invoke the protected method via the public wrapper.
        processor.callAnalyseDependencies(mockModel);

        // Assert: the call should complete without throwing and should have accessed
        // at least one method on the model (the exact contract of analyseDependencies
        // is internal, but we can verify interaction with the model).
        Mockito.verify(mockModel, Mockito.atLeastOnce()).getModelHandlerFactoryMethod();
    }
}
