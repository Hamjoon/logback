package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.RefContainerDependencyAnalyser;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Simple sanity‑check test for {@link RefContainerDependencyAnalyser#postHandle(ModelInterpretationContext, Model)}.
 * The test verifies that the method can be invoked with non‑null arguments without throwing
 * an exception.  This is useful because the concrete behaviour of the analyser depends on
 * internal Logback model details that are not part of the public API; ensuring that the
 * call path is exercised and does not crash is a reasonable baseline verification.
 */
public class RefContainerDependencyAnalyser_postHandle_3_STest {

    @Test
    public void testPostHandle() {
        // Arrange – create the analyser and mock collaborators
        Context context = Mockito.mock(Context.class);
        // The analyser requires a Context and a Class<?> (the type of model it will handle)
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(context, Model.class);

        // The ModelInterpretationContext is only used for bookkeeping inside the analyser.
        // A mock is sufficient because we are only interested in the fact that the call
        // completes without throwing.
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);

        // The Model instance is also mocked – the analyser only inspects it via its
        // public API.  No specific stubbing is required for this basic sanity test.
        Model model = Mockito.mock(Model.class);

        // Act & Assert – the call must not throw any exception.
        try {
            analyser.postHandle(mic, model);
        } catch (Exception e) {
            fail("postHandle threw an unexpected exception: " + e);
        }
    }
}
