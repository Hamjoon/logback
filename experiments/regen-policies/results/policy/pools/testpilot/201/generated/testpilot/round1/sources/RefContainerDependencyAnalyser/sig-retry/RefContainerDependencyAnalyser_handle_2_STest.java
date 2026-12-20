package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.RefContainer;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.RefContainerDependencyAnalyser;
import org.junit.Test;
import static org.junit.Assert.fail;
import org.mockito.Mockito;

/**
 * Tests for {@link RefContainerDependencyAnalyser#handle(ModelInterpretationContext, Model)}.
 */
public class RefContainerDependencyAnalyser_handle_2_STest {

    @Test
    public void testHandle_nonRefContainer_throwsModelHandlerException() throws Exception {
        // Arrange: create a mock interpretation context and a generic Model that is NOT a RefContainer
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Model genericModel = Mockito.mock(Model.class); // not a RefContainer

        // RefContainerDependencyAnalyser needs a Context and the type it should handle (RefContainer.class)
        Context context = Mockito.mock(Context.class);
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(context, RefContainer.class);

        // Act & Assert: the analyser should reject a model that it cannot process
        try {
            analyser.handle(mic, genericModel);
            fail("Expected ModelHandlerException to be thrown for a non‑RefContainer model");
        } catch (ModelHandlerException e) {
            // Expected – the exception signals that the model type is unsupported.
        }
    }
}
