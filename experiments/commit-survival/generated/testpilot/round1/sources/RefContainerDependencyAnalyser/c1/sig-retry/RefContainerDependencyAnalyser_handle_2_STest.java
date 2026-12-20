package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.RefContainerDependencyAnalyser;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Simple sanity‑check test for {@link RefContainerDependencyAnalyser#handle(ModelInterpretationContext, Model)}.
 * The test verifies that the method can be invoked with mocked collaborators without throwing
 * an unexpected exception.
 */
public class RefContainerDependencyAnalyser_handle_2_STest {

    @Test
    public void testHandle() throws Exception {
        // Arrange: create the analyser and mock collaborators.
        Context context = Mockito.mock(Context.class);
        // The analyser expects a Class object that represents the type of model it will handle.
        // Using Model.class satisfies the constructor contract.
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(context, Model.class);

        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Model model = Mockito.mock(Model.class);

        // Act: invoke the method under test.
        try {
            analyser.handle(mic, model);
        } catch (ModelHandlerException e) {
            // If a ModelHandlerException is thrown, the test should fail.
            fail("handle() threw ModelHandlerException: " + e.getMessage());
        }

        // Assert: reaching this point means no exception was thrown.
        assertTrue("handle() completed without throwing an exception", true);
    }
}
