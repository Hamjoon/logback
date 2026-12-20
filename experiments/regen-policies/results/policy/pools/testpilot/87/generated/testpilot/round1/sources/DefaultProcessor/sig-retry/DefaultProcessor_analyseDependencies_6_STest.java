package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.times;

/**
 * Tests the protected {@code analyseDependencies(Model)} method of {@link DefaultProcessor}.
 * The test uses a subclass that exposes the protected method and verifies that the
 * processor interacts with the {@link Model} as expected (i.e. it queries the model for
 * its {@code ModelHandlerFactoryMethod} exactly once).
 *
 * The original test failed because:
 *   1. {@link DefaultProcessor} does not have a no‑arg constructor – it requires a
 *      {@link Context} and a {@link ModelInterpretationContext}.
 *   2. The {@code Model} interface in the version used does not declare a
 *      {@code getModelHandlerFactoryMethod()} method; the correct method name is
 *      {@code getModelHandlerFactoryMethodName()}.
 *
 * Both issues are addressed below.
 */
public class DefaultProcessor_analyseDependencies_6_STest {

    /**
     * Simple subclass that makes the protected {@code analyseDependencies} method
     * publicly accessible for testing.
     */
    private static class TestableDefaultProcessor extends DefaultProcessor {
        TestableDefaultProcessor(Context context,
                                  ModelInterpretationContext mic) {
            super(context, mic);
        }

        void invokeAnalyseDependencies(Model model) {
            // Call the protected method in the superclass.
            super.analyseDependencies(model);
        }
    }

    @Test
    public void testAnalyseDependencies() {
        // Arrange ------------------------------------------------------------
        // Mock the required constructor arguments.
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Mock a Model that returns null for its factory‑method name.
        Model mockModel = Mockito.mock(Model.class);
        Mockito.when(mockModel.getModelHandlerFactoryMethodName()).thenReturn(null);

        // Act ----------------------------------------------------------------
        TestableDefaultProcessor processor =
                new TestableDefaultProcessor(mockContext, mockMic);
        processor.invokeAnalyseDependencies(mockModel);

        // Assert -------------------------------------------------------------
        // Verify that the processor queried the model exactly once.
        Mockito.verify(mockModel, times(1)).getModelHandlerFactoryMethodName();
    }
}
