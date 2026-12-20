package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelInterpretationContext;
import ch.qos.logback.core.model.ModelHandlerException;
import org.junit.Test;
import static org.junit.Assert.fail;
import org.mockito.Mockito;

/**
 * Tests for {@link RefContainerDependencyAnalyser#handle(ModelInterpretationContext, Model)}.
 */
public class RefContainerDependencyAnalyser_handle_2_STest {

    @Test
    public void testHandle_nonRefContainer_throwsModelHandlerException() {
        // Arrange: create a mock interpretation context and a generic Model that is NOT a RefContainer
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Model genericModel = Mockito.mock(Model.class); // not a RefContainer

        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser();

        // Act & Assert: the analyser should reject a model that it cannot process
        try {
            analyser.handle(mic, genericModel);
            fail("Expected ModelHandlerException to be thrown for a non‑RefContainer model");
        } catch (ModelHandlerException e) {
            // Expected path – the exception signals that the model type is unsupported.
            // No further assertions are required for this behaviour.
        }
    }
}
