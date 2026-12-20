package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.times;

/**
 * Tests the protected {@code analyseDependencies(Model)} method of {@link DefaultProcessor}.
 * The test uses a subclass that exposes the protected method and verifies that the
 * processor interacts with the {@link Model} as expected (i.e. it queries the model for
 * its {@code ModelHandlerFactoryMethod} exactly once).
 */
public class DefaultProcessor_analyseDependencies_6_STest {

    /**
     * Simple subclass that makes the protected {@code analyseDependencies} method
     * publicly accessible for testing.
     */
    private static class TestableDefaultProcessor extends DefaultProcessor {
        void invokeAnalyseDependencies(Model model) {
            // Call the protected method in the superclass.
            super.analyseDependencies(model);
        }
    }

    @Test
    public void testAnalyseDependencies() {
        // Arrange: create a mock Model that returns null for its ModelHandlerFactoryMethod.
        Model mockModel = Mockito.mock(Model.class);
        Mockito.when(mockModel.getModelHandlerFactoryMethod()).thenReturn(null);

        // Act: invoke the protected method via the testable subclass.
        TestableDefaultProcessor processor = new TestableDefaultProcessor();
        processor.invokeAnalyseDependencies(mockModel);

        // Assert: verify that the processor queried the model exactly once.
        Mockito.verify(mockModel, times(1)).getModelHandlerFactoryMethod();
    }
}
